package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcBiped;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.invoke.MethodHandle;
import java.nio.file.Path;

public final class ArcBipedFactory {
   private static SymbolLookup library;

   private ArcBipedFactory() {
   }

   public static synchronized ArcBiped open(Path dllOverride) throws Throwable {
      if (library == null) {
         library = NativeLoader.open(NativeLoader.locate(dllOverride, ArcFactory.defaultNativeRoot()));
      }

      ArcBipedFactory.H.bind();
      return new ArcBipedFactory.Impl();
   }

   private static final class H {
      private static final Linker LINKER = Linker.nativeLinker();
      private static final Option HEAP = Option.critical(true);
      static final MethodHandle VERSION = handle("arc_bp_version", FunctionDescriptor.of(ValueLayout.JAVA_INT));
      static final MethodHandle BUILD = handle(
         "arc_bp_build", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS), HEAP
      );

      static void bind() {
      }

      private static MethodHandle handle(String name, FunctionDescriptor fd, Option... options) {
         MemorySegment symbol = ArcBipedFactory.library.find(name).orElseThrow(() -> new UnsatisfiedLinkError(NativeLoader.FILE_NAME + " lacks " + name));
         return LINKER.downcallHandle(symbol, fd, options);
      }
   }

   private static final class Impl implements ArcBiped {
      private MemorySegment block = MemorySegment.NULL;
      private MemorySegment matrix = MemorySegment.NULL;
      private MemorySegment out = MemorySegment.NULL;

      @Override
      public int version() {
         try {
            return (int)ArcBipedFactory.H.VERSION.invokeExact();
         } catch (Throwable var2) {
            return -1;
         }
      }

      @Override
      public void bind(int[] block, double[] doubles, int[] out) {
         if (block.length >= 136 && doubles.length >= 120 && out.length >= 192) {
            this.block = MemorySegment.ofArray(block);
            this.matrix = MemorySegment.ofArray(doubles);
            this.out = MemorySegment.ofArray(out);
         } else {
            throw new IllegalArgumentException("arrays too small");
         }
      }

      @Override
      public int build() {
         try {
            return (int)ArcBipedFactory.H.BUILD.invokeExact((MemorySegment)this.block, (MemorySegment)this.matrix, (MemorySegment)this.out);
         } catch (Throwable var2) {
            return -1;
         }
      }
   }
}
