package dev.aetheris.arc.api;

import java.nio.ByteBuffer;

public interface ArcShaders {
   int FIXED = -1;
   int STEP_BEGIN_WORLD = 1;
   int STEP_DEFERRED = 2;
   int STEP_PRE_HAND = 3;
   int STEP_COMPOSITE = 4;
   int STEP_SHADOW_BEGIN = 5;
   int STEP_SHADOW_TRANSLUCENT = 6;
   int STEP_SHADOW_END = 7;

   String load(ByteBuffer var1);

   void unload();

   boolean loaded();

   void frame(int[] var1, int var2);

   void stage(int var1, int var2, int var3, int var4);

   void step(int var1, float var2, float var3, float var4, float var5);

   default void maps(int[] data, int count) {
   }

   default boolean textures(int[] data, int count) {
      return false;
   }

   default float centerDepth() {
      return Float.NaN;
   }
}
