package dev.aetheris.mc189.perf.chunk;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.TickCost;
import dev.aetheris.mc189.perf.PerfConfig;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_97313606;

public final class ClientActiveChunks implements ActiveChunkMask.Sink {
   private static final boolean RETAIN = PerfConfig.bool("aetheris.activechunks.retain", true);
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.activeChunksAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.activeChunksCheck");
   public static long builds;
   public static long checked;
   public static long mismatches;
   public static long attempted;
   public static long submitted;
   private static int row;
   private ActiveChunkMask mask = new ActiveChunkMask();
   private ActiveChunkMask last = new ActiveChunkMask();
   private final ActiveChunkMask previousMask = new ActiveChunkMask();
   private boolean previousHolds;
   private boolean use;
   private static long asked;
   private static long askedMismatches;
   private boolean built;
   private boolean lastHolds;
   private static long retained;
   private static long retainGone;
   private static long retainMismatches;
   private final Set<C_97313606> reference = CHECK ? new HashSet<>() : null;
   private Set<C_97313606> output;

   public static boolean enabled() {
      return !AB || row >= 5 && row < 15;
   }

   public static void nextRow() {
      row = (row + 1) % 20;
   }

   public void build(List<C_40996800> players, int radius, Set<C_97313606> target) {
      this.output = CHECK ? this.reference : target;
      this.built = false;
      if (CHECK) {
         this.reference.clear();
      }

      if (AB || CHECK) {
         builds++;
         attempted = attempted + (long)players.size() * (2 * radius + 1) * (2 * radius + 1);
      }

      try {
         for (int i = 0; i < players.size(); i++) {
            C_40996800 player = players.get(i);
            int x = C_45510667.m_80489169(player.f_78826675 / 16.0);
            int z = C_45510667.m_80489169(player.f_97691941 / 16.0);
            if (i == 0) {
               this.mask.begin(x, z);
            }

            this.mask.include(x, z, radius, this);
         }

         this.built = true;
      } finally {
         this.output = null;
      }
   }

   public void retain(Set<C_97313606> previous, Set<C_97313606> active) {
      boolean holds = this.built && this.mask.holds(active.size());
      boolean window = holds && this.lastHolds && this.mask.sameWindow(this.last);
      this.built = false;
      this.use = TickCost.use(RETAIN);
      long t0 = TickCost.begin();
      if (this.use && window) {
         Set<C_97313606> expected = null;
         if (CHECK) {
            expected = new HashSet<>(previous);
            expected.retainAll(active);
         }

         this.last.gone(this.mask, (x, z) -> {
            previous.remove(new C_97313606(x, z));
            if (CHECK) {
               retainGone++;
            }
         });
         if (CHECK) {
            checkRetained(previous, expected);
         }
      } else {
         previous.retainAll(active);
      }

      if (RETAIN && holds) {
         if (window && this.previousHolds) {
            this.previousMask.retain(this.mask);
         } else {
            this.previousMask.window(this.mask);

            for (C_97313606 c : previous) {
               this.previousMask.mark(c.f_77181208, c.f_93738510);
            }
         }
      }

      this.previousHolds = RETAIN && holds;
      TickCost.end(TickCost.Item.ACTIVE_RETAIN, t0);
      ActiveChunkMask m = this.last;
      this.last = this.mask;
      this.mask = m;
      this.lastHolds = holds;
   }

   private static void checkRetained(Set<C_97313606> previous, Set<C_97313606> expected) {
      retained++;
      if (!expected.equals(previous) && retainMismatches++ == 0L) {
         AetherisClient.LOGGER.warn("[perf] activechunks retain check: {} chunks kept, {} expected", previous.size(), expected.size());
      }

      if (retained == 1L || retained % 200L == 0L) {
         AetherisClient.LOGGER
            .info(
               "[perf] activechunks retain check: {} ticks, {} chunks left, {} differences, {} asked, {} differences",
               retained,
               retainGone,
               retainMismatches,
               asked,
               askedMismatches
            );
      }
   }

   public void clear(Set<C_97313606> previous) {
      previous.clear();
      this.previousMask.wipe();
   }

   public boolean contains(Set<C_97313606> previous, C_97313606 chunk) {
      if (this.use && this.previousHolds) {
         boolean has = this.previousMask.has(chunk.f_77181208, chunk.f_93738510);
         if (CHECK) {
            asked++;
            if (has != previous.contains(chunk) && askedMismatches++ == 0L) {
               AetherisClient.LOGGER.warn("[perf] activechunks: the mask says {} for {}", has, chunk);
            }
         }

         return has;
      } else {
         return previous.contains(chunk);
      }
   }

   public boolean addPrevious(Set<C_97313606> previous, C_97313606 chunk) {
      if (this.previousHolds) {
         this.previousMask.mark(chunk.f_77181208, chunk.f_93738510);
      }

      return previous.add(chunk);
   }

   @Override
   public void add(int x, int z) {
      this.output.add(new C_97313606(x, z));
      if (AB || CHECK) {
         submitted++;
      }
   }

   public void verify(Set<C_97313606> original) {
      checked++;
      Iterator<C_97313606> iter = this.reference.iterator();

      for (C_97313606 pair : original) {
         if (!iter.hasNext() || !pair.equals(iter.next())) {
            mismatches++;
            return;
         }
      }

      if (iter.hasNext()) {
         mismatches++;
      }
   }
}
