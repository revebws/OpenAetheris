package dev.aetheris.arc;

import dev.aetheris.arc.api.GlImages;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.invoke.MethodHandle;
import java.nio.file.Path;

public final class GlImagesFactory {
   private GlImagesFactory() {
   }

   public static GlImages open(Path dllOverride) throws Throwable {
      Path dll = NativeLoader.locate(dllOverride, ArcFactory.defaultNativeRoot());
      return new GlImagesFactory.Impl(NativeLoader.open(dll));
   }

   private static final class Impl implements GlImages {
      private final MethodHandle adapter;
      private final MethodHandle open;
      private final MethodHandle close;
      private final MethodHandle imageTo;
      private final MethodHandle lastError;
      private final MemorySegment ready = Arena.ofAuto().allocate(8L, 8L);
      private String error = "";

      Impl(SymbolLookup lib) {
         Linker linker = Linker.nativeLinker();
         this.adapter = linker.downcallHandle(find(lib, "arc_gl_adapter"), FunctionDescriptor.of(ValueLayout.JAVA_LONG));
         this.open = linker.downcallHandle(
            find(lib, "arc_gl_images_open"),
            FunctionDescriptor.of(
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_INT,
               ValueLayout.ADDRESS,
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_LONG,
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_INT
            )
         );
         this.close = linker.downcallHandle(find(lib, "arc_gl_images_close"), FunctionDescriptor.of(ValueLayout.JAVA_INT));
         this.imageTo = linker.downcallHandle(
            find(lib, "arc_gl_image_to"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS)
         );
         this.lastError = linker.downcallHandle(
            find(lib, "arc_last_error"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), Option.critical(true)
         );
      }

      private static MemorySegment find(SymbolLookup lib, String name) {
         return lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError(NativeLoader.FILE_NAME + " lacks " + name));
      }

      @Override
      public long adapter() {
         try {
            return (long)this.adapter.invokeExact();
         } catch (Throwable var2) {
            this.error = var2.toString();
            return 0L;
         }
      }

      @Override
      public boolean open(long process, long[] textures, long fence, int width, int height) {
         try {
            boolean var10;
            try (Arena arena = Arena.ofConfined()) {
               MemorySegment handles = arena.allocate(8L * textures.length, 8L);
               MemorySegment.copy(textures, 0, handles, ValueLayout.JAVA_LONG, 0L, textures.length);
               var10 = this.worked(
                  (int)this.open.invokeExact((int)((int)process), (MemorySegment)handles, (int)textures.length, (long)fence, (int)width, (int)height)
               );
            }

            return var10;
         } catch (Throwable var13) {
            this.error = var13.toString();
            return false;
         }
      }

      @Override
      public long imageTo(int texture, int framebuffer) {
         try {
            if (this.worked((int)this.imageTo.invokeExact((int)texture, (int)framebuffer, (MemorySegment)this.ready))) {
               return this.ready.get(ValueLayout.JAVA_LONG, 0L);
            }
         } catch (Throwable var4) {
            this.error = var4.toString();
         }

         this.close();
         return 0L;
      }

      @Override
      public void close() {
         try {
            int t = (int)this.close.invokeExact();
         } catch (Throwable var2) {
            this.error = var2.toString();
         }
      }

      private boolean worked(int r) throws Throwable {
         if (r < 0) {
            this.error = ArcNative.string(this.lastError);
         }

         return r >= 0;
      }

      @Override
      public String error() {
         return this.error;
      }
   }
}
