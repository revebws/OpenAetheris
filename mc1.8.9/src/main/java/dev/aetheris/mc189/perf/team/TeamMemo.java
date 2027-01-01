package dev.aetheris.mc189.perf.team;

import java.util.concurrent.atomic.LongAdder;
import net.minecraft.unmapped.C_72624737;
import net.minecraft.unmapped.C_73166169;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class TeamMemo {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.teamMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.teamMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   private static final LongAdder HITS = new LongAdder();
   private static final LongAdder MISSES = new LongAdder();
   private static final LongAdder MISMATCHES = new LongAdder();
   private static volatile boolean rowOn = !AB;
   private static int row;

   private TeamMemo() {
   }

   public static boolean on() {
      return rowOn;
   }

   public static void hit() {
      HITS.increment();
   }

   public static void miss() {
      MISSES.increment();
   }

   public static void check(Object kept, Object vanilla) {
      if (kept != vanilla) {
         MISMATCHES.increment();
      }
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + HITS.sumThenReset() + "," + MISSES.sumThenReset() + "," + MISMATCHES.sumThenReset();
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }

   public interface Board {
      int aetheris$teamEpoch();
   }

   public interface Holder {
      boolean aetheris$teamKept(C_73166169 var1, Object var2, CallbackInfoReturnable<C_72624737> var3);

      void aetheris$teamAnswered(C_72624737 var1);
   }
}
