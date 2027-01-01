package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_32232284;

public interface RenderManagerLike {
   default boolean isDebugBoundingBox() {
      return C_32232284.f_93250883;
   }

   default void setDebugBoundingBox(boolean on) {
      C_32232284.f_93250883 = on;
   }

   default void setPlayerViewY(float yaw) {
      ((C_32232284)this).f_72637476 = yaw;
   }

   default boolean isRenderShadow() {
      return RenderManagerLike.Shadows.on;
   }

   default void setRenderShadow(boolean on) {
      RenderManagerLike.Shadows.on = on;
   }

   public static final class Shadows {
      public static boolean on = true;

      private Shadows() {
      }
   }
}
