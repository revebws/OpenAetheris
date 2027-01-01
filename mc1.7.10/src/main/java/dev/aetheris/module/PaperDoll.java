package dev.aetheris.module;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.HudCanvas;

public final class PaperDoll {
   public static final String ID = "paperdoll";
   public static final String NAME = "Paper Doll";
   public static final String DESCRIPTION = "Show your own player with its armor and held items. Hidden in third person.";
   public static final int WIDTH = 48;
   public static final int HEIGHT = 68;
   public static final int BLOCK = 30;
   public static final float FEET = 0.9F;
   private static final int[][] OUTLINE = new int[][]{{17, 7, 14, 14}, {17, 21, 14, 20}, {10, 21, 6, 20}, {32, 21, 6, 20}, {17, 41, 6, 20}, {25, 41, 6, 20}};
   public final SliderSetting turn = new SliderSetting("turn", "Turned by", 25.0, -180.0, 180.0, 5.0).suffix("°").describe("0 faces you, 180 shows the back.");
   public final BooleanSetting head = new BooleanSetting("head", "Move the head", true).describe("The head turns and nods as yours does.");
   public final BooleanSetting hideStanding;

   public PaperDoll(String poses) {
      this.hideStanding = new BooleanSetting("hideStanding", "Hide while standing", false).describe("Shown only while you " + poses + ".");
   }

   public boolean shown(boolean firstPerson, boolean there, boolean standing) {
      return firstPerson && there && (!standing || !this.hideStanding.get());
   }

   public static float wrap(float degrees) {
      float a = degrees % 360.0F;
      return a >= 180.0F ? a - 360.0F : (a < -180.0F ? a + 360.0F : a);
   }

   public static float between(float before, float now, float partialTicks) {
      return before + wrap(now - before) * partialTicks;
   }

   public static void outline(HudCanvas canvas, int color) {
      canvas.beginRects();

      for (int[] part : OUTLINE) {
         canvas.fillRect(part[0], part[1], part[0] + part[2], part[1] + part[3], color);
      }

      canvas.endRects();
   }
}
