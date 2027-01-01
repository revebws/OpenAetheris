package dev.aetheris.arc.api;

import java.nio.ByteBuffer;

public interface ArcTerrain {
   int SOLID = 0;
   int CUTOUT_MIPPED = 1;
   int CUTOUT = 2;
   int TRANSLUCENT = 3;
   int TILE = 4;
   int TILE_TEXT = 5;
   int LAYERS = 6;
   int FOG_NONE = 0;
   int FOG_LINEAR = 1;
   int FOG_EXP = 2;
   int FOG_EXP2 = 3;
   int MAX_LIGHTS = 16;

   boolean indirect();

   int buildMesh(ByteBuffer var1, int var2, boolean var3, int var4, int var5, int var6);

   default int buildFineMesh(ByteBuffer blockVertices, int vertexCount, int ox, int oy, int oz) {
      return this.buildMesh(blockVertices, vertexCount, true, ox, oy, oz);
   }

   int commitMesh(int var1);

   void releaseMesh(int var1);

   boolean passBegin();

   boolean passBegin(int var1);

   void texture(int var1);

   default void lightmap(int glName) {
   }

   default boolean lights(float[] lights, int count) {
      return false;
   }

   boolean list(int var1, int[] var2, int var3);

   void view(
      float[] var1,
      float[] var2,
      int var3,
      int var4,
      int var5,
      float var6,
      float var7,
      float var8,
      int var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      boolean var16
   );

   default void solidHoles(boolean on) {
   }

   void draw(int var1, float var2);

   boolean passEnd();
}
