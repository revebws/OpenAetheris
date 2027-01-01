package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.arc.api.ArcTerrain;
import dev.aetheris.arc.api.ArcWindowProbe;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.invoke.MethodHandle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.function.Consumer;

public final class ArcProbeFactory {
   private ArcProbeFactory() {
   }

   public static ArcWindowProbe open(Path dllOverride, long parentHwnd, int flags, Consumer<String> info) throws Throwable {
      Path dll = NativeLoader.locate(dllOverride, ArcFactory.defaultNativeRoot());
      ArcProbeFactory.Probe p = new ArcProbeFactory.Probe(NativeLoader.open(dll));
      info.accept("[d3d11probe] loaded " + dll);
      int r = (int)p.open.invokeExact((long)parentHwnd, (int)flags, (int)1048576);
      if (r != 0) {
         throw new IllegalStateException("arc_probe_open failed (" + r + "): " + p.describe());
      } else {
         p.attach();
         return p;
      }
   }

   private static final class Probe implements ArcWindowProbe {
      private static final Linker LINKER = Linker.nativeLinker();
      private static final Option CRITICAL = Option.critical(false);
      private static final Option CRITICAL_HEAP = Option.critical(true);
      private static final int BATCH_BYTES = 24;
      private static final int MAX_BATCHES = 256;
      private final SymbolLookup lib;
      final MethodHandle open;
      private final MethodHandle vertices;
      private final MethodHandle vertexBytes;
      private final MethodHandle frame;
      private final MethodHandle textureCreate;
      private final MethodHandle textureUpdate;
      private final MethodHandle window;
      private final MethodHandle capture;
      private final MethodHandle stats;
      private final MethodHandle resetMax;
      private final MethodHandle describe;
      private final MethodHandle close;
      private final Arena arena = Arena.ofShared();
      private final MemorySegment batches = this.arena.allocate(6144L, 8L);
      private final long[] statBuf = new long[26];
      private MemorySegment vtx;
      private int vtxBytes;
      private boolean closed;
      private int vtxPos;
      private int batchCount;
      private boolean inUi;
      private float uiW;
      private float uiH;
      private int uiTexture;
      private int uiStart;
      private long droppedQuads;
      private final ArcProbeFactory.Probe.Recorder recorder = new ArcProbeFactory.Probe.Recorder();

      Probe(SymbolLookup lib) {
         this.lib = lib;
         this.open = this.handle(
            "arc_probe_open", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
         );
         this.vertices = this.handle("arc_probe_vertices", FunctionDescriptor.of(ValueLayout.JAVA_LONG), CRITICAL);
         this.vertexBytes = this.handle("arc_probe_vertex_bytes", FunctionDescriptor.of(ValueLayout.JAVA_INT), CRITICAL);
         this.frame = this.handle(
            "arc_probe_frame", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
         );
         this.textureCreate = this.handle(
            "arc_probe_texture_create",
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS),
            CRITICAL_HEAP
         );
         this.textureUpdate = this.handle(
            "arc_probe_texture_update",
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS),
            CRITICAL_HEAP
         );
         this.window = this.handle(
            "arc_probe_window", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
         );
         this.capture = this.handle("arc_probe_capture", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
         this.stats = this.handle("arc_probe_stats", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), CRITICAL_HEAP);
         this.resetMax = this.handle("arc_probe_reset_max", FunctionDescriptor.ofVoid(), CRITICAL);
         this.describe = this.handle(
            "arc_probe_describe", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), CRITICAL_HEAP
         );
         this.close = this.handle("arc_probe_close", FunctionDescriptor.ofVoid());
      }

      private MethodHandle handle(String name, FunctionDescriptor fd, Option... options) {
         MemorySegment symbol = this.lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError(NativeLoader.FILE_NAME + " lacks " + name));
         return LINKER.downcallHandle(symbol, fd, options);
      }

      void attach() throws Throwable {
         long base = (long)this.vertices.invokeExact();
         this.vtxBytes = (int)this.vertexBytes.invokeExact();
         this.vtx = MemorySegment.ofAddress(base).reinterpret(this.vtxBytes);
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
      public ArcRenderer renderer() {
         return this.recorder;
      }

      @Override
      public int present(long parentHwnd) {
         if (this.closed) {
            return -2;
         } else {
            if (this.inUi) {
               this.recorder.uiEnd();
            }

            int n = this.batchCount;
            this.batchCount = 0;
            this.vtxPos = 0;

            try {
               return (int)this.frame.invokeExact((long)parentHwnd, (MemorySegment)this.batches, (int)n);
            } catch (Throwable var5) {
               throw rethrow(var5);
            }
         }
      }

      @Override
      public int windowOp(int op, int a, int b) {
         try {
            return (int)this.window.invokeExact((int)op, (int)a, (int)b);
         } catch (Throwable var5) {
            throw rethrow(var5);
         }
      }

      @Override
      public boolean capture(String path) {
         try {
            boolean var5;
            try (Arena a = Arena.ofConfined()) {
               byte[] utf8 = path.getBytes(StandardCharsets.UTF_8);
               MemorySegment s = a.allocate(utf8.length + 1L);
               MemorySegment.copy(MemorySegment.ofArray(utf8), 0L, s, 0L, utf8.length);
               var5 = (int)this.capture.invokeExact((MemorySegment)s) == 0;
            }

            return var5;
         } catch (Throwable var8) {
            throw rethrow(var8);
         }
      }

      @Override
      public long[] stats() {
         try {
            int n = (int)this.stats.invokeExact((MemorySegment)MemorySegment.ofArray(this.statBuf), (int)this.statBuf.length);
            return n == this.statBuf.length ? (long[])this.statBuf.clone() : new long[26];
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      }

      @Override
      public void resetMax() {
         try {
            this.resetMax.invokeExact();
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      }

      @Override
      public String describe() {
         byte[] buf = new byte[1024];

         try {
            int n = (int)this.describe.invokeExact((MemorySegment)MemorySegment.ofArray(buf), (int)buf.length);
            String s = new String(buf, 0, Math.min(Math.max(n, 0), buf.length - 1), StandardCharsets.UTF_8);
            return this.droppedQuads > 0L ? s + " | dropped quads " + this.droppedQuads : s;
         } catch (Throwable var4) {
            return "<" + var4 + ">";
         }
      }

      @Override
      public void close() {
         if (!this.closed) {
            this.closed = true;

            try {
               this.close.invokeExact();
            } catch (Throwable var2) {
               throw rethrow(var2);
            }
         }
      }

      private void flushBatch() {
         int quads = (this.vtxPos - this.uiStart) / 80;
         if (quads > 0 && this.batchCount < 256) {
            long o = this.batchCount * 24L;
            this.batches.set(ValueLayout.JAVA_FLOAT, o, this.uiW);
            this.batches.set(ValueLayout.JAVA_FLOAT, o + 4L, this.uiH);
            this.batches.set(ValueLayout.JAVA_INT, o + 8L, this.uiTexture);
            this.batches.set(ValueLayout.JAVA_INT, o + 12L, this.uiStart);
            this.batches.set(ValueLayout.JAVA_INT, o + 16L, quads);
            this.batches.set(ValueLayout.JAVA_INT, o + 20L, 0);
            this.batchCount++;
         } else if (quads > 0) {
            this.droppedQuads += quads;
         }

         this.uiStart = this.vtxPos;
      }

      private static byte[] toRgba(int[] argb, int count) {
         byte[] out = new byte[count * 4];
         int i = 0;

         for (int o = 0; i < count; o += 4) {
            int p = argb[i];
            out[o] = (byte)(p >>> 16);
            out[o + 1] = (byte)(p >>> 8);
            out[o + 2] = (byte)p;
            out[o + 3] = (byte)(p >>> 24);
            i++;
         }

         return out;
      }

      private static int rgba(int argb) {
         return argb & -16711936 | argb >>> 16 & 0xFF | (argb & 0xFF) << 16;
      }

      private final class Recorder implements ArcRenderer {
         @Override
         public String describe() {
            return Probe.this.describe();
         }

         @Override
         public String backendId() {
            return "d3d11-probe";
         }

         @Override
         public boolean inFrame() {
            return !Probe.this.closed;
         }

         @Override
         public void beginFrame() {
         }

         @Override
         public void endFrame() {
         }

         @Override
         public int createTexture(int width, int height, int[] argb, boolean linear, boolean clamp) {
            int flags = (linear ? 1 : 0) | (clamp ? 2 : 0);

            try {
               return (int)Probe.this.textureCreate
                  .invokeExact((int)width, (int)height, (int)flags, (MemorySegment)MemorySegment.ofArray(ArcProbeFactory.Probe.toRgba(argb, width * height)));
            } catch (Throwable var8) {
               throw ArcProbeFactory.Probe.rethrow(var8);
            }
         }

         @Override
         public boolean updateTexture(int handle, int width, int height, int[] argb) {
            try {
               return (int)Probe.this.textureUpdate
                     .invokeExact(
                        (int)handle, (int)width, (int)height, (MemorySegment)MemorySegment.ofArray(ArcProbeFactory.Probe.toRgba(argb, width * height))
                     )
                  == 0;
            } catch (Throwable var6) {
               throw ArcProbeFactory.Probe.rethrow(var6);
            }
         }

         @Override
         public int textureGlName(int handle) {
            return 0;
         }

         @Override
         public boolean uiBegin(float guiWidth, float guiHeight, int texture, int handbackGlName) {
            if (!Probe.this.closed && !Probe.this.inUi) {
               Probe.this.inUi = true;
               Probe.this.uiW = guiWidth;
               Probe.this.uiH = guiHeight;
               Probe.this.uiTexture = texture;
               Probe.this.uiStart = Probe.this.vtxPos;
               return true;
            } else {
               return false;
            }
         }

         private void vertex(long o, float x, float y, float u, float v, int c) {
            Probe.this.vtx.set(ValueLayout.JAVA_FLOAT, o, x);
            Probe.this.vtx.set(ValueLayout.JAVA_FLOAT, o + 4L, y);
            Probe.this.vtx.set(ValueLayout.JAVA_FLOAT, o + 8L, u);
            Probe.this.vtx.set(ValueLayout.JAVA_FLOAT, o + 12L, v);
            Probe.this.vtx.set(ValueLayout.JAVA_INT, o + 16L, c);
         }

         @Override
         public void uiQuad(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb) {
            if (Probe.this.inUi) {
               if (Probe.this.vtxPos + 80 > Probe.this.vtxBytes) {
                  Probe.this.droppedQuads++;
               } else {
                  long o = Probe.this.vtxPos;
                  int c = ArcProbeFactory.Probe.rgba(argb);
                  this.vertex(o, x0, y0, u0, v0, c);
                  this.vertex(o + 20L, x0, y1, u0, v1, c);
                  this.vertex(o + 40L, x1, y0, u1, v0, c);
                  this.vertex(o + 60L, x1, y1, u1, v1, c);
                  Probe.this.vtxPos += 80;
               }
            }
         }

         @Override
         public void uiRect(float x0, float y0, float x1, float y1, int argb) {
            this.uiQuad(x0, y0, x1, y1, -1.0F, -1.0F, -1.0F, -1.0F, argb);
         }

         @Override
         public boolean uiEnd() {
            if (!Probe.this.inUi) {
               return false;
            } else {
               Probe.this.inUi = false;
               Probe.this.flushBatch();
               return true;
            }
         }

         @Override
         public ArcTerrain terrain() {
            return null;
         }

         @Override
         public ArcEntity entity() {
            return null;
         }

         @Override
         public boolean failed() {
            return Probe.this.closed;
         }

         @Override
         public void resetStats() {
         }

         @Override
         public ArcStats stats() {
            return null;
         }

         @Override
         public String probeVulkanOnGameWindow() {
            return "not supported by the D3D11 window probe";
         }

         @Override
         public void shutdown() {
            Probe.this.close();
         }
      }
   }
}
