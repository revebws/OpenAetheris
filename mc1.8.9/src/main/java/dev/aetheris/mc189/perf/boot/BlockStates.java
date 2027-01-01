package dev.aetheris.mc189.perf.boot;

import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.startup.StartupTimeline;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.unmapped.C_06229646;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32290952;
import net.minecraft.unmapped.C_35946071;
import net.minecraft.unmapped.C_81592558;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class BlockStates {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.blockStatesCheck");
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.perf.mixin.blockstates.BlockStateMixin",
      "dev.aetheris.mc189.perf.mixin.blockstates.StateImplementationMixin",
      "dev.aetheris.mc189.perf.mixin.diagblockstates.BlockStateTimerMixin"
   );
   static boolean decided;
   private static boolean open;
   private static int tables;
   private static int vanilla;
   private static int states;
   private static long answers;
   private static long mismatches;
   private static int timed;
   private static long started;
   private static long allNanos;
   private static long fireNanos;
   private static C_06229646 fire;

   private BlockStates() {
   }

   public static synchronized StateTable begin(C_06229646 owner, Collection<? extends C_35946071> properties, Object first) {
      StateTable table = owner.getClass() == C_06229646.class && open(first.getClass()) ? StateTable.of(properties) : null;
      if (table == null) {
         vanilla++;
      } else {
         tables++;
         states = states + table.size();
      }

      return table;
   }

   private static boolean open(Class<?> state) {
      if (!decided) {
         decided = true;
         String why = MixinTargets.unknown(KNOWN, C_06229646.class, state);
         open = why == null;
         if (!open) {
            LOGGER.info("Block states keep the game's own tables ({})", why);
         }
      }

      return open;
   }

   public static synchronized void check(StateTable table, int index, BlockStates.Placed state, Collection<? extends C_35946071> properties) {
      for (C_35946071<?> property : properties) {
         for (Object value : property.m_38031315()) {
            answers++;
            if (state.aetheris$ask(property, value) != table.neighbour(index, property, value) && mismatches++ < 10L) {
               LOGGER.error("Block states: wrong neighbour of {} for {}={}", ((C_15815210)state).m_74675380(), property.m_22168822(), value);
            }
         }
      }
   }

   public static synchronized void timerStart() {
      started = System.nanoTime();
   }

   public static synchronized void timerEnd(C_81592558 block, C_06229646 made) {
      long t = System.nanoTime() - started;
      timed++;
      allNanos += t;
      if (block instanceof C_32290952) {
         fireNanos += t;
         fire = made;
      }
   }

   public static synchronized void report() {
      if (timed > 0) {
         StartupTimeline.phase("blockstates.all", allNanos / 1000L);
         StartupTimeline.phase("blockstates.fire", fireNanos / 1000L);
         StartupTimeline.atTitle(BlockStates::reportHashes);
      }

      if (CHECK) {
         LOGGER.info(
            "Block states check: {} blocks, {} states, {} answers compared, {} mismatches; {} blocks with the game's own tables",
            tables,
            states,
            answers,
            mismatches,
            vanilla
         );
      }
   }

   private static void reportHashes() {
      if (fire != null) {
         Set<Integer> hashes = new HashSet<>();

         for (C_15815210 state : fire.m_23519405()) {
            hashes.add(state.m_74675380().hashCode());
         }

         fire = null;
         StartupTimeline.phase("blockstates.fireHashes", hashes.size());
         StartupTimeline.phase("blockstates.booleanHash", Boolean.class.hashCode());
         StartupTimeline.phase("blockstates.integerHash", Integer.class.hashCode());
      }
   }

   public interface Placed {
      void aetheris$place(StateTable var1, int var2);

      void aetheris$buildTable(Map<?, ?> var1);

      Object aetheris$ask(Object var1, Object var2);
   }
}
