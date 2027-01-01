package dev.aetheris.mc189.fixes;

import dev.aetheris.mc189.game.Game;
import net.minecraft.unmapped.C_76792751;

public final class DebugShortcut {
   private boolean pressed;
   private boolean info;
   private boolean chart;
   private boolean lagometer;

   public void key(int key, boolean down, C_76792751 settings) {
      if (key == 61) {
         this.pressed = down;
         this.info = settings.f_63869242;
         this.chart = settings.f_25049607;
         this.lagometer = Game.lagometer(settings);
      } else if (this.pressed && down && shortcut(key)) {
         this.pressed = false;
         settings.f_63869242 = this.info;
         settings.f_25049607 = this.chart;
         Game.setLagometer(settings, this.lagometer);
      }
   }

   public void forget() {
      this.pressed = false;
   }

   static boolean shortcut(int key) {
      switch (key) {
         case 20:
         case 25:
         case 30:
         case 31:
         case 32:
         case 33:
         case 35:
         case 48:
            return true;
         case 21:
         case 22:
         case 23:
         case 24:
         case 26:
         case 27:
         case 28:
         case 29:
         case 34:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         default:
            return false;
      }
   }
}
