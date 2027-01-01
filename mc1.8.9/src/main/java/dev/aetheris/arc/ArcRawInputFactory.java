package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcRawInput;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class ArcRawInputFactory {
   private ArcRawInputFactory() {
   }

   public static ArcRawInput start(Path dllOverride, int flags) throws Throwable {
      Path dll = NativeLoader.locate(dllOverride, ArcFactory.defaultNativeRoot());
      ArcRawInputFactory.Impl r = new ArcRawInputFactory.Impl(NativeLoader.open(dll));
      int rc = (int)r.start.invokeExact((int)flags);
      if (rc != 0) {
         throw new IllegalStateException("arc_rawinput_start failed (" + rc + "): " + r.describe());
      } else {
         return r;
      }
   }

   private static final class Impl implements ArcRawInput {
      private static final Linker LINKER = Linker.nativeLinker();
      private static final Option CRITICAL = Option.critical(false);
      private static final Option CRITICAL_HEAP = Option.critical(true);
      private static final VarHandle LONG = ValueLayout.JAVA_LONG.varHandle();
      private static final VarHandle INT = ValueLayout.JAVA_INT.varHandle();
      private static final long MOTION = 0L;
      private static final long PACKETS = 16L;
      private static final long ABSOLUTE = 24L;
      private static final long REFUSED = 32L;
      private static final long INJECTED = 40L;
      private static final long RUNNING = 48L;
      private static final long LOOK = 52L;
      private static final long REPAIRS = 60L;
      private static final long STATE_BYTES = 64L;
      private final SymbolLookup lib;
      final MethodHandle start;
      private final MethodHandle stop;
      private final MethodHandle lookFn;
      private final MethodHandle scale;
      private final MethodHandle settle;
      private final MethodHandle registration;
      private final MethodHandle inject;
      private final MethodHandle cursor;
      private final MethodHandle describe;
      private final MemorySegment state;

      Impl(SymbolLookup lib) throws Throwable {
         this.lib = lib;
         MethodHandle stateFn = this.handle("arc_rawinput_state", FunctionDescriptor.of(ValueLayout.JAVA_LONG), CRITICAL);
         this.start = this.handle("arc_rawinput_start", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
         this.stop = this.handle("arc_rawinput_stop", FunctionDescriptor.ofVoid());
         this.lookFn = this.handle("arc_rawinput_look", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT));
         this.scale = this.handle("arc_rawinput_scale", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT), CRITICAL);
         this.settle = this.handle("arc_rawinput_settle", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
         this.registration = this.handle("arc_rawinput_registration", FunctionDescriptor.of(ValueLayout.JAVA_INT), CRITICAL);
         this.inject = this.handle(
            "arc_rawinput_inject",
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
         );
         this.cursor = this.handle("arc_rawinput_cursor", FunctionDescriptor.of(ValueLayout.JAVA_INT));
         this.describe = this.handle(
            "arc_rawinput_describe", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), CRITICAL_HEAP
         );
         long address = (long)stateFn.invokeExact();
         if (address != 0L && (address & 63L) == 0L) {
            this.state = MemorySegment.ofAddress(address).reinterpret(64L, Arena.global(), null);
         } else {
            throw new IllegalStateException("arc_rawinput_state: bad address 0x" + Long.toHexString(address));
         }
      }

      private MethodHandle handle(String name, FunctionDescriptor fd, Option... options) {
         MemorySegment symbol = this.lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError(NativeLoader.FILE_NAME + " lacks " + name));
         return LINKER.downcallHandle(symbol, fd, options);
      }

      private static RuntimeException rethrow(Throwable t) {
         if (t instanceof RuntimeException r) {
            return r;
         } else if (t instanceof Error e) {
            throw e;
         } else {
            return new IllegalStateException(t);
         }
      }

      @Override
      public void look(int number) {
         try {
            this.lookFn.invokeExact((int)number);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }

      @Override
      public int look() {
         return (int)INT.getVolatile((MemorySegment)this.state, (long)52L);
      }

      @Override
      public void systemScale(boolean on) {
         try {
            this.scale.invokeExact((int)(on ? 1 : 0));
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }

      @Override
      public long take() {
         return (long)LONG.getAndSet((MemorySegment)this.state, (long)0L, (long)0L);
      }

      @Override
      public long absolutePackets() {
         return (long)LONG.getVolatile((MemorySegment)this.state, (long)24L);
      }

      @Override
      public long packets() {
         return (long)LONG.getVolatile((MemorySegment)this.state, (long)16L);
      }

      @Override
      public long refusedPackets() {
         return (long)LONG.getVolatile((MemorySegment)this.state, (long)32L);
      }

      @Override
      public int repairs() {
         return (int)INT.getVolatile((MemorySegment)this.state, (long)60L);
      }

      @Override
      public long injectedPackets() {
         return (long)LONG.getVolatile((MemorySegment)this.state, (long)40L);
      }

      @Override
      public boolean running() {
         return (int)INT.getVolatile((MemorySegment)this.state, (long)48L) == 1;
      }

      @Override
      public int registration() {
         try {
            return (int)this.registration.invokeExact();
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      }

      @Override
      public int inject(int usFlags, int lastX, int lastY) {
         int look;
         try {
            look = (int)this.inject.invokeExact((int)usFlags, (int)lastX, (int)lastY, (int)0);
         } catch (Throwable var6) {
            throw rethrow(var6);
         }

         if (look < 0) {
            throw new IllegalStateException("arc_rawinput_inject failed (" + look + "): " + this.describe());
         } else {
            return look;
         }
      }

      @Override
      public int cursor() {
         try {
            return (int)this.cursor.invokeExact();
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      }

      @Override
      public boolean settle(int timeoutMillis) {
         try {
            return (int)this.settle.invokeExact((int)timeoutMillis) == 0;
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }

      @Override
      public String describe() {
         byte[] buf = new byte[512];

         try {
            int n = (int)this.describe.invokeExact((MemorySegment)MemorySegment.ofArray(buf), (int)buf.length);
            return new String(buf, 0, Math.min(Math.max(n, 0), buf.length - 1), StandardCharsets.UTF_8);
         } catch (Throwable var3) {
            return "<" + var3 + ">";
         }
      }

      @Override
      public void stop() {
         try {
            this.stop.invokeExact();
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      }
   }
}
