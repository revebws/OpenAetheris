package dev.aetheris.mc189.shaders;

public interface ShadersAoTarget {
   boolean aetheris$aoChanged();

   boolean aetheris$aoInAlpha();

   float aetheris$aoLevel();

   void aetheris$setAo(boolean var1, boolean var2, float var3);
}
