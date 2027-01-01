package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcThreads;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class ArcThreadsFactory {
   private ArcThreadsFactory() {
   }

   public static ArcThreads open(Path dllOverride) throws Throwable {
      Path dll = NativeLoader.locate(dllOverride, ArcFactory.defaultNativeRoot());
      return new ArcThreadsFactory.Impl(NativeLoader.open(dll));
   }

   private static final class Impl implements ArcThreads {
      private static final int RESCAN = "snapshot".equals(System.getProperty("aetheris.threads.runtime.scan")) ? 2 : 1;
      private final MethodHandle priority;
      private final MethodHandle describe;

      Impl(SymbolLookup lib) {
         Linker linker = Linker.nativeLinker();
         this.priority = linker.downcallHandle(
            find(lib, "arc_threads_priority"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
         );
         this.describe = linker.downcallHandle(
            find(lib, "arc_threads_describe"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
         );
      }

      private static MemorySegment find(SymbolLookup lib, String name) {
         return lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError(NativeLoader.FILE_NAME + " lacks " + name));
      }

      @Override
      public int priority(int which, int value, boolean rescan) {
         try {
            return (int)this.priority.invokeExact((int)which, (int)value, (int)(rescan ? RESCAN : 0));
         } catch (Throwable var5) {
            return -1;
         }
      }

      @Override
      public String describe() {
         try {
            String var5;
            try (Arena a = Arena.ofConfined()) {
               MemorySegment out = a.allocate(1024L);
               int n = (int)this.describe.invokeExact((MemorySegment)out, (int)1024);
               byte[] b = out.asSlice(0L, Math.max(0, Math.min(n, 1023))).toArray(ValueLayout.JAVA_BYTE);
               var5 = new String(b, StandardCharsets.UTF_8);
            }

            return var5;
         } catch (Throwable var8) {
            return "unavailable: " + var8;
         }
      }
   }
}
