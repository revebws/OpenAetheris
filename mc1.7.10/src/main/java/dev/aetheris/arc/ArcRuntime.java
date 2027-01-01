package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.arc.api.ArcOptions;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcShaders;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.arc.api.ArcTerrain;
import dev.aetheris.arc.api.CompatUpload;
import dev.aetheris.arc.api.EntityStream;
import dev.aetheris.arc.api.KeptPasses;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

final class ArcRuntime implements ArcRenderer, ArcTerrain, ArcEntity {
   private final MemorySegment cmd;
   private final MemorySegment vtx;
   private final int slots;
   private long framesEnded;
   private final int cmdSlotBytes;
   private final int vtxSlotBytes;
   private final int path;
   private final String ringNote;
   private final Consumer<String> warn;
   private int slot = -1;
   private long cmdSlotOff;
   private int cmdPos;
   private int cmdSubmitted;
   private long vtxSlotOff;
   private int vtxPos;
   private boolean inUi;
   private int uiVtxStart;
   private int uiQuads;
   private boolean failed;
   private boolean deviceGone;
   private boolean meshesQueued = true;
   private long droppedQuads;
   private final boolean terrain;
   private final boolean terrainIndirect;
   private boolean inTerrain;
   private final boolean entity;
   private final boolean entityGlint;
   private final boolean entityPaired;
   private final boolean entityScene;
   private boolean inEntity;
   private final boolean d3d11;
   private int lastFlags;
   private final int[] readbackSize = new int[2];
   private MemorySegment imageReady;
   private final ArcRuntime.Shaders shaders;
   private final ArcRuntime.CompatPass compat;
   private final boolean compatPost;
   private final boolean compatMotion;
   private final boolean compatParticles;
   private final boolean compatLabel;
   private final boolean compatDefer;
   private final boolean compatKeep;
   private boolean inCompat;
   private static final int REFUSED_FRAMES = 100;
   private int refusedFrames;
   private boolean refusedNews;
   private long refusedTold;
   private static final boolean STREAM = Boolean.getBoolean("aetheris.diag.stream");
   private static final long[] STREAM_OPS = new long[256];
   private long streamCmdBytes;
   private long streamVtxBytes;
   private static final int TERRAIN_RESERVE = 1024;
   private boolean solidHoles;
   private static final int ENTITY_RESERVE = 512;
   private SceneWords sceneWords;
   private EntityPacket packet;
   private static final boolean PACK_CHECK = Boolean.getBoolean("aetheris.arc.packCheck");
   private long packChecks;
   private long packMismatches;
   private int blockAt = -1;
   private int blockRanged;
   private int blockTail;
   private boolean blockUsed;
   private long blockFallbacks;
   private ByteBuffer[] slotBuffers;
   private boolean inBeforePass;
   private static final int COMPAT_CMD_RESERVE = 65536;
   private static final int COMPAT_VTX_RESERVE = 1048576;
   private boolean marks;

   ArcRuntime(MemorySegment ringInfo, ArcOptions options) {
      this.d3d11 = options.d3d11 || options.vulkan;
      long cmdBase = ringInfo.get(ValueLayout.JAVA_LONG, 0L);
      long vtxBase = ringInfo.get(ValueLayout.JAVA_LONG, 8L);
      this.slots = ringInfo.get(ValueLayout.JAVA_INT, 16L);
      this.cmdSlotBytes = ringInfo.get(ValueLayout.JAVA_INT, 20L);
      this.vtxSlotBytes = ringInfo.get(ValueLayout.JAVA_INT, 24L);
      this.path = ringInfo.get(ValueLayout.JAVA_INT, 32L);
      int caps = ringInfo.get(ValueLayout.JAVA_INT, 28L);
      this.terrain = (caps & 32) != 0;
      this.terrainIndirect = (caps & 64) != 0;
      this.entity = (caps & 128) != 0;
      this.entityGlint = this.entity && (caps & 256) != 0;
      this.entityPaired = this.entity && (caps & 512) != 0;
      this.entityScene = this.entity && (caps & 1024) != 0;
      this.compat = options.compat && (caps & 65536) != 0 ? new ArcRuntime.CompatPass() : null;
      this.compatPost = (caps & 131072) != 0;
      this.compatMotion = (caps & 2097152) != 0;
      this.compatParticles = (caps & 8388608) != 0;
      this.compatLabel = (caps & 262144) != 0;
      this.compatDefer = (caps & 524288) != 0;
      this.compatKeep = (caps & 17301504) != 0;
      this.shaders = (caps & 1048576) != 0 && ArcNative.D.SHADERS_LOAD != null ? new ArcRuntime.Shaders() : null;
      this.cmd = MemorySegment.ofAddress(cmdBase).reinterpret((long)this.slots * this.cmdSlotBytes);
      this.vtx = MemorySegment.ofAddress(vtxBase).reinterpret((long)this.slots * this.vtxSlotBytes);
      this.ringNote = " | ring " + this.slots + " x (" + (this.cmdSlotBytes >> 10) + " KiB cmd + " + (this.vtxSlotBytes >> 10) + " KiB vtx)";
      this.warn = options.warn;
   }

   @Override
   public String describe() {
      ArcNative.workerIdle();
      return ArcNative.string(ArcNative.H.DESCRIBE) + this.ringNote;
   }

   @Override
   public String backendId() {
      if (this.path == 16) {
         return "d3d11";
      } else if (this.path == 64) {
         return "d3d12";
      } else if (this.path == 32) {
         return "vulkan";
      } else {
         return this.path == 1 ? "gl44-persistent" : "gl33-stream";
      }
   }

   @Override
   public boolean inFrame() {
      return this.slot >= 0;
   }

   @Override
   public boolean failed() {
      return this.failed;
   }

   @Override
   public boolean deviceGone() {
      return this.deviceGone;
   }

   private void fail(String what, int code) {
      if (!this.failed) {
         this.failed = true;
         this.deviceGone = code == -8;
         this.warn
            .accept("[arc] " + what + " failed (" + code + "): " + ArcNative.string(ArcNative.H.LAST_ERROR) + " - ARC disabled, rendering the vanilla way");
      }
   }

   private boolean submitted(String what, int code) {
      if (code == 0) {
         return true;
      } else if (code == -1 && ArcNative.D.REFUSED != null) {
         this.refusedNews = true;
         return true;
      } else {
         this.fail(what, code);
         return false;
      }
   }

   @Override
   public long refused() {
      return refused(MemorySegment.NULL, 0);
   }

   private static long refused(MemorySegment out, int bytes) {
      if (ArcNative.D.REFUSED == null) {
         return 0L;
      } else {
         try {
            return (long)ArcNative.D.REFUSED.invokeExact((MemorySegment)out, (int)bytes);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }
   }

   private void tellRefused() {
      long now = this.refused();
      if (now != this.refusedTold) {
         this.refusedTold = now;
         byte[] text = new byte[8192];
         refused(MemorySegment.ofArray(text), text.length);
         int len = 0;

         while (text[len] != 0) {
            len++;
         }

         if (len > 0) {
            for (String line : new String(text, 0, len, StandardCharsets.UTF_8).split("\n")) {
               this.warn.accept("[arc] refused, left out of the picture: " + line);
            }
         }
      }
   }

   @Override
   public void beginFrame() {
      if (!this.failed) {
         if (this.slot >= 0) {
            this.endFrame();
         }

         int s;
         try {
            s = (int)ArcNative.H.BEGIN_FRAME.invokeExact();
         } catch (Throwable var3) {
            throw rethrow(var3);
         }

         if (s < 0) {
            this.fail("arc_begin_frame", s);
         } else {
            this.slot = s;
            this.cmdSlotOff = (long)s * this.cmdSlotBytes;
            this.vtxSlotOff = (long)s * this.vtxSlotBytes;
            this.cmdPos = 0;
            this.cmdSubmitted = 0;
            this.vtxPos = 0;
            this.blockAt = -1;
            this.blockUsed = false;
         }
      }
   }

   @Override
   public void endFrame() {
      if (this.slot >= 0) {
         this.beforePass(0);
         this.closeCompat();
         if (this.inUi || this.inTerrain || this.inEntity) {
            this.inUi = false;
            this.inTerrain = false;
            this.inEntity = false;
            this.cmdPos = this.cmdSubmitted;
         }

         this.slot = -1;
         if (STREAM) {
            this.streamCmdBytes = this.streamCmdBytes + this.cmdPos;
            this.streamVtxBytes = this.streamVtxBytes + this.vtxPos;
         }

         int r;
         try {
            r = this.d3d11 ? (int)ArcNative.H.END_FRAME_BLOCKING.invokeExact() : (int)ArcNative.H.END_FRAME.invokeExact();
         } catch (Throwable var3) {
            throw rethrow(var3);
         }

         if (r < 0) {
            this.lastFlags = 2;
            this.fail("arc_end_frame", r);
         } else {
            this.lastFlags = r;
            this.framesEnded++;
            if (!this.d3d11) {
               this.refusedFrames = this.refusedNews ? this.refusedFrames + 1 : 0;
               if (this.refusedFrames >= 100) {
                  this.fail("commands refused in " + this.refusedFrames + " frames in a row: arc_submit", -1);
               }
            }

            if (this.refusedNews && this.refusedTold == 0L || (this.framesEnded & 127L) == 0L) {
               this.tellRefused();
            }

            this.refusedNews = false;
         }
      }
   }

   @Override
   public int lastFrameFlags() {
      return this.lastFlags;
   }

   @Override
   public int frameFlags(long frame) {
      if (ArcNative.D.FRAME_FLAGS != null && frame >= 0L) {
         try {
            return (int)ArcNative.D.FRAME_FLAGS.invokeExact((long)frame);
         } catch (Throwable var4) {
            throw rethrow(var4);
         }
      } else {
         return -1;
      }
   }

   @Override
   public boolean workerClock(long[] out) {
      if (ArcNative.D.WORKER_CLOCK == null) {
         return false;
      } else {
         try {
            return (int)ArcNative.D.WORKER_CLOCK.invokeExact((MemorySegment)MemorySegment.ofArray(out)) == 1;
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }
   }

   @Override
   public long[] workerStats() {
      if (ArcNative.D.WORKER_STATS == null) {
         return null;
      } else {
         long[] s = new long[74];

         try {
            int n = (int)ArcNative.D.WORKER_STATS.invokeExact((MemorySegment)MemorySegment.ofArray(s), (int)s.length);
            return n == s.length ? s : (n >= 46 ? Arrays.copyOf(s, n) : null);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }
   }

   @Override
   public long[] sceneCounts() {
      if (ArcNative.D.SCENE_COUNTS == null) {
         return null;
      } else {
         long[] s = new long[8];

         try {
            int n = (int)ArcNative.D.SCENE_COUNTS.invokeExact((MemorySegment)MemorySegment.ofArray(s), (int)s.length);
            return n == s.length ? s : null;
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }
   }

   @Override
   public long framesLost() {
      try {
         return (long)ArcNative.H.FRAMES_LOST.invokeExact();
      } catch (Throwable var2) {
         throw rethrow(var2);
      }
   }

   @Override
   public boolean sceneTarget(int width, int height, boolean depth) {
      if (!this.failed && this.slot < 0) {
         int r;
         try {
            r = (int)ArcNative.H.SCENE_TARGET.invokeExact((int)width, (int)height, (int)(depth ? 1 : 0));
         } catch (Throwable var6) {
            throw rethrow(var6);
         }

         if (r < 0) {
            this.warn.accept("[arc] arc_scene_target failed (" + r + "): " + ArcNative.string(ArcNative.H.LAST_ERROR));
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public void clearColor(float r, float g, float b, float a) {
      try {
         ArcNative.workerRoom();
         ArcNative.H.SET_CLEAR_COLOR.invokeExact((float)r, (float)g, (float)b, (float)a);
      } catch (Throwable var6) {
         throw rethrow(var6);
      }
   }

   @Override
   public int windowRefreshHz(long hwnd) {
      try {
         return (int)ArcNative.W.REFRESH_HZ.invokeExact((long)hwnd);
      } catch (Throwable var4) {
         throw rethrow(var4);
      }
   }

   @Override
   public void presentInterval(long nanos) {
      try {
         ArcNative.workerRoom();
         ArcNative.H.SET_PRESENT_INTERVAL.invokeExact((long)Math.max(0L, nanos));
      } catch (Throwable var4) {
         throw rethrow(var4);
      }
   }

   @Override
   public int ringSlots() {
      return this.slots;
   }

   @Override
   public boolean framesAhead(int frames) {
      try {
         ArcNative.workerIdle();
         ArcNative.W.FRAMES_AHEAD.invokeExact((int)Math.max(0, frames));
         return true;
      } catch (Throwable var3) {
         this.warn.accept("[arc] arc_set_frames_ahead unavailable: " + var3);
         return false;
      }
   }

   @Override
   public boolean tune(int key, long value) {
      if (!this.failed && this.slot < 0 && ArcNative.D.TUNE != null) {
         try {
            boolean set = (int)ArcNative.D.TUNE.invokeExact((int)key, (long)value) == 1;
            if (set && key == 16) {
               this.meshesQueued = value != 0L;
            }

            return set;
         } catch (Throwable var5) {
            throw rethrow(var5);
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean windowShow(long hwnd, int cmd) {
      try {
         int r = (int)ArcNative.U.SHOW_WINDOW.invokeExact((long)hwnd, (int)cmd);
         return true;
      } catch (Throwable var5) {
         this.warn.accept("[arc] ShowWindow unavailable: " + var5);
         return false;
      }
   }

   @Override
   public boolean windowResize(long hwnd, int width, int height) {
      try {
         return (int)ArcNative.U.SET_WINDOW_POS.invokeExact((long)hwnd, (long)0L, (int)0, (int)0, (int)width, (int)height, (int)22) != 0;
      } catch (Throwable var6) {
         this.warn.accept("[arc] SetWindowPos unavailable: " + var6);
         return false;
      }
   }

   @Override
   public long foregroundWindow() {
      try {
         return (long)ArcNative.U.GET_FOREGROUND.invokeExact();
      } catch (Throwable var2) {
         return 0L;
      }
   }

   @Override
   public int[] windowBorderless(long hwnd, boolean on) {
      if (this.slot >= 0) {
         return null;
      } else {
         int[] size = new int[2];

         int r;
         try (Arena arena = Arena.ofConfined()) {
            MemorySegment w = arena.allocate(4L);
            MemorySegment h = arena.allocate(4L);
            r = (int)ArcNative.W.BORDERLESS.invokeExact((long)hwnd, (int)(on ? 1 : 0), (MemorySegment)w, (MemorySegment)h);
            size[0] = w.get(ValueLayout.JAVA_INT, 0L);
            size[1] = h.get(ValueLayout.JAVA_INT, 0L);
         } catch (Throwable var11) {
            this.warn.accept("[arc] arc_window_borderless unavailable: " + var11);
            return null;
         }

         if (r < 0) {
            this.warn.accept("[arc] arc_window_borderless failed (" + r + "): " + ArcNative.string(ArcNative.H.LAST_ERROR));
            return null;
         } else {
            return size;
         }
      }
   }

   @Override
   public boolean setWindow(long parentHwnd, boolean hidden) {
      if (!this.failed && this.slot < 0) {
         int r;
         try {
            r = (int)ArcNative.H.SET_WINDOW.invokeExact((long)parentHwnd, (int)(hidden ? 1 : 0));
         } catch (Throwable var6) {
            throw rethrow(var6);
         }

         if (r < 0) {
            this.warn.accept("[arc] arc_set_window failed (" + r + "): " + ArcNative.string(ArcNative.H.LAST_ERROR));
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean requestReadback() {
      if (!this.failed && this.slot >= 0) {
         try {
            ArcNative.workerIdle();
            return (int)ArcNative.H.READBACK_REQUEST.invokeExact() == 0;
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean readbackNow() {
      if (!this.failed && this.slot >= 0 && ArcNative.D.READBACK_NOW != null) {
         this.beforePass(0);
         this.closeCompat();
         if (!this.inUi && !this.inTerrain && !this.inEntity && this.cmdPos == this.cmdSubmitted) {
            try {
               return (int)ArcNative.D.READBACK_NOW.invokeExact() == 1;
            } catch (Throwable var2) {
               throw rethrow(var2);
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public int pollReadback(byte[] rgba, int[] size) {
      return this.pollReadback(rgba != null ? MemorySegment.ofArray(rgba) : MemorySegment.NULL, size);
   }

   @Override
   public int pollReadback(ByteBuffer rgba, int[] size) {
      return this.pollReadback(MemorySegment.ofBuffer(rgba.duplicate().clear()), size);
   }

   private int pollReadback(MemorySegment out, int[] size) {
      try {
         MemorySegment sizes = MemorySegment.ofArray(this.readbackSize);
         long cap = out.byteSize();
         ArcNative.workerIdle();
         int r = (int)ArcNative.H.READBACK_POLL.invokeExact((MemorySegment)out, (long)cap, (MemorySegment)sizes, (MemorySegment)sizes.asSlice(4L));
         if (size != null && size.length >= 2) {
            size[0] = this.readbackSize[0];
            size[1] = this.readbackSize[1];
         }

         return r;
      } catch (Throwable var7) {
         throw rethrow(var7);
      }
   }

   @Override
   public long adapter() {
      if (!this.failed && ArcNative.D.ADAPTER != null) {
         try {
            return (long)ArcNative.D.ADAPTER.invokeExact();
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      } else {
         return 0L;
      }
   }

   @Override
   public boolean openImages(long process, long[] textures, long fence, int width, int height) {
      if (!this.failed && this.slot < 0 && ArcNative.D.IMAGES_OPEN != null) {
         int r;
         try (Arena arena = Arena.ofConfined()) {
            MemorySegment handles = arena.allocate(8L * textures.length, 8L);
            MemorySegment.copy(textures, 0, handles, ValueLayout.JAVA_LONG, 0L, textures.length);
            r = (int)ArcNative.D.IMAGES_OPEN
               .invokeExact((int)((int)process), (MemorySegment)handles, (int)textures.length, (long)fence, (int)width, (int)height);
         } catch (Throwable var14) {
            throw rethrow(var14);
         }

         if (r < 0) {
            this.warn.accept("[arc] arc_images_open failed (" + r + "): " + ArcNative.string(ArcNative.H.LAST_ERROR));
         }

         return r == 0;
      } else {
         return false;
      }
   }

   @Override
   public void closeImages() {
      if (!this.failed && this.slot < 0 && ArcNative.D.IMAGES_CLOSE != null) {
         try {
            int t = (int)ArcNative.D.IMAGES_CLOSE.invokeExact();
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      }
   }

   @Override
   public long imageTo(int texture) {
      if (this.failed || ArcNative.D.IMAGE_TO == null) {
         return -2L;
      } else if (this.slot < 0) {
         return 0L;
      } else {
         this.beforePass(0);
         this.closeCompat();
         if (!this.inUi && !this.inTerrain && !this.inEntity && this.cmdPos == this.cmdSubmitted) {
            if (this.imageReady == null) {
               this.imageReady = Arena.ofAuto().allocate(8L, 8L);
            }

            try {
               int r = (int)ArcNative.D.IMAGE_TO.invokeExact((int)texture, (MemorySegment)this.imageReady);
               return r == 1 ? this.imageReady.get(ValueLayout.JAVA_LONG, 0L) : (r == 0 ? 0L : (r == -2 ? -2L : -1L));
            } catch (Throwable var3) {
               throw rethrow(var3);
            }
         } else {
            return -1L;
         }
      }
   }

   @Override
   public long framesEnded() {
      return this.framesEnded;
   }

   @Override
   public long framesCompleted() {
      if (this.failed) {
         return -1L;
      } else {
         try {
            return (long)ArcNative.H.FRAMES_COMPLETED.invokeExact();
         } catch (Throwable var2) {
            throw rethrow(var2);
         }
      }
   }

   private static int header(int op, int words) {
      if (STREAM) {
         STREAM_OPS[(op & 127) * 2]++;
         STREAM_OPS[(op & 127) * 2 + 1] = STREAM_OPS[(op & 127) * 2 + 1] + words;
      }

      return op | words << 16;
   }

   @Override
   public long[] streamStats() {
      if (!STREAM) {
         return null;
      } else {
         long[] out = new long[3 + STREAM_OPS.length];
         out[0] = this.framesEnded;
         out[1] = this.streamCmdBytes;
         out[2] = this.streamVtxBytes;
         System.arraycopy(STREAM_OPS, 0, out, 3, STREAM_OPS.length);
         return out;
      }
   }

   private void word(int v) {
      this.cmd.set(ValueLayout.JAVA_INT, this.cmdSlotOff + this.cmdPos, v);
      this.cmdPos += 4;
   }

   @Override
   public boolean uiBegin(float guiWidth, float guiHeight, int texture, int handbackGlName) {
      this.beforePass(1);
      this.closeCompat();
      if (this.slot >= 0 && !this.failed && !this.inUi && !this.inTerrain && !this.inEntity && this.cmdPos + 48 <= this.cmdSlotBytes) {
         this.word(header(1, 3));
         this.word(1);
         this.word(handbackGlName);
         this.word(header(3, 3));
         this.word(Float.floatToRawIntBits(guiWidth));
         this.word(Float.floatToRawIntBits(guiHeight));
         this.word(header(4, 2));
         this.word(texture);
         this.inUi = true;
         this.vtxPos = Math.min(this.vtxSlotBytes, (this.vtxPos + 80 - 1) / 80 * 80);
         this.uiVtxStart = this.vtxPos;
         this.uiQuads = 0;
         return true;
      } else {
         return false;
      }
   }

   private static int rgba(int argb) {
      return argb & -16711936 | argb >>> 16 & 0xFF | (argb & 0xFF) << 16;
   }

   private void vertex(long o, float x, float y, float u, float v, int rgba) {
      this.vtx.set(ValueLayout.JAVA_FLOAT, o, x);
      this.vtx.set(ValueLayout.JAVA_FLOAT, o + 4L, y);
      this.vtx.set(ValueLayout.JAVA_FLOAT, o + 8L, u);
      this.vtx.set(ValueLayout.JAVA_FLOAT, o + 12L, v);
      this.vtx.set(ValueLayout.JAVA_INT, o + 16L, rgba);
   }

   @Override
   public void uiQuad(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb) {
      if (this.inUi) {
         if (this.vtxPos + 80 > this.vtxSlotBytes) {
            this.droppedQuads++;
         } else {
            long o = this.vtxSlotOff + this.vtxPos;
            int c = rgba(argb);
            this.vertex(o, x0, y0, u0, v0, c);
            this.vertex(o + 20L, x0, y1, u0, v1, c);
            this.vertex(o + 40L, x1, y0, u1, v0, c);
            this.vertex(o + 60L, x1, y1, u1, v1, c);
            this.vtxPos += 80;
            this.uiQuads++;
         }
      }
   }

   @Override
   public void uiRect(float x0, float y0, float x1, float y1, int argb) {
      this.uiQuad(x0, y0, x1, y1, -1.0F, -1.0F, -1.0F, -1.0F, argb);
   }

   @Override
   public boolean uiEnd() {
      if (!this.inUi) {
         return false;
      } else {
         this.inUi = false;
         if (this.uiQuads > 0) {
            this.word(header(5, 3));
            this.word(this.uiVtxStart);
            this.word(this.uiQuads);
         }

         this.word(header(2, 1));

         int r;
         try {
            ArcNative.workerRoom();
            r = (int)ArcNative.H.SUBMIT.invokeExact((int)this.slot, (int)this.cmdSubmitted, (int)this.cmdPos);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }

         this.cmdSubmitted = this.cmdPos;
         return this.submitted("arc_submit", r);
      }
   }

   @Override
   public ArcTerrain terrain() {
      return this.terrain ? this : null;
   }

   @Override
   public boolean indirect() {
      return this.terrainIndirect;
   }

   @Override
   public int buildMesh(ByteBuffer blockVertices, int vertexCount, boolean keepOrder, int ox, int oy, int oz) {
      return this.buildMesh(blockVertices, vertexCount, keepOrder ? 1 : 0, ox, oy, oz);
   }

   @Override
   public int buildFineMesh(ByteBuffer blockVertices, int vertexCount, int ox, int oy, int oz) {
      return this.buildMesh(blockVertices, vertexCount, 3, ox, oy, oz);
   }

   private int buildMesh(ByteBuffer blockVertices, int vertexCount, int flags, int ox, int oy, int oz) {
      if (vertexCount <= 0) {
         return 0;
      } else if (blockVertices.isDirect() && vertexCount * 28L <= blockVertices.remaining()) {
         long address = MemorySegment.ofBuffer(blockVertices).address();

         try {
            return (int)ArcNative.H.MESH_BUILD.invokeExact((int)1, (long)address, (int)vertexCount, (int)flags, (int)ox, (int)oy, (int)oz);
         } catch (Throwable var10) {
            throw rethrow(var10);
         }
      } else {
         return -2;
      }
   }

   @Override
   public int commitMesh(int handle) {
      try {
         return (int)ArcNative.H.MESH_COMMIT.invokeExact((int)handle);
      } catch (Throwable var3) {
         throw rethrow(var3);
      }
   }

   @Override
   public void releaseMesh(int handle) {
      if (handle > 0) {
         try {
            ArcNative.H.MESH_RELEASE.invokeExact((int)handle);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }
   }

   @Override
   public boolean passBegin() {
      return this.passBegin(0);
   }

   @Override
   public boolean passBegin(int handbackGlName) {
      this.beforePass(2);
      this.closeCompat();
      if (this.slot >= 0 && !this.failed && !this.inUi && !this.inTerrain && !this.inEntity && this.cmdPos + 1024 <= this.cmdSlotBytes) {
         this.word(header(1, 3));
         this.word(2);
         this.word(handbackGlName);
         this.inTerrain = true;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void texture(int handle) {
      if (this.inTerrain) {
         this.word(header(4, 2));
         this.word(handle);
      }
   }

   @Override
   public void lightmap(int glName) {
      if (this.inTerrain) {
         this.word(header(11, 2));
         this.word(glName);
      }
   }

   @Override
   public boolean lights(float[] lights, int count) {
      if (this.inTerrain && count >= 0 && count <= 16 && this.cmdPos + 8 + count * 16 + 8 <= this.cmdSlotBytes) {
         this.word(header(26, 1 + count * 4));

         for (int i = 0; i < count * 4; i++) {
            this.word(Float.floatToRawIntBits(lights[i]));
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean list(int layer, int[] handles, int count) {
      if (!this.inTerrain) {
         return false;
      } else {
         int perCmd = 65532;
         int cmds = count == 0 ? 1 : (count + 65532 - 1) / 65532;
         long bytes = 4L * (count + 3L * cmds);
         if (this.cmdPos + bytes + 1024L > this.cmdSlotBytes) {
            return false;
         } else {
            int at = 0;

            for (int c = 0; c < cmds; c++) {
               int n = Math.min(65532, count - at);
               this.word(header(6, 3 + n));
               this.word(layer);
               this.word(c == 0 ? 0 : 1);
               long o = this.cmdSlotOff + this.cmdPos;
               MemorySegment.copy(handles, at, this.cmd, ValueLayout.JAVA_INT, o, n);
               this.cmdPos += 4 * n;
               at += n;
            }

            return true;
         }
      }
   }

   private void fword(float f) {
      this.word(Float.floatToRawIntBits(f));
   }

   @Override
   public void view(
      float[] projection,
      float[] modelview,
      int blockX,
      int blockY,
      int blockZ,
      float fracX,
      float fracY,
      float fracZ,
      int fogMode,
      float fogStart,
      float fogEnd,
      float fogDensity,
      float fogR,
      float fogG,
      float fogB,
      boolean fogRadial
   ) {
      if (this.inTerrain) {
         this.writeView(projection, modelview, blockX, blockY, blockZ, fracX, fracY, fracZ, fogMode, fogStart, fogEnd, fogDensity, fogR, fogG, fogB, fogRadial);
      }
   }

   @Override
   public void solidHoles(boolean on) {
      this.solidHoles = on;
   }

   private void writeView(
      float[] projection,
      float[] modelview,
      int blockX,
      int blockY,
      int blockZ,
      float fracX,
      float fracY,
      float fracZ,
      int fogMode,
      float fogStart,
      float fogEnd,
      float fogDensity,
      float fogR,
      float fogG,
      float fogB,
      boolean fogRadial
   ) {
      this.word(header(7, 48));

      for (int i = 0; i < 16; i++) {
         this.fword(projection[i]);
      }

      for (int i = 0; i < 16; i++) {
         this.fword(modelview[i]);
      }

      this.word(blockX);
      this.word(blockY);
      this.word(blockZ);
      this.fword(fracX);
      this.fword(fracY);
      this.fword(fracZ);
      this.word(fogMode);
      this.word((fogRadial ? 1 : 0) | (this.solidHoles ? 2 : 0));
      this.fword(fogStart);
      this.fword(fogEnd);
      this.fword(fogDensity);
      this.fword(fogR);
      this.fword(fogG);
      this.fword(fogB);
      this.fword(1.0F);
   }

   @Override
   public void draw(int layer, float alphaRef) {
      if (this.inTerrain) {
         this.word(header(8, 3));
         this.word(layer);
         this.fword(alphaRef);
      }
   }

   @Override
   public boolean passEnd() {
      if (!this.inTerrain) {
         return false;
      } else {
         this.inTerrain = false;
         this.word(header(2, 1));

         int r;
         try {
            ArcNative.workerRoom();
            r = (int)ArcNative.H.SUBMIT.invokeExact((int)this.slot, (int)this.cmdSubmitted, (int)this.cmdPos);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }

         this.cmdSubmitted = this.cmdPos;
         return this.submitted("arc_submit (terrain)", r);
      }
   }

   @Override
   public ArcEntity entity() {
      return this.entity ? this : null;
   }

   @Override
   public int createModel(ByteBuffer vertices, int vertexCount) {
      if (vertexCount <= 0) {
         return 0;
      } else if (vertices.isDirect() && vertexCount * 32L <= vertices.remaining()) {
         long address = MemorySegment.ofBuffer(vertices).address();

         try {
            return (int)ArcNative.H.MODEL_CREATE.invokeExact((long)address, (int)vertexCount);
         } catch (Throwable var6) {
            throw rethrow(var6);
         }
      } else {
         return -2;
      }
   }

   @Override
   public void releaseModel(int handle) {
      if (handle > 0) {
         try {
            ArcNative.workerRoom();
            ArcNative.H.MODEL_RELEASE.invokeExact((int)handle);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }
      }
   }

   @Override
   public boolean entityBegin(int handbackGlName) {
      this.beforePass(3);
      this.closeCompat();
      if (this.slot >= 0 && !this.failed && !this.inUi && !this.inTerrain && !this.inEntity && this.cmdPos + 512 <= this.cmdSlotBytes) {
         this.word(header(1, 3));
         this.word(3);
         this.word(handbackGlName);
         this.inEntity = true;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void entityView(
      float[] projection, float[] modelview, int fogMode, float fogStart, float fogEnd, float fogDensity, float fogR, float fogG, float fogB, boolean fogRadial
   ) {
      if (this.inEntity) {
         this.writeView(projection, modelview, 0, 0, 0, 0.0F, 0.0F, 0.0F, fogMode, fogStart, fogEnd, fogDensity, fogR, fogG, fogB, fogRadial);
      }
   }

   @Override
   public int instanceRoom() {
      if (this.slot < 0) {
         return 0;
      } else {
         int aligned = this.vtxPos + 63 & -64;
         return Math.max(0, (this.vtxSlotBytes - aligned) / 64);
      }
   }

   @Override
   public boolean entityInstances(int[] data, int offset, int count) {
      if (this.inEntity && count > 0 && this.cmdPos + 12 + 512 <= this.cmdSlotBytes) {
         int at = this.vtxPos + 63 & -64;
         long bytes = count * 64L;
         if (at + bytes > this.vtxSlotBytes) {
            return false;
         } else {
            MemorySegment.copy(data, offset, this.vtx, ValueLayout.JAVA_INT, this.vtxSlotOff + at, count * 16);
            this.vtxPos = at + (int)bytes;
            this.word(header(EntityStream.direct() ? 13 : 9, 3));
            this.word(at);
            this.word(count);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public void entityLightmap(int glName) {
      if (this.inEntity && this.cmdPos + 8 + 8 <= this.cmdSlotBytes) {
         this.word(header(11, 2));
         this.word(glName);
      }
   }

   @Override
   public boolean glint() {
      return this.entityGlint;
   }

   @Override
   public boolean paired() {
      return this.entityPaired;
   }

   @Override
   public void entityTexmat(int kind, float a00, float a01, float a10, float a11, float w0, float w1) {
      if (this.inEntity && this.entityGlint && kind >= 0 && kind <= (this.entityScene ? 7 : 3) && this.cmdPos + 32 + 512 <= this.cmdSlotBytes) {
         this.word(header(14, 8));
         this.word(kind);
         this.fword(a00);
         this.fword(a01);
         this.fword(a10);
         this.fword(a11);
         this.fword(w0);
         this.fword(w1);
      }
   }

   @Override
   public boolean scene() {
      return this.entityScene;
   }

   private int sceneBytes(int[] data, int offset, int ints, int cmdBytes) {
      if (this.entityScene && this.slot >= 0 && !this.failed && !this.inUi && !this.inTerrain && ints > 0 && this.cmdPos + cmdBytes + 512 <= this.cmdSlotBytes) {
         int at = this.vtxPos + 63 & -64;
         long bytes = ints * 4L;
         if (at + bytes > this.vtxSlotBytes) {
            return -1;
         } else {
            MemorySegment.copy(data, offset, this.vtx, ValueLayout.JAVA_INT, this.vtxSlotOff + at, ints);
            this.vtxPos = at + (int)bytes;
            return at;
         }
      } else {
         return -1;
      }
   }

   @Override
   public boolean sceneWrite(int buffer, int dst, int[] data, int offset, int ints) {
      int at = this.sceneBytes(data, offset, ints, 20);
      if (at < 0) {
         return false;
      } else {
         this.word(header(19, 5));
         this.word(buffer);
         this.word(dst * 4);
         this.word(at);
         this.word(ints * 4);
         return true;
      }
   }

   @Override
   public boolean sceneRows(int[] rows, int count) {
      int at = 0;
      if (count > 0 && (at = this.sceneBytes(rows, 0, count * 8, 12)) < 0) {
         return false;
      } else {
         this.word(header(20, 3));
         this.word(at);
         this.word(count);
         return true;
      }
   }

   @Override
   public boolean sceneView(int[] view, int[] order, int sections) {
      if (this.inEntity && this.entityScene && this.cmdPos + 4 + (60 + sections) * 4 + 512 <= this.cmdSlotBytes) {
         this.word(header(21, 61 + sections));
         MemorySegment.copy(view, 0, this.cmd, ValueLayout.JAVA_INT, this.cmdSlotOff + this.cmdPos, 60);
         this.cmdPos += 240;
         MemorySegment.copy(order, 0, this.cmd, ValueLayout.JAVA_INT, this.cmdSlotOff + this.cmdPos, sections);
         this.cmdPos += sections * 4;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean sceneDraw(int first, int count) {
      if (this.inEntity && this.entityScene && this.cmdPos + 12 + 512 <= this.cmdSlotBytes) {
         this.word(header(22, 3));
         this.word(first);
         this.word(count);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean sceneDrawWith(int rows, ArcEntity.DrawGroup[] groups, int size) {
      if (this.inEntity && this.entityScene && this.blockAt < 0) {
         if (this.packet == null) {
            this.packet = new EntityPacket();
         }

         if (this.sceneWords == null) {
            this.sceneWords = new SceneWords();
         }

         EntityPacket batch = this.packet;
         batch.pack(groups, size, true);
         boolean ok = this.withWords(rows, batch);
         batch.clearOrder();
         return ok;
      } else {
         return false;
      }
   }

   private boolean withWords(int rows, EntityPacket batch) {
      int count = batch.count;
      int at = this.vtxPos + 3 & -4;
      if (this.cmdPos + 20 + 12 + batch.words * 4 + 512 <= this.cmdSlotBytes
         && at + count * 4L + 64L + count * 64L <= this.vtxSlotBytes
         && batch.words == batch.orderCount * 7
         && this.sceneWords.write(batch.order, batch.orderCount) == count) {
         MemorySegment.copy(this.sceneWords.data, 0, this.vtx, ValueLayout.JAVA_INT, this.vtxSlotOff + at, count);
         this.vtxPos = at + count * 4;
         this.word(header(22, 5));
         this.word(0);
         this.word(rows);
         this.word(at);
         this.word(count);
         if (count > 0) {
            this.entityInstancesDirect(batch);
            MemorySegment.copy(batch.commands, 0, this.cmd, ValueLayout.JAVA_INT, this.cmdSlotOff + this.cmdPos, batch.words);
            this.cmdPos = this.cmdPos + batch.words * 4;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean entityGroups(ArcEntity.DrawGroup[] groups, int size) {
      if (!this.inEntity) {
         return false;
      } else {
         if (this.packet == null) {
            this.packet = new EntityPacket();
         }

         EntityPacket batch = this.packet;
         batch.pack(groups, size);
         if (batch.count == 0) {
            batch.clearOrder();
            return true;
         } else {
            boolean ok = this.cmdSlotBytes - this.cmdPos >= 12 + batch.words * 4 + 8
               && (batch.packedDirect ? this.entityInstancesDirect(batch) : this.entityInstances(batch.instances, 0, batch.count));
            batch.clearOrder();
            if (!ok) {
               return false;
            } else {
               MemorySegment.copy(batch.commands, 0, this.cmd, ValueLayout.JAVA_INT, this.cmdSlotOff + this.cmdPos, batch.words);
               this.cmdPos = this.cmdPos + batch.words * 4;
               return true;
            }
         }
      }
   }

   private void checkPacked(EntityPacket batch, long offset, long bytes) {
      int[] gathered = batch.gather();
      long m = MemorySegment.ofArray(gathered).asSlice(0L, bytes).mismatch(this.vtx.asSlice(offset, bytes));
      this.packChecks++;
      if (m >= 0L && this.packMismatches++ == 0L) {
         this.warn.accept("[arc] pack check: first mismatch at byte " + m + " of " + bytes);
      }

      if (this.packChecks % 2000L == 0L) {
         this.warn.accept("[arc] pack check: " + this.packChecks + " packets, " + this.packMismatches + " mismatches");
      }
   }

   @Override
   public int reserveInstances(int ranged, int tail) {
      if (this.d3d11 && this.slot >= 0 && !this.failed && this.blockAt < 0 && !this.blockUsed && ranged >= 0 && tail >= 0 && ranged + tail > 0) {
         int at = this.vtxPos + 63 & -64;
         long bytes = (ranged + tail) * 64L;
         if (at + bytes > this.vtxSlotBytes) {
            return -1;
         } else {
            this.vtxPos = at + (int)bytes;
            this.blockAt = at;
            this.blockRanged = ranged;
            this.blockTail = tail;
            return at;
         }
      } else {
         return -1;
      }
   }

   @Override
   public ByteBuffer instanceSlot() {
      if (this.slot < 0) {
         return null;
      } else {
         if (this.slotBuffers == null) {
            this.slotBuffers = new ByteBuffer[this.slots];
         }

         ByteBuffer b = this.slotBuffers[this.slot];
         if (b == null) {
            b = this.vtx.asSlice(this.vtxSlotOff, this.vtxSlotBytes).asByteBuffer().order(ByteOrder.LITTLE_ENDIAN);
            this.slotBuffers[this.slot] = b;
         }

         return b;
      }
   }

   @Override
   public long blockFallbacks() {
      return this.blockFallbacks;
   }

   @Override
   public boolean entityGroupsInBlock(ArcEntity.DrawGroup[] groups, int size) {
      if (this.blockAt < 0) {
         return this.entityGroups(groups, size);
      } else if (!this.inEntity) {
         return false;
      } else {
         int at = this.blockAt;
         this.blockAt = -1;
         this.blockUsed = true;
         if (this.packet == null) {
            this.packet = new EntityPacket();
         }

         EntityPacket batch = this.packet;
         if (!batch.packInBlock(groups, size, at, this.blockRanged, this.blockTail)) {
            this.blockFallbacks++;
            batch.clearOrder();
            batch.pack(groups, size, true);
            if (batch.count == 0) {
               batch.clearOrder();
               return true;
            } else {
               boolean ok = this.cmdSlotBytes - this.cmdPos >= 12 + batch.words * 4 + 8 && this.entityInstancesGathered(batch);
               batch.clearOrder();
               if (!ok) {
                  return false;
               } else {
                  MemorySegment.copy(batch.commands, 0, this.cmd, ValueLayout.JAVA_INT, this.cmdSlotOff + this.cmdPos, batch.words);
                  this.cmdPos = this.cmdPos + batch.words * 4;
                  return true;
               }
            }
         } else if (batch.count == 0) {
            batch.clearOrder();
            return true;
         } else if (this.cmdPos + 12 + 512 <= this.cmdSlotBytes && this.cmdSlotBytes - this.cmdPos >= 12 + batch.words * 4 + 8) {
            ArcEntity.DrawGroup[] order = batch.order;
            int[] tailFirst = batch.tailFirst;
            long base = this.vtxSlotOff + at;
            int i = 0;

            for (int n = batch.orderCount; i < n; i++) {
               int t = tailFirst[i];
               if (t >= 0) {
                  ArcEntity.DrawGroup g = order[i];
                  int ring = Math.min(g.count, g.ringCap);
                  MemorySegment.copy(g.data, (ring - g.arrayBase) * 16, this.vtx, ValueLayout.JAVA_INT, base + t * 64L, (g.count - ring) * 16);
               }
            }

            batch.clearOrder();
            this.word(header(EntityStream.direct() ? 13 : 9, 3));
            this.word(at);
            this.word(batch.tailStart + batch.tailUsed);
            MemorySegment.copy(batch.commands, 0, this.cmd, ValueLayout.JAVA_INT, this.cmdSlotOff + this.cmdPos, batch.words);
            this.cmdPos = this.cmdPos + batch.words * 4;
            return true;
         } else {
            batch.clearOrder();
            return false;
         }
      }
   }

   private boolean entityInstancesGathered(EntityPacket batch) {
      int count = batch.count;
      if (this.inEntity && count > 0 && this.cmdPos + 12 + 512 <= this.cmdSlotBytes) {
         int at = this.vtxPos + 63 & -64;
         long bytes = count * 64L;
         if (at + bytes > this.vtxSlotBytes) {
            return false;
         } else {
            long to = this.vtxSlotOff + at;
            ArcEntity.DrawGroup[] order = batch.order;
            int i = 0;

            for (int n = batch.orderCount; i < n; i++) {
               ArcEntity.DrawGroup g = order[i];
               int ring = Math.min(g.count, g.ringCap);
               if (ring > 0) {
                  MemorySegment.copy(this.vtx, this.vtxSlotOff + g.ringAt, this.vtx, to, ring * 64L);
                  to += ring * 64L;
               }

               int rest = g.count - ring;
               if (rest > 0) {
                  MemorySegment.copy(g.data, (ring - g.arrayBase) * 16, this.vtx, ValueLayout.JAVA_INT, to, rest * 16);
                  to += rest * 64L;
               }
            }

            this.vtxPos = at + (int)bytes;
            this.word(header(EntityStream.direct() ? 13 : 9, 3));
            this.word(at);
            this.word(count);
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean entityInstancesDirect(EntityPacket batch) {
      int count = batch.count;
      if (this.inEntity && count > 0 && this.cmdPos + 12 + 512 <= this.cmdSlotBytes) {
         int at = this.vtxPos + 63 & -64;
         long bytes = count * 64L;
         if (at + bytes > this.vtxSlotBytes) {
            return false;
         } else {
            long to = this.vtxSlotOff + at;
            ArcEntity.DrawGroup[] order = batch.order;
            int i = 0;

            for (int n = batch.orderCount; i < n; i++) {
               ArcEntity.DrawGroup g = order[i];
               int ints = g.count * 16;
               MemorySegment.copy(g.data, 0, this.vtx, ValueLayout.JAVA_INT, to, ints);
               to += ints * 4L;
            }

            if (PACK_CHECK) {
               this.checkPacked(batch, this.vtxSlotOff + at, bytes);
            }

            this.vtxPos = at + (int)bytes;
            this.word(header(EntityStream.direct() ? 13 : 9, 3));
            this.word(at);
            this.word(count);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public void entityDraw(int model, int glTexture, int first, int count, int flags, float alphaRef) {
      if (this.inEntity && this.cmdPos + 28 + 8 <= this.cmdSlotBytes) {
         this.word(header(10, 7));
         this.word(model);
         this.word(glTexture);
         this.word(first);
         this.word(count);
         this.word(flags);
         this.fword(alphaRef);
      }
   }

   @Override
   public boolean entityEnd() {
      if (!this.inEntity) {
         return false;
      } else {
         this.inEntity = false;
         this.word(header(2, 1));

         int r;
         try {
            ArcNative.workerRoom();
            r = (int)ArcNative.H.SUBMIT.invokeExact((int)this.slot, (int)this.cmdSubmitted, (int)this.cmdPos);
         } catch (Throwable var3) {
            throw rethrow(var3);
         }

         this.cmdSubmitted = this.cmdPos;
         return this.submitted("arc_submit (entity)", r);
      }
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

   @Override
   public int createTexture(int width, int height, int[] argb, boolean linear, boolean clamp) {
      byte[] px = toRgba(argb, width * height);
      int flags = (linear ? 1 : 0) | (clamp ? 2 : 0);

      try {
         ArcNative.workerIdle();
         return (int)ArcNative.H.TEXTURE_CREATE.invokeExact((int)width, (int)height, (int)1, (int)flags, (MemorySegment)MemorySegment.ofArray(px));
      } catch (Throwable var9) {
         throw rethrow(var9);
      }
   }

   @Override
   public boolean updateTexture(int handle, int width, int height, int[] argb) {
      byte[] px = toRgba(argb, width * height);

      try {
         ArcNative.workerIdle();
         return (int)ArcNative.H.TEXTURE_UPDATE.invokeExact((int)handle, (int)width, (int)height, (MemorySegment)MemorySegment.ofArray(px)) == 0;
      } catch (Throwable var7) {
         throw rethrow(var7);
      }
   }

   @Override
   public int textureGlName(int handle) {
      try {
         return (int)ArcNative.H.TEXTURE_GL_NAME.invokeExact((int)handle);
      } catch (Throwable var3) {
         throw rethrow(var3);
      }
   }

   @Override
   public void destroyTexture(int handle) {
      try {
         ArcNative.H.TEXTURE_DESTROY.invokeExact((int)handle);
      } catch (Throwable var3) {
         throw rethrow(var3);
      }
   }

   @Override
   public int textureAlloc(int width, int height, int levels) {
      try {
         return (int)ArcNative.H.TEXTURE_ALLOC.invokeExact((int)width, (int)height, (int)levels, (int)2, (int)0);
      } catch (Throwable var5) {
         throw rethrow(var5);
      }
   }

   @Override
   public boolean textureUpload(int handle, int level, int x, int y, int width, int height, IntBuffer pixels) {
      if (pixels.remaining() < width * height) {
         throw new IllegalArgumentException("texture upload: " + pixels.remaining() + " ints for " + width + "x" + height);
      } else {
         try {
            ArcNative.workerRoom();
            return (int)ArcNative.H.TEXTURE_UPLOAD
                  .invokeExact((int)handle, (int)level, (int)x, (int)y, (int)width, (int)height, (MemorySegment)MemorySegment.ofBuffer(pixels))
               == 0;
         } catch (Throwable var9) {
            throw rethrow(var9);
         }
      }
   }

   @Override
   public boolean textureUpload(int handle, int level, int x, int y, int width, int height, int[] pixels, int offset) {
      if (offset >= 0 && pixels.length - offset >= width * height) {
         try {
            ArcNative.workerRoom();
            return (int)ArcNative.H.TEXTURE_UPLOAD
                  .invokeExact(
                     (int)handle, (int)level, (int)x, (int)y, (int)width, (int)height, (MemorySegment)MemorySegment.ofArray(pixels).asSlice(offset * 4L)
                  )
               == 0;
         } catch (Throwable var10) {
            throw rethrow(var10);
         }
      } else {
         throw new IllegalArgumentException("texture upload: array too small for " + width + "x" + height);
      }
   }

   @Override
   public boolean textureSampler(int handle, int state, float minLod, float maxLod, float lodBias) {
      try {
         ArcNative.workerRoom();
         return (int)ArcNative.H.TEXTURE_SAMPLER.invokeExact((int)handle, (int)state, (float)minLod, (float)maxLod, (float)lodBias) == 0;
      } catch (Throwable var7) {
         throw rethrow(var7);
      }
   }

   @Override
   public boolean textureRead(int handle, int level, int x, int y, int width, int height, int[] out, boolean gpu) {
      try {
         ArcNative.workerIdle();
         return (int)ArcNative.H.TEXTURE_READ
               .invokeExact(
                  (int)handle,
                  (int)level,
                  (int)x,
                  (int)y,
                  (int)width,
                  (int)height,
                  (MemorySegment)MemorySegment.ofArray(out),
                  (long)(out.length * 4L),
                  (int)(gpu ? 1 : 0)
               )
            == 0;
      } catch (Throwable var10) {
         throw rethrow(var10);
      }
   }

   @Override
   public boolean textureSetName(int handle, int glName) {
      try {
         ArcNative.workerIdle();
         return (int)ArcNative.H.TEXTURE_SET_NAME.invokeExact((int)handle, (int)glName) == 0;
      } catch (Throwable var4) {
         throw rethrow(var4);
      }
   }

   @Override
   public int textureByName(int glName) {
      try {
         return (int)ArcNative.H.TEXTURE_BY_NAME.invokeExact((int)glName);
      } catch (Throwable var3) {
         throw rethrow(var3);
      }
   }

   @Override
   public ArcCompat compat() {
      return this.compat;
   }

   @Override
   public ArcShaders shaders() {
      return this.shaders;
   }

   private void beforePass(int what) {
      if (this.compat != null && this.compat.beforePass != null && !this.inBeforePass && this.slot >= 0 && !this.failed) {
         this.inBeforePass = true;

         try {
            this.compat.beforePass.accept(what);
         } finally {
            this.inBeforePass = false;
         }
      }
   }

   private void closeCompat() {
      if (this.inCompat) {
         Runnable closer = this.compat.closer;
         if (closer != null) {
            closer.run();
         }

         if (this.inCompat) {
            this.inCompat = false;
            this.cmdPos = this.cmdSubmitted;
         }
      }
   }

   @Override
   public void resetStats() {
      this.droppedQuads = 0L;

      try {
         ArcNative.workerIdle();
         ArcNative.H.RESET_STATS.invokeExact();
      } catch (Throwable var2) {
         throw rethrow(var2);
      }
   }

   @Override
   public ArcStats stats() {
      long[] s = new long[57];

      try {
         ArcNative.workerIdle();
         int n = (int)ArcNative.H.STATS.invokeExact((MemorySegment)MemorySegment.ofArray(s), (int)s.length);
         if (n < 57) {
            this.warn.accept("[arc] arc_stats returned " + n + " counters");
         }
      } catch (Throwable var3) {
         throw rethrow(var3);
      }

      return this.toStats(s);
   }

   @Override
   public ArcStats statsSnapshot() {
      MethodHandle h = ArcNative.D.STATS_SNAPSHOT;
      if (h == null) {
         return ArcRenderer.super.statsSnapshot();
      } else {
         long[] s = new long[57];
         long[] cs = this.compat != null ? new long[15] : null;
         MemorySegment compatOut = cs != null ? MemorySegment.ofArray(cs) : MemorySegment.NULL;

         long seq;
         try {
            ArcNative.workerRoom();
            seq = (long)h.invokeExact((MemorySegment)MemorySegment.ofArray(s), (int)s.length, (MemorySegment)compatOut, (int)(cs != null ? cs.length : 0));
         } catch (Throwable var8) {
            throw rethrow(var8);
         }

         if (seq <= 0L) {
            return null;
         } else {
            ArcStats out = this.toStats(s);
            out.snapshot = seq;
            out.compat = cs;
            return out;
         }
      }
   }

   private ArcStats toStats(long[] s) {
      ArcStats out = new ArcStats();
      out.frames = s[0];
      out.nativeCpuNs = s[1];
      out.gpuFrames = s[2];
      out.gpuPassNs = s[3];
      out.gpuFrameNs = s[4];
      out.gpuMissed = s[5];
      out.ringWaits = s[6];
      out.ringWaitNs = s[7];
      out.draws = s[8];
      out.quads = s[9];
      out.cpuAcquireNs = s[12];
      out.cpuCollectNs = s[13];
      out.cpuBeginNs = s[14];
      out.cpuSubmitNs = s[15];
      out.cpuEndNs = s[16];
      out.droppedQuads = this.droppedQuads;
      out.terrainPasses = s[17];
      out.terrainCpuNs = s[18];
      out.terrainGpuNs = s[19];
      out.terrainCmds = s[20];
      out.terrainCalls = s[21];
      out.terrainQuads = s[22];
      out.terrainRebuilds = s[23];
      out.meshBuilds = s[24];
      out.meshBuildNs = s[25];
      out.meshCommits = s[26];
      out.meshCommitNs = s[27];
      out.arenaUsedBytes = s[28];
      out.arenaCapacityBytes = s[29];
      out.meshesLive = s[30];
      out.meshUploadBytes = s[31];
      out.entityPasses = s[32];
      out.entityCpuNs = s[33];
      out.entityGpuNs = s[34];
      out.entityDraws = s[35];
      out.entityInstances = s[36];
      out.modelCreates = s[37];
      out.modelsLive = s[38];
      out.modelBytes = s[39];
      out.presents = s[40];
      out.presentNs = s[41];
      out.presentMaxNs = s[42];
      out.presentWaitNs = s[43];
      out.skippedFrames = s[44];
      out.readbacks = s[45];
      out.texUploads = s[46];
      out.texUploadBytes = s[47];
      out.texCpuNs = s[48];
      out.texturesLive = s[49];
      out.textureBytes = s[50];
      out.workerWakes = s[51];
      out.workerWakeNs = s[52];
      out.sceneViewsRead = s[53] & 4294967295L;
      out.sceneSorted = s[53] >>> 32;
      out.sceneViewsWrong = s[54] & 4294967295L;
      out.sceneListsWrong = s[54] >>> 32;
      out.sceneViewOffUm = s[55] & 4294967295L;
      out.sceneApart = s[55] >>> 32;
      out.sceneViewSaw = s[56];
      return out;
   }

   @Override
   public String probeVulkanOnGameWindow() {
      try {
         String var6;
         try (Arena arena = Arena.ofConfined()) {
            long hwnd = (long)ArcNative.H.GL_CURRENT_WINDOW.invokeExact();
            if (hwnd == 0L) {
               return "no window behind the current GL context";
            }

            MemorySegment buf = arena.allocate(2048L);
            int r = (int)ArcNative.H.VK_PROBE.invokeExact((long)hwnd, (int)0, (MemorySegment)buf, (int)2048);
            var6 = "result " + r + ": " + buf.getString(0L);
         }

         return var6;
      } catch (Throwable var9) {
         return "probe failed: " + var9;
      }
   }

   @Override
   public boolean gpuMarksEnable(int maxPerFrame) {
      if (!this.failed && ArcNative.D.MARKS_ENABLE != null && ArcNative.D.MARK != null && ArcNative.D.MARKS_READ != null) {
         try {
            int r = (int)ArcNative.D.MARKS_ENABLE.invokeExact((int)maxPerFrame);
            if (r != 0) {
               this.warn.accept("[arc] arc_gpu_marks_enable failed (" + r + "): " + ArcNative.string(ArcNative.H.LAST_ERROR));
               return false;
            }
         } catch (Throwable var3) {
            throw rethrow(var3);
         }

         this.marks = true;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void gpuMark(int id) {
      if (this.marks && this.slot >= 0) {
         if (!this.inCompat && !this.inUi && !this.inTerrain && !this.inEntity) {
            try {
               ArcNative.workerRoom();
               ArcNative.D.MARK.invokeExact((int)id);
            } catch (Throwable var3) {
               throw rethrow(var3);
            }
         } else {
            if (this.cmdPos + 8 + (this.inCompat ? 65536 : 4096) <= this.cmdSlotBytes) {
               this.word(header(12, 2));
               this.word(id);
            }
         }
      }
   }

   @Override
   public int gpuMarksRead(int[] out, long[] counters) {
      if (!this.marks) {
         return 0;
      } else {
         try {
            ArcNative.workerIdle();
            return (int)ArcNative.D.MARKS_READ
               .invokeExact((MemorySegment)MemorySegment.ofArray(out), (int)out.length, (MemorySegment)MemorySegment.ofArray(counters), (int)counters.length);
         } catch (Throwable var4) {
            throw rethrow(var4);
         }
      }
   }

   @Override
   public void shutdown() {
      this.slot = -1;

      try {
         ArcNative.H.SHUTDOWN.invokeExact();
      } catch (Throwable var2) {
         throw rethrow(var2);
      }
   }

   private static RuntimeException rethrow(Throwable t) {
      if (t instanceof RuntimeException re) {
         return re;
      } else if (t instanceof Error e) {
         throw e;
      } else {
         return new IllegalStateException(t);
      }
   }

   private final class CompatPass implements ArcCompat {
      private int endHintPos;
      private int arrayDraws;
      private Runnable closer;
      private IntConsumer beforePass;
      private int handbackPos;
      private final ByteBuffer[] segBuffers = new ByteBuffer[4];
      private final MemorySegment[] segViews = new MemorySegment[4];
      private int segNext;
      private final ArrayList<KeptPasses> keptCopies = new ArrayList<>();
      private int keepCmd = -1;
      private int keepVtx;
      private long keepFrame;
      private int[] keepReleased = new int[32];
      private int keepReleases;
      private final KeptPasses.Sink keptSink = (words, from, count) -> {
         MemorySegment.copy(words, from, ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, count);
         ArcRuntime.this.cmdPos += count * 4;
      };

      @Override
      public boolean begin() {
         if (ArcRuntime.this.slot >= 0
            && !ArcRuntime.this.failed
            && !ArcRuntime.this.inUi
            && !ArcRuntime.this.inTerrain
            && !ArcRuntime.this.inEntity
            && !ArcRuntime.this.inCompat
            && ArcRuntime.this.cmdPos + 172 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(1, 3));
            ArcRuntime.this.word(16);
            this.endHintPos = ArcRuntime.this.cmdPos;
            this.arrayDraws = 0;
            ArcRuntime.this.word(0);
            ArcRuntime.this.word(ArcRuntime.header(64, 39));
            this.handbackPos = ArcRuntime.this.cmdPos;
            ArcRuntime.this.cmdPos += 152;
            ArcRuntime.this.inCompat = true;
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean isOpen() {
         return ArcRuntime.this.inCompat;
      }

      @Override
      public boolean room(int words, int vertexBytes) {
         return ArcRuntime.this.inCompat
            && ArcRuntime.this.cmdPos + (words + 1) * 4 + 65536 <= ArcRuntime.this.cmdSlotBytes
            && ArcRuntime.this.vtxPos + vertexBytes + 32 + 1048576 <= ArcRuntime.this.vtxSlotBytes;
      }

      @Override
      public void group(int op, int[] words, int count) {
         if (ArcRuntime.this.inCompat) {
            ArcRuntime.this.word(ArcRuntime.header(op, count + 1));
            MemorySegment.copy(words, 0, ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, count);
            ArcRuntime.this.cmdPos += count * 4;
         }
      }

      @Override
      public void matrix(int slot, float[] m, int offset) {
         if (ArcRuntime.this.inCompat) {
            ArcRuntime.this.word(ArcRuntime.header(71, 18));
            ArcRuntime.this.word(slot);
            MemorySegment.copy(m, offset, ArcRuntime.this.cmd, ValueLayout.JAVA_FLOAT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, 16);
            ArcRuntime.this.cmdPos += 64;
         }
      }

      private MemorySegment segment(ByteBuffer b) {
         for (int i = 0; i < this.segBuffers.length; i++) {
            if (this.segBuffers[i] == b) {
               return this.segViews[i];
            }
         }

         ByteBuffer whole = b.duplicate();
         ((Buffer)whole).clear();
         int ix = this.segNext;
         this.segNext = ix + 1 & this.segBuffers.length - 1;
         this.segBuffers[ix] = b;
         this.segViews[ix] = MemorySegment.ofBuffer(whole);
         return this.segViews[ix];
      }

      @Override
      public boolean draw(int format, int primitive, ByteBuffer src, int srcOffset, int vertexCount, int stride) {
         int bytes = vertexCount * stride;
         int pad = (stride - ArcRuntime.this.vtxPos % stride) % stride;
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.cmdPos + 24 + 65536 <= ArcRuntime.this.cmdSlotBytes
            && ArcRuntime.this.vtxPos + pad + bytes + 1048576 <= ArcRuntime.this.vtxSlotBytes) {
            ArcRuntime.this.vtxPos += pad;
            MemorySegment.copy(this.segment(src), srcOffset, ArcRuntime.this.vtx, ArcRuntime.this.vtxSlotOff + ArcRuntime.this.vtxPos, bytes);
            ArcRuntime.this.word(ArcRuntime.header(72, 5));
            this.arrayDraws++;
            ArcRuntime.this.word(format);
            ArcRuntime.this.word(primitive);
            ArcRuntime.this.word(ArcRuntime.this.vtxPos);
            ArcRuntime.this.word(vertexCount);
            ArcRuntime.this.vtxPos += bytes;
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void drawMesh(int mesh, int first, int count) {
         if (ArcRuntime.this.inCompat) {
            ArcRuntime.this.word(ArcRuntime.header(73, 4));
            ArcRuntime.this.word(mesh);
            ArcRuntime.this.word(first);
            ArcRuntime.this.word(count);
         }
      }

      @Override
      public boolean clear(int mask, float r, float g, float b, float a, float depth) {
         if (ArcRuntime.this.inCompat && ArcRuntime.this.d3d11 && ArcRuntime.this.cmdPos + 28 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(74, 7));
            ArcRuntime.this.word(mask);
            ArcRuntime.this.word(Float.floatToRawIntBits(r));
            ArcRuntime.this.word(Float.floatToRawIntBits(g));
            ArcRuntime.this.word(Float.floatToRawIntBits(b));
            ArcRuntime.this.word(Float.floatToRawIntBits(a));
            ArcRuntime.this.word(Float.floatToRawIntBits(depth));
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean canLabel() {
         return ArcRuntime.this.compatLabel;
      }

      @Override
      public void label(float[] m, int offset, float lightU, float lightV, int[] parts, int faintParts, int opaqueParts) {
         if (ArcRuntime.this.inCompat) {
            int partWords = 4 * (faintParts + opaqueParts);
            ArcRuntime.this.word(ArcRuntime.header(79, 21 + partWords));
            MemorySegment.copy(m, offset, ArcRuntime.this.cmd, ValueLayout.JAVA_FLOAT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, 16);
            ArcRuntime.this.cmdPos += 64;
            ArcRuntime.this.word(Float.floatToRawIntBits(lightU));
            ArcRuntime.this.word(Float.floatToRawIntBits(lightV));
            ArcRuntime.this.word(faintParts);
            ArcRuntime.this.word(opaqueParts);
            MemorySegment.copy(parts, 0, ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, partWords);
            ArcRuntime.this.cmdPos += partWords * 4;
         }
      }

      @Override
      public boolean sceneLabels(int kind, int first, int count, int[] words, int n) {
         if (first >= 0 && count >= 0 && this.sceneRoom(3 + n)) {
            ArcRuntime.this.word(ArcRuntime.header(24, 4 + n));
            ArcRuntime.this.word(kind);
            ArcRuntime.this.word(first);
            ArcRuntime.this.word(count);
            this.sceneWords(words, n);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean sceneShadows(int[] words, int n) {
         if (!this.sceneRoom(n)) {
            return false;
         } else {
            ArcRuntime.this.word(ArcRuntime.header(25, 1 + n));
            this.sceneWords(words, n);
            return true;
         }
      }

      @Override
      public boolean canParticles() {
         return ArcRuntime.this.compatParticles;
      }

      @Override
      public boolean particles(int[] words, int[] records, int at, int ints) {
         int pad = -ArcRuntime.this.vtxPos & 3;
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.compatParticles
            && ArcRuntime.this.cmdPos + 68 + 65536 <= ArcRuntime.this.cmdSlotBytes
            && ArcRuntime.this.vtxPos + pad + ints * 4 + 1048576 <= ArcRuntime.this.vtxSlotBytes) {
            words[3] = -1;
            if (ints > 0) {
               ArcRuntime.this.vtxPos += pad;
               MemorySegment.copy(records, at, ArcRuntime.this.vtx, ValueLayout.JAVA_INT, ArcRuntime.this.vtxSlotOff + ArcRuntime.this.vtxPos, ints);
               words[3] = ArcRuntime.this.vtxPos;
               ArcRuntime.this.vtxPos += ints * 4;
            }

            ArcRuntime.this.word(ArcRuntime.header(86, 17));
            this.sceneWords(words, 16);
            return true;
         } else {
            return false;
         }
      }

      private boolean sceneRoom(int payload) {
         return ArcRuntime.this.inCompat && ArcRuntime.this.entityScene && ArcRuntime.this.cmdPos + (payload + 1) * 4 + 65536 <= ArcRuntime.this.cmdSlotBytes;
      }

      private void sceneWords(int[] words, int n) {
         MemorySegment.copy(words, 0, ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, n);
         ArcRuntime.this.cmdPos += n * 4;
      }

      @Override
      public boolean canPost() {
         return ArcRuntime.this.d3d11 && ArcRuntime.this.compatPost;
      }

      @Override
      public boolean post(float saturation, float contrast, float history, float blur, boolean keep, int sourceWidth, int sourceHeight) {
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.d3d11
            && ArcRuntime.this.compatPost
            && ArcRuntime.this.cmdPos + 32 + 65536 <= ArcRuntime.this.cmdSlotBytes
            && sourceWidth >= 0
            && sourceHeight >= 0
            && sourceWidth == 0 == (sourceHeight == 0)
            && (sourceWidth <= 0 || !(blur > 0.0F))) {
            ArcRuntime.this.word(ArcRuntime.header(77, 8));
            ArcRuntime.this.word(Float.floatToRawIntBits(saturation));
            ArcRuntime.this.word(Float.floatToRawIntBits(contrast));
            ArcRuntime.this.word(Float.floatToRawIntBits(history));
            ArcRuntime.this.word(Float.floatToRawIntBits(blur));
            ArcRuntime.this.word(keep ? 1 : 0);
            ArcRuntime.this.word(sourceWidth);
            ArcRuntime.this.word(sourceHeight);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean canMotion() {
         return ArcRuntime.this.d3d11 && ArcRuntime.this.compatMotion;
      }

      @Override
      public boolean motion(
         float[] before,
         float[] still,
         float begin,
         float end,
         float longest,
         float amount,
         float centre,
         float centreEdge,
         int samples,
         int sourceWidth,
         int sourceHeight
      ) {
         if (ArcRuntime.this.inCompat
            && this.canMotion()
            && ArcRuntime.this.cmdPos + 168 + 65536 <= ArcRuntime.this.cmdSlotBytes
            && ArcCompat.motionFits(before, still, begin, end, longest, amount, centre, centreEdge, samples, sourceWidth, sourceHeight)) {
            ArcRuntime.this.word(ArcRuntime.header(84, 42));

            for (int i = 0; i < 16; i++) {
               ArcRuntime.this.word(Float.floatToRawIntBits(before[i]));
            }

            for (int i = 0; i < 16; i++) {
               ArcRuntime.this.word(Float.floatToRawIntBits(still[i]));
            }

            ArcRuntime.this.word(Float.floatToRawIntBits(begin));
            ArcRuntime.this.word(Float.floatToRawIntBits(end));
            ArcRuntime.this.word(Float.floatToRawIntBits(longest));
            ArcRuntime.this.word(Float.floatToRawIntBits(amount));
            ArcRuntime.this.word(Float.floatToRawIntBits(centre));
            ArcRuntime.this.word(Float.floatToRawIntBits(centreEdge));
            ArcRuntime.this.word(samples);
            ArcRuntime.this.word(sourceWidth);
            ArcRuntime.this.word(sourceHeight);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean frames(
         boolean fresh,
         boolean add,
         boolean keep,
         int slot,
         float open,
         float[] kept,
         float amount,
         float centre,
         float centreEdge,
         int sourceWidth,
         int sourceHeight
      ) {
         if (ArcRuntime.this.inCompat
            && this.canMotion()
            && ArcRuntime.this.cmdPos + 60 + 65536 <= ArcRuntime.this.cmdSlotBytes
            && (add || !fresh && !keep)
            && ArcCompat.framesFit(slot, open, kept, amount, centre, centreEdge, sourceWidth, sourceHeight)) {
            ArcRuntime.this.word(ArcRuntime.header(85, 15));
            ArcRuntime.this.word((fresh ? 1 : 0) | (keep ? 2 : 0) | (add ? 0 : 4));
            ArcRuntime.this.word(slot);
            ArcRuntime.this.word(Float.floatToRawIntBits(open));

            for (int i = 0; i < 6; i++) {
               ArcRuntime.this.word(Float.floatToRawIntBits(kept[i]));
            }

            ArcRuntime.this.word(Float.floatToRawIntBits(amount));
            ArcRuntime.this.word(Float.floatToRawIntBits(centre));
            ArcRuntime.this.word(Float.floatToRawIntBits(centreEdge));
            ArcRuntime.this.word(sourceWidth);
            ArcRuntime.this.word(sourceHeight);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean canDefer() {
         return ArcRuntime.this.d3d11 && ArcRuntime.this.compatDefer;
      }

      @Override
      public boolean canKeep() {
         return ArcRuntime.this.d3d11 && ArcRuntime.this.compatKeep;
      }

      @Override
      public boolean defer(int mode) {
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.d3d11
            && ArcRuntime.this.compatKeep
            && mode >= 0
            && mode <= 5
            && ArcRuntime.this.cmdPos + 8 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(80, 2));
            ArcRuntime.this.word(mode);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean defer(int mode, float bottom) {
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.d3d11
            && ArcRuntime.this.compatKeep
            && mode >= 4
            && mode <= 5
            && ArcRuntime.this.cmdPos + 12 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(80, 3));
            ArcRuntime.this.word(mode);
            ArcRuntime.this.word(Float.floatToRawIntBits(bottom));
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean replay() {
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.d3d11
            && ArcRuntime.this.compatKeep
            && ArcRuntime.this.cmdPos + 4 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(81, 1));
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean replayDepth() {
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.d3d11
            && ArcRuntime.this.compatKeep
            && ArcRuntime.this.cmdPos + 4 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(82, 1));
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void setBeforePass(IntConsumer hook) {
         this.beforePass = hook;
      }

      @Override
      public boolean multisample(boolean on) {
         if (ArcRuntime.this.inCompat && ArcRuntime.this.d3d11 && ArcRuntime.this.cmdPos + 8 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(78, 2));
            ArcRuntime.this.word(on ? 1 : 0);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean copy(int glName, int level, int xoffset, int yoffset, int x, int y, int width, int height) {
         if (ArcRuntime.this.inCompat
            && ArcRuntime.this.d3d11
            && width >= 0
            && height >= 0
            && xoffset >= 0
            && yoffset >= 0
            && ArcRuntime.this.cmdPos + 36 + 65536 <= ArcRuntime.this.cmdSlotBytes) {
            ArcRuntime.this.word(ArcRuntime.header(75, 9));
            ArcRuntime.this.word(glName);
            ArcRuntime.this.word(level);
            ArcRuntime.this.word(xoffset);
            ArcRuntime.this.word(yoffset);
            ArcRuntime.this.word(x);
            ArcRuntime.this.word(y);
            ArcRuntime.this.word(width);
            ArcRuntime.this.word(height);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean end(int[] handback) {
         if (!ArcRuntime.this.inCompat) {
            return false;
         } else {
            ArcRuntime.this.inCompat = false;
            if (ArcRuntime.this.path == 16 && this.arrayDraws >= 8 && CompatUpload.enabled()) {
               ArcRuntime.this.cmd.set(ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + this.endHintPos, ArcRuntime.this.vtxPos);
               CompatUpload.saved = CompatUpload.saved + (this.arrayDraws - 1);
            }

            MemorySegment.copy(handback, 0, ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + this.handbackPos, 38);
            ArcRuntime.this.word(ArcRuntime.header(2, 1));

            int r;
            try {
               ArcNative.workerRoom();
               r = (int)ArcNative.H.SUBMIT.invokeExact((int)ArcRuntime.this.slot, (int)ArcRuntime.this.cmdSubmitted, (int)ArcRuntime.this.cmdPos);
            } catch (Throwable var4) {
               throw ArcRuntime.rethrow(var4);
            }

            ArcRuntime.this.cmdSubmitted = ArcRuntime.this.cmdPos;
            return ArcRuntime.this.submitted("arc_submit (compat)", r);
         }
      }

      @Override
      public KeptPasses newKept() {
         KeptPasses k = new KeptPasses();
         this.keptCopies.add(k);
         return k;
      }

      private boolean between() {
         return ArcRuntime.this.slot >= 0
            && !ArcRuntime.this.failed
            && !ArcRuntime.this.inUi
            && !ArcRuntime.this.inTerrain
            && !ArcRuntime.this.inEntity
            && !ArcRuntime.this.inCompat
            && ArcRuntime.this.cmdSubmitted == ArcRuntime.this.cmdPos;
      }

      @Override
      public boolean markKeep() {
         if (!this.between()) {
            this.keepCmd = -1;
            return false;
         } else {
            this.keepCmd = ArcRuntime.this.cmdPos;
            this.keepVtx = ArcRuntime.this.vtxPos;
            this.keepFrame = ArcRuntime.this.framesEnded;
            this.keepReleases = 0;
            return true;
         }
      }

      @Override
      public boolean keep(KeptPasses into) {
         int from = this.keepCmd;
         this.keepCmd = -1;
         into.reset(0, 0);
         if (from >= 0 && this.keepFrame == ArcRuntime.this.framesEnded && this.between()) {
            int n = ArcRuntime.this.cmdPos - from >> 2;
            int bytes = ArcRuntime.this.vtxPos - this.keepVtx;
            into.reset(n, bytes);
            into.vertexBase = this.keepVtx;
            int[] w = into.words;
            MemorySegment.copy(ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + from, w, 0, n);
            if (bytes > 0) {
               MemorySegment.copy(ArcRuntime.this.vtx, ValueLayout.JAVA_BYTE, ArcRuntime.this.vtxSlotOff + this.keepVtx, into.vertices, 0, bytes);
            }

            boolean pass = false;
            int p = 0;

            while (p < n) {
               int op = w[p] & 65535;
               int len = w[p] >>> 16;
               if (len == 0 || p + len > n) {
                  into.reset(0, 0);
                  return false;
               }

               switch (op) {
                  case 1:
                     if (pass || w[p + 1] != 16) {
                        into.reset(0, 0);
                        return false;
                     }

                     pass = true;
                     if (w[p + 2] != 0) {
                        into.offsetAt(p + 2);
                     }
                     break;
                  case 2:
                     pass = false;
                  case 64:
                  case 65:
                  case 66:
                  case 67:
                  case 68:
                  case 69:
                  case 70:
                  case 71:
                  case 76:
                  case 83:
                     break;
                  case 72:
                     into.offsetAt(p + 3);
                     into.draws++;
                     break;
                  case 73:
                     into.mesh(w[p + 1]);
                     into.draws++;
                     break;
                  case 79:
                     int parts = w[p + 19] + w[p + 20];

                     for (int i = 0; i < parts; i++) {
                        into.mesh(w[p + 21 + i * 4 + 1]);
                     }

                     into.draws += parts;
                     break;
                  default:
                     into.reset(0, 0);
                     return false;
               }

               p += len;
            }

            for (int i = 0; i < this.keepReleases; i++) {
               pass |= into.usesMesh(this.keepReleased[i]);
            }

            if (pass) {
               into.reset(0, 0);
               return false;
            } else {
               into.validate();
               return true;
            }
         } else {
            return false;
         }
      }

      @Override
      public boolean drawKept(KeptPasses k) {
         if (!k.valid() || !this.between()) {
            return false;
         } else if (k.wordCount == 0) {
            return true;
         } else {
            int at = k.vertexBytes == 0 ? k.vertexBase : k.placeAt(ArcRuntime.this.vtxPos);
            if (ArcRuntime.this.cmdPos + k.wordCount * 4 + 65536 <= ArcRuntime.this.cmdSlotBytes
               && (k.vertexBytes <= 0 || at + k.vertexBytes + 1048576 <= ArcRuntime.this.vtxSlotBytes)) {
               if (k.vertexBytes > 0) {
                  k.moveTo(at);
                  MemorySegment.copy(k.vertices, 0, ArcRuntime.this.vtx, ValueLayout.JAVA_BYTE, ArcRuntime.this.vtxSlotOff + at, k.vertexBytes);
                  ArcRuntime.this.vtxPos = at + k.vertexBytes;
               }

               MemorySegment.copy(k.words, 0, ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, k.wordCount);
               ArcRuntime.this.cmdPos = ArcRuntime.this.cmdPos + k.wordCount * 4;

               int r;
               try {
                  ArcNative.workerRoom();
                  r = (int)ArcNative.H.SUBMIT.invokeExact((int)ArcRuntime.this.slot, (int)ArcRuntime.this.cmdSubmitted, (int)ArcRuntime.this.cmdPos);
               } catch (Throwable var5) {
                  throw ArcRuntime.rethrow(var5);
               }

               ArcRuntime.this.cmdSubmitted = ArcRuntime.this.cmdPos;
               ArcRuntime.this.submitted("arc_submit (kept)", r);
               return true;
            } else {
               return false;
            }
         }
      }

      @Override
      public boolean appendKept(KeptPasses k, int dirty, int same) {
         if (ArcRuntime.this.inCompat && k.valid() && k.inline && this.room(k.wordCount, k.vertexBytes + k.align)) {
            if (k.vertexBytes > 0) {
               int at = k.placeAt(ArcRuntime.this.vtxPos);
               k.moveTo(at);
               MemorySegment.copy(k.vertices, 0, ArcRuntime.this.vtx, ValueLayout.JAVA_BYTE, ArcRuntime.this.vtxSlotOff + at, k.vertexBytes);
               ArcRuntime.this.vtxPos = at + k.vertexBytes;
            }

            k.copyInto(this.keptSink, dirty, same);
            this.arrayDraws = this.arrayDraws + k.arrayDraws;
            return true;
         } else {
            return false;
         }
      }

      @Override
      public int[] openWords() {
         if (!ArcRuntime.this.inCompat) {
            return null;
         } else {
            int from = this.endHintPos - 8;
            int[] w = new int[ArcRuntime.this.cmdPos - from >> 2];
            MemorySegment.copy(ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + from, w, 0, w.length);
            return w;
         }
      }

      @Override
      public int meshCreate(int format, int primitive, byte[] vertices, int vertexCount) {
         if (ArcRuntime.this.failed) {
            return -1;
         } else {
            try {
               if (ArcRuntime.this.meshesQueued) {
                  ArcNative.workerRoom();
               } else {
                  ArcNative.workerIdle();
               }

               return (int)ArcNative.HC.MESH_CREATE.invokeExact((int)format, (int)primitive, (MemorySegment)MemorySegment.ofArray(vertices), (int)vertexCount);
            } catch (Throwable var6) {
               throw ArcRuntime.rethrow(var6);
            }
         }
      }

      @Override
      public void meshRelease(int mesh) {
         if (!ArcRuntime.this.failed && mesh > 0) {
            if (this.keepCmd >= 0) {
               if (this.keepReleases == this.keepReleased.length) {
                  this.keepReleased = Arrays.copyOf(this.keepReleased, this.keepReleases * 2);
               }

               this.keepReleased[this.keepReleases++] = mesh;
            }

            int i = 0;

            for (int n = this.keptCopies.size(); i < n; i++) {
               KeptPasses k = this.keptCopies.get(i);
               if (k.valid() && k.usesMesh(mesh)) {
                  k.invalidate();
               }
            }

            try {
               ArcNative.workerRoom();
               ArcNative.HC.MESH_RELEASE.invokeExact((int)mesh);
            } catch (Throwable var5) {
               throw ArcRuntime.rethrow(var5);
            }
         }
      }

      @Override
      public void setCloser(Runnable closer) {
         this.closer = closer;
      }

      @Override
      public long[] stats() {
         long[] s = new long[15];

         try {
            ArcNative.workerIdle();
            int n = (int)ArcNative.HC.STATS.invokeExact((MemorySegment)MemorySegment.ofArray(s), (int)s.length);
            if (n < s.length) {
               ArcRuntime.this.warn.accept("[arc] arc_compat_stats returned " + n + " counters");
            }

            return s;
         } catch (Throwable var3) {
            throw ArcRuntime.rethrow(var3);
         }
      }

      @Override
      public long[] tagStats() {
         MethodHandle h = ArcNative.D.COMPAT_TAG_STATS;
         if (h == null) {
            return null;
         } else {
            long[] s = new long[240];

            try {
               ArcNative.workerIdle();
               int n = (int)h.invokeExact((MemorySegment)MemorySegment.ofArray(s), (int)s.length);
               return n == s.length ? s : null;
            } catch (Throwable var4) {
               throw ArcRuntime.rethrow(var4);
            }
         }
      }
   }

   private final class Shaders implements ArcShaders {
      private boolean loaded;
      private final int[] words = new int[5];

      @Override
      public String load(ByteBuffer blob) {
         if (ArcRuntime.this.slot < 0 && !ArcRuntime.this.failed) {
            int r;
            try {
               r = (int)ArcNative.D.SHADERS_LOAD.invokeExact((MemorySegment)MemorySegment.ofBuffer(blob), (long)blob.remaining());
            } catch (Throwable var4) {
               throw ArcRuntime.rethrow(var4);
            }

            this.loaded = r == 0;
            return this.loaded ? null : "arc_shaders_load " + r + ": " + ArcNative.string(ArcNative.H.LAST_ERROR);
         } else {
            return ArcRuntime.this.slot >= 0 ? "inside a frame" : "ARC failed";
         }
      }

      @Override
      public float centerDepth() {
         if (this.loaded && ArcNative.D.SHADERS_CENTER_DEPTH != null) {
            try {
               return (float)ArcNative.D.SHADERS_CENTER_DEPTH.invokeExact();
            } catch (Throwable var2) {
               throw ArcRuntime.rethrow(var2);
            }
         } else {
            return Float.NaN;
         }
      }

      @Override
      public void unload() {
         if (ArcRuntime.this.slot < 0 && this.loaded) {
            this.loaded = false;

            try {
               ArcNative.D.SHADERS_UNLOAD.invokeExact();
            } catch (Throwable var2) {
               throw ArcRuntime.rethrow(var2);
            }
         }
      }

      @Override
      public boolean loaded() {
         return this.loaded;
      }

      @Override
      public void frame(int[] data, int count) {
         this.command(15, data, count);
      }

      @Override
      public void stage(int program, int renderStage, int entityId, int blockEntityId) {
         int[] w = this.words;
         w[0] = program;
         w[1] = renderStage;
         w[2] = entityId;
         w[3] = blockEntityId;
         this.command(16, w, 4);
      }

      @Override
      public void step(int step, float a, float b, float c, float d) {
         if (!ArcRuntime.this.inUi && !ArcRuntime.this.inTerrain && !ArcRuntime.this.inEntity) {
            ArcRuntime.this.closeCompat();
         }

         int[] w = this.words;
         w[0] = step;
         w[1] = Float.floatToRawIntBits(a);
         w[2] = Float.floatToRawIntBits(b);
         w[3] = Float.floatToRawIntBits(c);
         w[4] = Float.floatToRawIntBits(d);
         this.command(17, w, 5);
      }

      @Override
      public void maps(int[] data, int count) {
         this.command(18, data, count);
      }

      @Override
      public boolean textures(int[] data, int count) {
         return this.command(23, data, count);
      }

      private boolean command(int op, int[] data, int count) {
         if (this.loaded && ArcRuntime.this.slot >= 0 && !ArcRuntime.this.failed && count >= 0 && count <= 32766) {
            boolean inPass = ArcRuntime.this.inCompat || ArcRuntime.this.inUi || ArcRuntime.this.inTerrain || ArcRuntime.this.inEntity;
            int reserve = ArcRuntime.this.inCompat ? 65536 : 4096;
            if (ArcRuntime.this.cmdPos + (count + 1) * 4 + reserve > ArcRuntime.this.cmdSlotBytes) {
               return false;
            } else {
               ArcRuntime.this.word(ArcRuntime.header(op, count + 1));
               MemorySegment.copy(data, 0, ArcRuntime.this.cmd, ValueLayout.JAVA_INT, ArcRuntime.this.cmdSlotOff + ArcRuntime.this.cmdPos, count);
               ArcRuntime.this.cmdPos += count * 4;
               if (inPass) {
                  return true;
               } else {
                  int r;
                  try {
                     ArcNative.workerRoom();
                     r = (int)ArcNative.H.SUBMIT.invokeExact((int)ArcRuntime.this.slot, (int)ArcRuntime.this.cmdSubmitted, (int)ArcRuntime.this.cmdPos);
                  } catch (Throwable var8) {
                     throw ArcRuntime.rethrow(var8);
                  }

                  ArcRuntime.this.cmdSubmitted = ArcRuntime.this.cmdPos;
                  return ArcRuntime.this.submitted("arc_submit (shader command)", r);
               }
            }
         } else {
            return false;
         }
      }
   }
}
