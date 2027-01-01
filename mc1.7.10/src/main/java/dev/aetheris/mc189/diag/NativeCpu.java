package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Array;
import java.util.Optional;

public final class NativeCpu {
   private static final MethodHandle GET_CPU;
   private static final MethodHandle SET_AFFINITY;

   private NativeCpu() {
   }

   public static boolean available() {
      return GET_CPU != null;
   }

   public static int currentProcessor() {
      if (GET_CPU == null) {
         return -1;
      } else {
         try {
            return (int)GET_CPU.invokeExact();
         } catch (Throwable var1) {
            return -1;
         }
      }
   }

   public static long setThreadAffinity(long mask) {
      if (SET_AFFINITY == null) {
         return -1L;
      } else {
         try {
            return (long)SET_AFFINITY.invokeExact((long)-2L, (long)mask);
         } catch (Throwable var3) {
            return -1L;
         }
      }
   }

   private static MethodHandle downcall(String name, boolean critical, String ret, String... args) throws Exception {
      Class<?> linkerC = Class.forName("java.lang.foreign.Linker");
      Class<?> optionC = Class.forName("java.lang.foreign.Linker$Option");
      Class<?> lookupC = Class.forName("java.lang.foreign.SymbolLookup");
      Class<?> arenaC = Class.forName("java.lang.foreign.Arena");
      Class<?> segmentC = Class.forName("java.lang.foreign.MemorySegment");
      Class<?> layoutC = Class.forName("java.lang.foreign.MemoryLayout");
      Class<?> valueLayoutC = Class.forName("java.lang.foreign.ValueLayout");
      Class<?> descC = Class.forName("java.lang.foreign.FunctionDescriptor");
      Object linker = linkerC.getMethod("nativeLinker").invoke(null);
      Object arena = arenaC.getMethod("global").invoke(null);
      Object lookup = lookupC.getMethod("libraryLookup", String.class, arenaC).invoke(null, "kernel32", arena);
      Optional<?> sym = (Optional<?>)lookupC.getMethod("find", String.class).invoke(lookup, name);
      Object retLayout = valueLayoutC.getField(ret).get(null);
      Object argLayouts = Array.newInstance(layoutC, args.length);

      for (int i = 0; i < args.length; i++) {
         Array.set(argLayouts, i, valueLayoutC.getField(args[i]).get(null));
      }

      Object desc = descC.getMethod("of", layoutC, argLayouts.getClass()).invoke(null, retLayout, argLayouts);
      Object options = Array.newInstance(optionC, critical ? 1 : 0);
      if (critical) {
         Array.set(options, 0, optionC.getMethod("critical", boolean.class).invoke(null, false));
      }

      return (MethodHandle)linkerC.getMethod("downcallHandle", segmentC, descC, options.getClass()).invoke(linker, sym.orElseThrow(), desc, options);
   }

   static {
      MethodHandle cpu = null;
      MethodHandle aff = null;
      if (FrameProf.ON
         || System.getProperty("aetheris.diag.affinity") != null
         || Boolean.getBoolean("aetheris.diag.parallelCpu")
         || System.getProperty("aetheris.diag.parallelPin") != null) {
         try {
            cpu = downcall("GetCurrentProcessorNumber", true, "JAVA_INT");
            aff = downcall("SetThreadAffinityMask", false, "JAVA_LONG", "JAVA_LONG", "JAVA_LONG");
         } catch (Throwable var3) {
            AetherisClient.LOGGER.warn("[diag] kernel32 calls unavailable: {}", var3.toString());
            cpu = null;
            aff = null;
         }
      }

      GET_CPU = cpu;
      SET_AFFINITY = aff;
   }
}
