package dev.aetheris.arc.api;

import java.nio.ByteBuffer;
import java.util.Arrays;

public interface ArcEntity {
   int VERTEX_BYTES = 32;
   int INSTANCE_INTS = 16;
   int MAX_MODEL_QUADS = 16384;
   int BLEND = 1;
   int LOD0 = 2;
   int CULL = 4;
   int GLINT = 8;
   int GLINT_KIND_SHIFT = 4;
   int INSTANCE_OVERLAY = 1;
   int INSTANCE_NO_LIGHT = 2;
   int INSTANCE_PAIRED = 4;
   int SCENE_ENTITIES = 0;
   int SCENE_INSTANCES = 1;
   int SCENE_CAPES = 2;
   int SCENE_LABELS = 4;
   int SCENE_SHADOWS = 5;
   int SCENE_ENTITY_INTS = 32;
   int SCENE_INSTANCE_INTS = 16;
   int SCENE_CAPE_INTS = 12;
   int SCENE_LABEL_INTS = 24;
   int SCENE_SHADOW_INTS = 20;
   int SCENE_SHADOW_BLOCK_INTS = 12;
   int SCENE_ROW_INTS = 8;
   int SCENE_VIEW_INTS = 60;

   int createModel(ByteBuffer var1, int var2);

   void releaseModel(int var1);

   boolean entityBegin(int var1);

   void entityView(float[] var1, float[] var2, int var3, float var4, float var5, float var6, float var7, float var8, float var9, boolean var10);

   boolean entityInstances(int[] var1, int var2, int var3);

   void entityLightmap(int var1);

   default boolean glint() {
      return false;
   }

   default boolean paired() {
      return false;
   }

   default void entityTexmat(int kind, float a00, float a01, float a10, float a11, float w0, float w1) {
   }

   void entityDraw(int var1, int var2, int var3, int var4, int var5, float var6);

   boolean entityEnd();

   boolean entityGroups(ArcEntity.DrawGroup[] var1, int var2);

   int instanceRoom();

   default int reserveInstances(int ranged, int tail) {
      return -1;
   }

   default ByteBuffer instanceSlot() {
      return null;
   }

   default boolean entityGroupsInBlock(ArcEntity.DrawGroup[] groups, int size) {
      return this.entityGroups(groups, size);
   }

   default long blockFallbacks() {
      return 0L;
   }

   default boolean scene() {
      return false;
   }

   default boolean sceneWrite(int buffer, int dst, int[] data, int offset, int ints) {
      return false;
   }

   default boolean sceneRows(int[] rows, int count) {
      return false;
   }

   default boolean sceneView(int[] view, int[] order, int sections) {
      return false;
   }

   default boolean sceneDraw(int first, int count) {
      return false;
   }

   default boolean sceneDrawWith(int rows, ArcEntity.DrawGroup[] groups, int size) {
      return false;
   }

   public static class DrawGroup {
      public final int model;
      public final int texture;
      public final int flags;
      public int[] data = new int[16];
      public int count;
      public int ringAt;
      public int ringCap;
      public int arrayBase;
      public ArcEntity.DrawGroup base;
      public int packFirst;
      public int[] places;
      public int placed;
      public int mark;
      private static final int[] NO_PLACES = new int[0];

      protected DrawGroup(int model, int texture, int flags) {
         this.places = NO_PLACES;
         this.model = model;
         this.texture = texture;
         this.flags = flags;
      }

      public final void moveTo(int at) {
         this.close();
         this.mark = at;
      }

      public final void close() {
         int from = this.placed;
         int to = this.count;
         if (from >= to) {
            if (from > to) {
               this.placed = Integer.MAX_VALUE;
            }
         } else {
            if (to > this.places.length) {
               this.places = Arrays.copyOf(this.places, Math.max(this.places.length * 2, to));
            }

            int[] p = this.places;
            int at = this.mark;

            for (int i = from; i < to; i++) {
               p[i] = at;
            }

            this.placed = to;
         }
      }
   }
}
