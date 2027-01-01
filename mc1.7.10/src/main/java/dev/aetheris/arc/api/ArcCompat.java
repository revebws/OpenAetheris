package dev.aetheris.arc.api;

import java.nio.ByteBuffer;
import java.util.function.IntConsumer;

public interface ArcCompat {
   int FMT_POSITION = 1;
   int FMT_POSITION_COLOR = 2;
   int FMT_POSITION_TEX = 3;
   int FMT_POSITION_NORMAL = 4;
   int FMT_POSITION_TEX_COLOR = 5;
   int FMT_POSITION_TEX_NORMAL = 6;
   int FMT_POSITION_TEX_LMAP_COLOR = 7;
   int FMT_POSITION_TEX_COLOR_NORMAL = 8;
   int FMT_BLOCK = 9;
   int FMT_ITEM = 10;
   int FMT_PARTICLE = 11;
   int FMT_GLYPH = 12;
   int FMT_PARTICLE_NORMAL = 13;
   int PRIM_LINES = 1;
   int PRIM_LINE_LOOP = 2;
   int PRIM_LINE_STRIP = 3;
   int PRIM_TRIANGLES = 4;
   int PRIM_TRIANGLE_STRIP = 5;
   int PRIM_TRIANGLE_FAN = 6;
   int PRIM_QUADS = 7;
   int OP_RASTER = 65;
   int OP_FOG = 66;
   int OP_LIGHTS = 67;
   int OP_CURRENT = 68;
   int OP_TEXTURES = 69;
   int OP_VIEW = 70;
   int RASTER_WORDS = 14;
   int FOG_WORDS = 9;
   int LIGHTS_WORDS = 28;
   int CURRENT_WORDS = 11;
   int TEXTURES_WORDS = 3;
   int VIEW_WORDS = 8;
   int HANDBACK_WORDS = 38;
   int OP_OVERLAY = 76;
   int OVERLAY_WORDS = 5;
   int MATRIX_PROJECTION = 0;
   int MATRIX_MODELVIEW = 1;
   int MATRIX_TEXTURE0 = 2;
   int MATRIX_TEXTURE1 = 3;
   int BLEND = 1;
   int DEPTH_TEST = 2;
   int DEPTH_WRITE = 4;
   int CULL = 8;
   int ALPHA_TEST = 16;
   int FOG_ON = 32;
   int LIGHTING = 64;
   int LIGHT0 = 128;
   int LIGHT1 = 256;
   int COLOR_MATERIAL = 512;
   int TEXTURE0 = 1024;
   int TEXTURE1 = 2048;
   int POLYGON_OFFSET = 4096;
   int SCISSOR = 8192;
   int LOGIC_OP = 16384;
   int FLAT = 32768;
   int NORMALIZE = 65536;
   int RESCALE_NORMAL = 131072;
   int MASK_R = 262144;
   int MASK_G = 524288;
   int MASK_B = 1048576;
   int MASK_A = 2097152;
   int FOG_RADIAL = 4194304;
   int NORMAL_BIASED = 8388608;
   int LABEL_WORDS = 20;
   int LABEL_PART_WORDS = 4;
   int LABEL_PARTS = 32;
   int PARTICLES_WORDS = 16;
   int PARTICLE_INTS = 15;
   int CLEAR_COLOR = 16384;
   int CLEAR_DEPTH = 256;
   float MOST_PIXELS = 16384.0F;
   int DEFER_NOW = 0;
   int DEFER_SKY = 1;
   int DEFER_COLOUR = 2;
   int DEFER_WITH_DEPTH = 3;
   int DEFER_DEPTH = 4;
   int DEFER_WITH_LATE_DEPTH = 5;
   int BEFORE_FRAME_END = 0;
   int BEFORE_UI = 1;
   int BEFORE_TERRAIN = 2;
   int BEFORE_ENTITY = 3;
   int OP_TAG = 83;
   int TAGS = 48;

   boolean begin();

   boolean isOpen();

   boolean room(int var1, int var2);

   void group(int var1, int[] var2, int var3);

   void matrix(int var1, float[] var2, int var3);

   boolean draw(int var1, int var2, ByteBuffer var3, int var4, int var5, int var6);

   void drawMesh(int var1, int var2, int var3);

   default boolean canLabel() {
      return false;
   }

   default void label(float[] m, int offset, float lightU, float lightV, int[] parts, int faintParts, int opaqueParts) {
      throw new UnsupportedOperationException("ARC_OP_COMPAT_LABEL");
   }

   default boolean sceneLabels(int kind, int first, int count, int[] words, int n) {
      return false;
   }

   default boolean sceneShadows(int[] words, int n) {
      return false;
   }

   default boolean canParticles() {
      return false;
   }

   default boolean particles(int[] words, int[] records, int at, int ints) {
      return false;
   }

   default boolean clear(int mask, float r, float g, float b, float a, float depth) {
      return false;
   }

   default boolean copy(int glName, int level, int xoffset, int yoffset, int x, int y, int width, int height) {
      return false;
   }

   default boolean canPost() {
      return false;
   }

   default boolean post(float saturation, float contrast, float history, float blur, boolean keep) {
      return this.post(saturation, contrast, history, blur, keep, 0, 0);
   }

   default boolean post(float saturation, float contrast, float history, float blur, boolean keep, int sourceWidth, int sourceHeight) {
      return false;
   }

   default boolean canMotion() {
      return false;
   }

   default boolean motion(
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
      return false;
   }

   static boolean motionFits(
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
      for (int i = 0; i < 16; i++) {
         if (!Float.isFinite(before[i]) || !Float.isFinite(still[i])) {
            return false;
         }
      }

      return begin >= -4.0F
         && begin <= end
         && end <= 4.0F
         && longest >= 0.0F
         && longest <= 16384.0F
         && samples >= 0
         && samples <= 32
         && blendFits(amount, centre, centreEdge, sourceWidth, sourceHeight);
   }

   static boolean framesFit(int slot, float open, float[] kept, float amount, float centre, float centreEdge, int sourceWidth, int sourceHeight) {
      float sum = open;
      boolean good = open >= 0.0F && slot >= 0 && slot < kept.length;

      for (float weight : kept) {
         good &= weight >= 0.0F;
         sum += weight;
      }

      return good && sum > 0.98F && sum < 1.02F && blendFits(amount, centre, centreEdge, sourceWidth, sourceHeight);
   }

   private static boolean blendFits(float amount, float centre, float centreEdge, int sourceWidth, int sourceHeight) {
      return amount >= 0.0F
         && amount <= 1.0F
         && centre >= 0.0F
         && centre <= 16384.0F
         && centreEdge >= 0.0F
         && centreEdge <= 16384.0F
         && sourceWidth >= 0
         && sourceHeight >= 0
         && sourceWidth == 0 == (sourceHeight == 0);
   }

   default boolean frames(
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
      return false;
   }

   default boolean multisample(boolean on) {
      return false;
   }

   default boolean canDefer() {
      return false;
   }

   default boolean canKeep() {
      return this.canDefer();
   }

   default boolean defer(int mode) {
      return false;
   }

   default boolean defer(int mode, float bottom) {
      return this.defer(mode);
   }

   default boolean replay() {
      return false;
   }

   default boolean replayDepth() {
      return false;
   }

   default void setBeforePass(IntConsumer hook) {
   }

   default KeptPasses newKept() {
      return new KeptPasses();
   }

   default boolean markKeep() {
      return false;
   }

   default boolean keep(KeptPasses into) {
      return false;
   }

   default boolean drawKept(KeptPasses kept) {
      return false;
   }

   default boolean appendKept(KeptPasses kept, int dirty, int same) {
      return false;
   }

   default int[] openWords() {
      return null;
   }

   boolean end(int[] var1);

   int meshCreate(int var1, int var2, byte[] var3, int var4);

   void meshRelease(int var1);

   void setCloser(Runnable var1);

   long[] stats();

   default long[] tagStats() {
      return null;
   }
}
