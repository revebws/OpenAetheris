package dev.aetheris.mc189.worldhud;

import dev.aetheris.mc189.game.Game;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_45510667;

public final class Navigation {
   static final String[] CARDINAL = new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
   static final String[] NAMES = new String[]{"North", "Northeast", "East", "Southeast", "South", "Southwest", "West", "Northwest"};
   static final String[] AXES = new String[]{"-Z", "+X -Z", "+X", "+X +Z", "+Z", "-X +Z", "-X", "-X -Z"};

   private Navigation() {
   }

   public static boolean visible(Minecraft mc) {
      return mc.f_26407825 != null && mc.f_28396371 != null && !mc.f_28396371.hasReducedDebug() && !Game.reducedDebug(mc.f_58088711);
   }

   static float bearing(float yaw) {
      float degrees = yaw % 360.0F + 180.0F;
      return degrees < 0.0F ? degrees + 360.0F : (degrees >= 360.0F ? degrees - 360.0F : degrees);
   }

   static int direction(float degrees, boolean diagonals) {
      return diagonals ? (int)((degrees + 22.5F) / 45.0F) % 8 : (int)((degrees + 45.0F) / 90.0F) % 4 * 2;
   }

   static C_28105876 biome(Minecraft mc) {
      int x = C_45510667.m_80489169(mc.f_28396371.f_78826675);
      int z = C_45510667.m_80489169(mc.f_28396371.f_97691941);
      C_14917579 chunk = mc.f_26407825.m_27928573(x >> 4, z >> 4);
      if (chunk != null && !chunk.m_44951106()) {
         int id = chunk.m_17523919()[(z & 15) * 16 + (x & 15)] & 255;
         return id == 255 ? null : C_28105876.m_86806873()[id];
      } else {
         return null;
      }
   }

   static int climateColor(C_28105876 biome) {
      if (biome == null) {
         return -6562650;
      } else {
         return switch (biome.m_99991915()) {
            case f_46991995 -> -4924673;
            case f_05913411 -> -17009;
            case f_20219071 -> -7943681;
            case f_58529972 -> -6562650;
         };
      }
   }
}
