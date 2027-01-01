package dev.aetheris.hud;

public interface HudCanvas {
   int textWidth(String var1);

   int fontHeight();

   void fillRect(float var1, float var2, float var3, float var4, int var5);

   default void beginRects() {
   }

   default void endRects() {
   }

   void drawText(String var1, float var2, float var3, int var4, boolean var5);
}
