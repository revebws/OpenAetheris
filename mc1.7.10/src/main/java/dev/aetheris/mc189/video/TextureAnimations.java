package dev.aetheris.mc189.video;

import dev.aetheris.core.VideoSettings;
import net.minecraft.unmapped.C_43134216;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_85717331;

public final class TextureAnimations {
   private static volatile boolean water = true;
   private static volatile boolean lava = true;
   private static volatile boolean fire = true;
   private static volatile boolean portal = true;
   private static volatile boolean other = true;

   private TextureAnimations() {
   }

   public static void refresh(VideoSettings v) {
      water = v.animWater.get();
      lava = v.animLava.get();
      fire = v.animFire.get();
      portal = v.animPortal.get();
      other = v.animOther.get();
   }

   public static boolean fireMoves() {
      return fire;
   }

   public static boolean animate(C_74688326 sprite) {
      if (water && lava && fire && portal && other) {
         return true;
      } else if (!(sprite instanceof C_43134216) && !(sprite instanceof C_85717331)) {
         String name = sprite.m_27627210();
         int slash = name.lastIndexOf(47);
         String file = slash >= 0 ? name.substring(slash + 1) : name;
         if (file.startsWith("water_")) {
            return water;
         } else if (file.startsWith("lava_")) {
            return lava;
         } else if (file.startsWith("fire_layer_")) {
            return fire;
         } else {
            return file.equals("portal") ? portal : other;
         }
      } else {
         return true;
      }
   }
}
