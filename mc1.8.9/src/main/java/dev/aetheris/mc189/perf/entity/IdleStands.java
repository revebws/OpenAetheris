package dev.aetheris.mc189.perf.entity;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.EntitySnapshot;
import dev.aetheris.mc189.diag.TickCost;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.particle.ParticleAir;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_61027059.C_95179189;

public final class IdleStands {
   public static final boolean ON = Opt.enabled("idlestands");
   private static final boolean SWITCHED = TickCost.switched("idlestands");
   private static final long NONE = 0L;
   private static boolean on = true;
   private static int gate;
   private static String off;
   private static boolean check = Boolean.getBoolean("aetheris.diag.idleStandsCheck");
   private static C_32974152 checking;
   private static long left;
   private static long full;
   private static long mismatches;
   private static long checked;
   private static int fault;
   private static final boolean COUNT = Boolean.getBoolean("aetheris.diag.idleStandsCount");
   private static final int WINDOW = 400;
   private static final int NAME = 4;
   private static final String[] WHY = new String[]{"left out", "a new name alone", "another synced value", "fields", "blocks or place", "other"};
   private static final long[] BY = new long[WHY.length];
   private static long countTime = Long.MIN_VALUE;
   private static int countTicks;
   public static final int CELLS = 1;
   public static final int VALUES = 2;
   public static final int FIELDS = 3;
   static final Set<String> KNOWN = Stream.concat(
         ParticleAir.KNOWN.stream(),
         Stream.of(
            "dev.aetheris.mc189.mixin.ComboMixin",
            "dev.aetheris.mc189.mixin.MetadataTypeMixin",
            "dev.aetheris.mc189.mixin.OwnLivingParticlesMixin",
            "dev.aetheris.mc189.mixin.SwingSpeedMixin",
            "dev.aetheris.mc189.perf.mixin.capfast.DataWatcherCapFastMixin",
            "dev.aetheris.mc189.perf.mixin.capfast.EntityArmorStandCapFastMixin",
            "dev.aetheris.mc189.perf.mixin.capfast.WatchableObjectCapFastMixin",
            "dev.aetheris.mc189.perf.mixin.diagstand.EntityLivingBaseStandAccessor",
            "dev.aetheris.mc189.perf.mixin.idlestands.DataWatcherIdleMixin",
            "dev.aetheris.mc189.perf.mixin.idlestands.EntityArmorStandIdleMixin",
            "dev.aetheris.mc189.perf.mixin.idlestands.EntityLivingBaseIdleMixin",
            "dev.aetheris.mc189.perf.mixin.idlestands.WatchableObjectIdleMixin",
            "dev.aetheris.mc189.perf.mixin.livinglabel.LabelOwnerMixin",
            "dev.aetheris.mc189.perf.mixin.teammemo.EntityLivingBaseTeamMemoMixin"
         )
      )
      .collect(Collectors.toUnmodifiableSet());

   private IdleStands() {
   }

   public static void pair(boolean use) {
      on = use;
   }

   public static boolean skip(C_32974152 e) {
      C_64041439 w = e.f_94306729;
      if (!w.f_50876584) {
         return false;
      } else {
         if (COUNT) {
            count(w, e, (IdleStands.Stand)e);
         }

         boolean idle = on && TickCost.use(ON, SWITCHED) && idle(w, e, (IdleStands.Stand)e);
         if (idle) {
            left++;
            if (!check) {
               return true;
            }

            checking = e;
            EntitySnapshot.take(e);
         } else {
            full++;
         }

         return false;
      }
   }

   private static boolean idle(C_64041439 w, C_32974152 e, IdleStands.Stand s) {
      if ((s.aetheris$settled() || fault == 2) && (s.aetheris$still() || fault == 3) && e.getClass() == C_32974152.class && !w.f_68173051.f_19273817 && open(w)
         )
       {
         long c = cells(w, e);
         if (c != 0L && (c == s.aetheris$cells() || fault == 1)) {
            return true;
         } else {
            s.aetheris$settled(false);
            return false;
         }
      } else {
         return false;
      }
   }

   public static void ticked(C_32974152 e, boolean before, long place) {
      IdleStands.Stand s = (IdleStands.Stand)e;
      if (checking == e) {
         checking = null;
         checked++;
         List<String> changed = EntitySnapshot.changes(e);
         if (!changed.isEmpty() && mismatches++ < 5L) {
            AetherisClient.LOGGER.warn("[idlestands] a tick that would have been left out changed {}", changed);
         }
      }

      if (s.aetheris$settled() && !before) {
         if (place == place(e) && e.m_82885919().m_09089969(7) <= 0 && !e.m_27780286() && !e.m_52586232(C_89604096.f_99458234)) {
            s.aetheris$cells(cells(e.f_94306729, e));
         } else {
            s.aetheris$settled(false);
         }
      }
   }

   private static void count(C_64041439 w, C_32974152 e, IdleStands.Stand s) {
      if (w.m_13949261() != countTime) {
         countTime = w.m_13949261();
         if (++countTicks > 400) {
            StringBuilder b = new StringBuilder("[idlestands] per tick:");

            for (int i = 0; i < WHY.length; i++) {
               b.append(String.format(Locale.ROOT, " %s %.2f%s", WHY[i], BY[i] / 400.0, i < WHY.length - 1 ? "," : ""));
               BY[i] = 0L;
            }

            AetherisClient.LOGGER.info(b.append(", compared ").append(checked).append(", different ").append(mismatches).toString());
            countTicks = 1;
         }
      }

      boolean still = s.aetheris$still();
      boolean same = cells(w, e) == s.aetheris$cells();
      int why;
      if (e.getClass() != C_32974152.class || !open(w)) {
         why = 5;
      } else if (!still) {
         why = 3;
      } else if (!s.aetheris$settled()) {
         why = same && s.aetheris$written() == 4 ? 1 : (!same && s.aetheris$written() == 0 ? 4 : 2);
      } else {
         why = same ? 0 : 4;
      }

      BY[why]++;
   }

   public static long place(C_32974152 e) {
      C_82690114 b = e.m_41837471();
      long h = mix(1L, Float.floatToRawIntBits(e.f_80245663) | (long)Float.floatToRawIntBits(e.f_89295741) << 32);
      h = mix(mix(mix(h, Double.doubleToRawLongBits(b.f_87518512)), Double.doubleToRawLongBits(b.f_80314167)), Double.doubleToRawLongBits(b.f_85940458));
      return mix(mix(mix(h, Double.doubleToRawLongBits(b.f_89130367)), Double.doubleToRawLongBits(b.f_98553650)), Double.doubleToRawLongBits(b.f_24562106));
   }

   private static long cells(C_64041439 w, C_32974152 e) {
      C_82690114 b = e.m_41837471();
      int x0 = C_45510667.m_80489169(b.f_87518512 - 0.11);
      int x1 = C_45510667.m_80489169(b.f_89130367 + 0.11);
      int y0 = Math.max(0, C_45510667.m_80489169(b.f_80314167 - 0.41));
      int y1 = Math.min(255, C_45510667.m_80489169(b.f_98553650 + 0.41));
      int z0 = C_45510667.m_80489169(b.f_85940458 - 0.11);
      int z1 = C_45510667.m_80489169(b.f_24562106 + 0.11);
      long h = place(e);

      for (int cx = x0; cx <= x1; cx++) {
         for (int cz = z0; cz <= z1; cz++) {
            C_14917579 c = w.m_27928573(cx >> 4, cz >> 4);
            if (c.getClass() != C_14917579.class) {
               return 0L;
            }

            h = column(c.m_38475086(), cx, cz, y0, y1, h);
         }
      }

      return h == 0L ? 1L : h;
   }

   static long column(C_56057114[] sections, int x, int z, int y0, int y1, long h) {
      for (int y = y0; y <= y1; y++) {
         C_56057114 s = sections[y >> 4];
         h = mix(h, s == null ? 0L : s.m_62107772()[(y & 15) << 8 | (z & 15) << 4 | x & 15]);
      }

      return h;
   }

   private static long mix(long h, long v) {
      h = (h ^ v) * -7046029254386353131L;
      return h ^ h >>> 29;
   }

   public static void test(boolean use, int without) {
      check = use || Boolean.getBoolean("aetheris.diag.idleStandsCheck");
      fault = without;
      mismatches = 0L;
      full = 0L;
      left = 0L;
   }

   public static long[] testCounts() {
      return new long[]{left, full, mismatches};
   }

   public static String offReason() {
      return !ON ? "switched off by property" : (gate == 0 ? "never asked" : off);
   }

   private static boolean open(C_64041439 w) {
      if (gate == 0) {
         off = MixinTargets.unknown(KNOWN, C_61027059.class, C_95179189.class);
         off = off != null
            ? off
            : MixinTargets.changing(
               KNOWN,
               C_32974152.class,
               C_74425583.class,
               C_42232651.class,
               C_64041439.class,
               C_34399650.class,
               C_14917579.class,
               C_56057114.class,
               C_81592558.class,
               C_13709197.class
            );
         gate = off == null ? 1 : 2;
         if (off == null) {
            AetherisClient.LOGGER.info("[idlestands] on: only known mixins on an armour stand's tick");
         } else {
            AetherisClient.LOGGER.info("[idlestands] off, every armour stand ticks: {}", off);
         }
      }

      return gate == 1 && w.m_59003592() != C_61837504.f_04417246;
   }

   public interface Base {
      boolean aetheris$stillBase();
   }

   public interface Living {
      boolean aetheris$stillLiving(boolean var1);
   }

   public interface Stand {
      boolean aetheris$still();

      boolean aetheris$settled();

      void aetheris$settled(boolean var1);

      void aetheris$wake(int var1);

      int aetheris$written();

      long aetheris$cells();

      void aetheris$cells(long var1);
   }

   public interface Value {
      void aetheris$of(IdleStands.Stand var1);
   }
}
