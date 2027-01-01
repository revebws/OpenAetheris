package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcMesher;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.invoke.MethodHandle;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;

public final class ArcMesherFactory {
   private ArcMesherFactory() {
   }

   public static ArcMesher open(Path dllOverride) throws Throwable {
      Path dll = NativeLoader.locate(dllOverride, ArcFactory.defaultNativeRoot());
      return new ArcMesherFactory.Impl(NativeLoader.open(dll));
   }

   private static MemorySegment find(SymbolLookup lib, String name) {
      return lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError(NativeLoader.FILE_NAME + " lacks " + name));
   }

   private static final class Ctx implements ArcMesher.Context {
      private final ArcMesherFactory.Impl impl;
      private final MemorySegment ctx;
      private final ByteBuffer io;
      private final long[] stagingAddress = new long[4];
      private final int[] stagingBytes = new int[4];
      private final ByteBuffer[] staging = new ByteBuffer[4];
      private boolean closed;

      Ctx(ArcMesherFactory.Impl impl, MemorySegment ctx, ByteBuffer io) {
         this.impl = impl;
         this.ctx = ctx;
         this.io = io;
      }

      @Override
      public ByteBuffer io() {
         return this.io;
      }

      @Override
      public int plan(int generation) {
         try {
            return (int)this.impl.plan.invokeExact((MemorySegment)this.ctx, (int)generation);
         } catch (Throwable var3) {
            return -1;
         }
      }

      @Override
      public int emit() {
         try {
            return (int)this.impl.emit.invokeExact((MemorySegment)this.ctx);
         } catch (Throwable var2) {
            return -1;
         }
      }

      @Override
      public ByteBuffer staging(int layer) {
         long address = this.io.getLong(64 + layer * 8);
         int bytes = this.io.getInt(96 + layer * 4);
         if (address != this.stagingAddress[layer] || bytes != this.stagingBytes[layer] || this.staging[layer] == null) {
            this.stagingAddress[layer] = address;
            this.stagingBytes[layer] = bytes;
            this.staging[layer] = address != 0L && bytes > 0
               ? MemorySegment.ofAddress(address).reinterpret(bytes).asByteBuffer().order(ByteOrder.LITTLE_ENDIAN)
               : ByteBuffer.allocateDirect(0);
         }

         return this.staging[layer];
      }

      @Override
      public void close() {
         if (!this.closed) {
            this.closed = true;

            try {
               this.impl.destroy.invokeExact((MemorySegment)this.ctx);
            } catch (Throwable var2) {
            }
         }
      }
   }

   private static final class Impl implements ArcMesher {
      private final MethodHandle version;
      private final MethodHandle load;
      private final MethodHandle create;
      private final MethodHandle destroy;
      private final MethodHandle io;
      private final MethodHandle plan;
      private final MethodHandle emit;
      private final MethodHandle cycles;
      private final MethodHandle tsc;

      Impl(SymbolLookup lib) {
         Linker linker = Linker.nativeLinker();
         this.version = linker.downcallHandle(ArcMesherFactory.find(lib, "arc_nm_version"), FunctionDescriptor.of(ValueLayout.JAVA_INT));
         this.load = linker.downcallHandle(
            ArcMesherFactory.find(lib, "arc_nm_load"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG)
         );
         this.create = linker.downcallHandle(ArcMesherFactory.find(lib, "arc_nm_context_create"), FunctionDescriptor.of(ValueLayout.ADDRESS));
         this.destroy = linker.downcallHandle(ArcMesherFactory.find(lib, "arc_nm_context_destroy"), FunctionDescriptor.ofVoid(ValueLayout.ADDRESS));
         this.io = linker.downcallHandle(ArcMesherFactory.find(lib, "arc_nm_context_io"), FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS));
         this.plan = linker.downcallHandle(
            ArcMesherFactory.find(lib, "arc_nm_plan"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
         );
         this.emit = linker.downcallHandle(ArcMesherFactory.find(lib, "arc_nm_emit"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
         this.cycles = linker.downcallHandle(
            ArcMesherFactory.find(lib, "arc_nm_thread_cycles"), FunctionDescriptor.of(ValueLayout.JAVA_LONG), Option.critical(false)
         );
         this.tsc = linker.downcallHandle(ArcMesherFactory.find(lib, "arc_nm_tsc"), FunctionDescriptor.of(ValueLayout.JAVA_LONG), Option.critical(false));
      }

      @Override
      public int version() {
         try {
            return (int)this.version.invokeExact();
         } catch (Throwable var2) {
            return -1;
         }
      }

      @Override
      public int load(int[] words, int count) {
         try {
            int var5;
            try (Arena a = Arena.ofConfined()) {
               MemorySegment seg = a.allocate(count * 4L, 16L);
               MemorySegment.copy(words, 0, seg, ValueLayout.JAVA_INT, 0L, count);
               var5 = (int)this.load.invokeExact((MemorySegment)seg, (long)(count * 4L));
            }

            return var5;
         } catch (Throwable var8) {
            return -1;
         }
      }

      @Override
      public long threadCycles() {
         try {
            return (long)this.cycles.invokeExact();
         } catch (Throwable var2) {
            return 0L;
         }
      }

      @Override
      public long tsc() {
         try {
            return (long)this.tsc.invokeExact();
         } catch (Throwable var2) {
            return 0L;
         }
      }

      @Override
      public ArcMesher.Context context() {
         try {
            MemorySegment ctx = (MemorySegment)this.create.invokeExact();
            if (ctx.address() == 0L) {
               return null;
            } else {
               MemorySegment area = (MemorySegment)this.io.invokeExact((MemorySegment)ctx);
               ByteBuffer view = area.reinterpret(123616L).asByteBuffer().order(ByteOrder.LITTLE_ENDIAN);
               return new ArcMesherFactory.Ctx(this, ctx, view);
            }
         } catch (Throwable var4) {
            return null;
         }
      }
   }
}
