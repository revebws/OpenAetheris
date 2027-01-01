package dev.aetheris.arc.api;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public interface ArcRenderer {
   String FACTORY_CLASS = "dev.aetheris.arc.ArcFactory";
   int SMP_MIN_LINEAR = 1;
   int SMP_MAG_LINEAR = 2;
   int SMP_MIP_NEAREST = 4;
   int SMP_MIP_LINEAR = 8;
   int SMP_CLAMP_U = 16;
   int SMP_CLAMP_V = 32;
   int SMP_ANISO_SHIFT = 6;
   int SMP_ANISO_MASK = 448;
   int FRAME_PRESENTED = 1;
   int FRAME_SKIPPED = 2;
   int FRAME_DEFERRED = 4;
   int FRAME_SCENE_APART = 8;
   int TUNE_CLEAR_DEFER = 1;
   int TUNE_AHEAD_FLUSH = 2;
   int TUNE_TERRAIN_FACECULL = 3;
   int TUNE_ALPHA_DEPTH = 4;
   int TUNE_ASYNC_LEAD = 5;
   int TUNE_ASYNC = 6;
   int TUNE_VSYNC = 7;
   int TUNE_TEARING = 8;
   int TUNE_FRAME_LATENCY = 9;
   int TUNE_MSAA = 10;
   int TUNE_WORKER_SPIN = 11;
   int TUNE_WORKER_PRIORITY = 12;
   int TUNE_PRODUCER_SPIN = 13;
   int TUNE_PRODUCER_LONG_SPIN = 14;
   int TUNE_KEPT_DEPTH_SKIP = 15;
   int TUNE_COMPAT_MESH_ASYNC = 16;
   int TUNE_TERRAIN_DOWN_SKIP = 17;
   int TUNE_SCENE_DIRECT = 18;
   int TUNE_LABEL_GROUP = 19;
   int TUNE_LABEL_BATCH = 20;
   int TUNE_LABEL_FAINT_DEPTH = 21;
   int TUNE_CLOUD_DEPTH_FILL = 22;
   int TUNE_KEPT_DEPTH_EQUAL = 23;
   int TUNE_CUTOUT_PREPASS = 24;
   int TUNE_TERRAIN_CULL = 25;
   int TUNE_FENCE_MARKS = 26;
   int TUNE_TERRAIN_GPU = 27;
   int TUNE_LABEL_DIRECT = 28;
   int TUNE_LABEL_GPU = 29;
   int TUNE_MARK_DRAIN = 30;
   int TUNE_MARK_ENTITY_DRAWS = 31;
   int TUNE_MARK_STATS = 32;
   int TUNE_COMPOSITE_DRAW = 33;
   int TUNE_ENTITY_SHORT = 36;
   int TUNE_ENTITY_NEAR_DEPTH = 37;
   int TUNE_DEFER_DEPTH = 34;
   int TUNE_AHEAD_SLEEP = 35;
   int TUNE_LABEL_MERGE = 41;
   int TUNE_COMPAT_KEYS = 42;
   int TUNE_SENDER = 50;
   int TUNE_BUSY = 68;
   int TUNE_PRESENT_ASIDE = 69;
   int TUNE_FREE_READS = 70;
   int TUNE_KEPT_STATES = 71;
   int TUNE_PARTICLE_LIST = 72;
   int TUNE_EVEN_PACE = 73;
   int TUNE_COPY_WRITES = 74;
   int TUNE_TERRAIN_SIDES = 75;
   int TUNE_FEW_INPUTS = 80;
   int TUNE_TERRAIN_SEEN = 81;
   int TUNE_TERRAIN_PLAIN = 82;
   int TUNE_ENTITY_MESH = 54;
   int TUNE_DEFER_BLOCKED = 61;
   int TUNE_DEFER_PACED = 62;
   int TUNE_WORKER_LIFT = 63;
   int TUNE_WORKER_CYCLES = 60;
   int TUNE_TERRAIN_PAGES = 59;
   int TUNE_DRAW_HIDDEN = 64;
   int TUNE_LABEL_LIST = 65;
   int TUNE_SCENE_ECHO = 46;
   int READBACK_TOO_SMALL = -1;
   long IMAGE_REFUSED = -1L;
   long IMAGES_GONE = -2L;
   int GPU_MARK_COUNTERS = 28;
   int GPU_MARK_NATIVE = 61440;
   int GPU_MARK_DRAIN = 61686;
   int GPU_MARK_ENTITY_TEXTURE = 62464;

   String describe();

   String backendId();

   boolean inFrame();

   void beginFrame();

   void endFrame();

   default long framesEnded() {
      return -1L;
   }

   default long[] streamStats() {
      return null;
   }

   default long framesCompleted() {
      return -1L;
   }

   int createTexture(int var1, int var2, int[] var3, boolean var4, boolean var5);

   boolean updateTexture(int var1, int var2, int var3, int[] var4);

   int textureGlName(int var1);

   default void destroyTexture(int handle) {
   }

   default int textureAlloc(int width, int height, int levels) {
      return -4;
   }

   default boolean textureUpload(int handle, int level, int x, int y, int width, int height, IntBuffer pixels) {
      return false;
   }

   default boolean textureUpload(int handle, int level, int x, int y, int width, int height, int[] pixels, int offset) {
      return false;
   }

   default boolean textureSampler(int handle, int state, float minLod, float maxLod, float lodBias) {
      return false;
   }

   default boolean textureRead(int handle, int level, int x, int y, int width, int height, int[] out, boolean gpu) {
      return false;
   }

   default boolean textureSetName(int handle, int glName) {
      return false;
   }

   default int textureByName(int glName) {
      return 0;
   }

   boolean uiBegin(float var1, float var2, int var3, int var4);

   void uiQuad(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9);

   void uiRect(float var1, float var2, float var3, float var4, int var5);

   boolean uiEnd();

   default long[] workerStats() {
      return null;
   }

   default boolean workerClock(long[] out) {
      return false;
   }

   default long[] sceneCounts() {
      return null;
   }

   default int frameFlags(long frame) {
      return -1;
   }

   default boolean sceneTarget(int width, int height, boolean depth) {
      return false;
   }

   default void clearColor(float r, float g, float b, float a) {
   }

   default int windowRefreshHz(long hwnd) {
      return 0;
   }

   default void presentInterval(long nanos) {
   }

   default boolean framesAhead(int frames) {
      return false;
   }

   default boolean tune(int key, long value) {
      return false;
   }

   default int ringSlots() {
      return 0;
   }

   default boolean setWindow(long parentHwnd, boolean hidden) {
      return false;
   }

   default int[] windowBorderless(long hwnd, boolean on) {
      return null;
   }

   default boolean windowShow(long hwnd, int cmd) {
      return false;
   }

   default boolean windowResize(long hwnd, int width, int height) {
      return false;
   }

   default long foregroundWindow() {
      return 0L;
   }

   default int lastFrameFlags() {
      return 0;
   }

   default long framesLost() {
      return 0L;
   }

   default boolean requestReadback() {
      return false;
   }

   default boolean readbackNow() {
      return false;
   }

   default int pollReadback(byte[] rgba, int[] size) {
      return -4;
   }

   default int pollReadback(ByteBuffer rgba, int[] size) {
      return -4;
   }

   default long adapter() {
      return 0L;
   }

   default boolean openImages(long process, long[] textures, long fence, int width, int height) {
      return false;
   }

   default void closeImages() {
   }

   default long imageTo(int texture) {
      return -2L;
   }

   ArcTerrain terrain();

   ArcEntity entity();

   default ArcShaders shaders() {
      return null;
   }

   default ArcCompat compat() {
      return null;
   }

   boolean failed();

   default boolean deviceGone() {
      return false;
   }

   default long refused() {
      return 0L;
   }

   void resetStats();

   ArcStats stats();

   default ArcStats statsSnapshot() {
      ArcStats s = this.stats();
      ArcCompat c = this.compat();
      s.compat = c == null ? null : c.stats();
      return s;
   }

   String probeVulkanOnGameWindow();

   void shutdown();

   default boolean gpuMarksEnable(int maxPerFrame) {
      return false;
   }

   default void gpuMark(int id) {
   }

   default int gpuMarksRead(int[] out, long[] counters) {
      return 0;
   }
}
