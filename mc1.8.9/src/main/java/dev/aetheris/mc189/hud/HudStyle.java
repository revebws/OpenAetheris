package dev.aetheris.mc189.hud;

import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudPanel;

public final class HudStyle {
   private HudStyle() {
   }

   public static void panel(HudCanvas c, float w, float h, int fill, int border, float radius) {
      panel(c, 0.0F, 0.0F, w, h, fill, border, radius);
   }

   public static void panel(HudCanvas c, float x, float y, float w, float h, int fill, int border, float radius) {
      HudPanel.draw(c, x, y, w, h, fill, border, radius);
   }
}
