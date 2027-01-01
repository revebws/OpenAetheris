package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Array;
import java.util.Optional;
import java.util.function.LongSupplier;

public final class ThreadCycles {
   private static final long[] OUT = new long[1];
   private static final MethodHandle QUERY;
   private static final Object OUT_SEGMENT;

   private ThreadCycles() {
   }

   public static boolean available() {
      return QUERY != null;
   }

   public static long now() {
      if (QUERY == null) {
         return -1L;
      } else {
         try {
            int ok = (int)QUERY.invoke((long)-2L, (Object)OUT_SEGMENT);
            return ok != 0 ? OUT[0] : -1L;
         } catch (Throwable var1) {
            return -1L;
         }
      }
   }

   public static double perNanosecond(int spinMs) {
      return QUERY == null ? 0.0 : rate(3 * spinMs, System::nanoTime, ThreadCycles::now);
   }

   static double rate(int spins, LongSupplier clock, LongSupplier cycles) {
      double best = 0.0;

      for (int i = 0; i < spins; i++) {
         long t0 = clock.getAsLong();
         long c0 = cycles.getAsLong();

         while (clock.getAsLong() - t0 < 1000000L) {
            Thread.onSpinWait();
         }

         long c1 = cycles.getAsLong();
         long t1 = clock.getAsLong();
         if (c0 >= 0L && c1 > c0) {
            best = Math.max(best, (double)(c1 - c0) / (t1 - t0));
         }
      }

      return best;
   }

   static {
      MethodHandle q = null;
      Object seg = null;

      try {
         Class<?> linkerC = Class.forName("java.lang.foreign.Linker");
         Class<?> optionC = Class.forName("java.lang.foreign.Linker$Option");
         Class<?> lookupC = Class.forName("java.lang.foreign.SymbolLookup");
         Class<?> arenaC = Class.forName("java.lang.foreign.Arena");
         Class<?> segmentC = Class.forName("java.lang.foreign.MemorySegment");
         Class<?> layoutC = Class.forName("java.lang.foreign.MemoryLayout");
         Class<?> valueLayoutC = Class.forName("java.lang.foreign.ValueLayout");
         Class<?> descC = Class.forName("java.lang.foreign.FunctionDescriptor");
         Object linker = linkerC.getMethod("nativeLinker").invoke(null);
         Object lookup = lookupC.getMethod("libraryLookup", String.class, arenaC).invoke(null, "kernel32", arenaC.getMethod("global").invoke(null));
         Optional<?> sym = (Optional<?>)lookupC.getMethod("find", String.class).invoke(lookup, "QueryThreadCycleTime");
         Object args = Array.newInstance(layoutC, 2);
         Array.set(args, 0, valueLayoutC.getField("JAVA_LONG").get(null));
         Array.set(args, 1, valueLayoutC.getField("ADDRESS").get(null));
         Object desc = descC.getMethod("of", layoutC, args.getClass()).invoke(null, valueLayoutC.getField("JAVA_INT").get(null), args);
         Object options = Array.newInstance(optionC, 1);
         Array.set(options, 0, optionC.getMethod("critical", boolean.class).invoke(null, true));
         q = (MethodHandle)linkerC.getMethod("downcallHandle", segmentC, descC, options.getClass()).invoke(linker, sym.orElseThrow(), desc, options);
         seg = segmentC.getMethod("ofArray", long[].class).invoke(null, OUT);
      } catch (Throwable var16) {
         AetherisClient.LOGGER.warn("[diag] QueryThreadCycleTime unavailable: {}", var16.toString());
         q = null;
         seg = null;
      }

      QUERY = q;
      OUT_SEGMENT = seg;
   }
}
