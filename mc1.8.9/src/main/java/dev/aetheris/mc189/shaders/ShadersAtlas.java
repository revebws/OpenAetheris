package dev.aetheris.mc189.shaders;

import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;

final class ShadersAtlas {
   private static final float UV_INSET = 0.02F;

   private ShadersAtlas() {
   }

   static int width(C_83717615 atlas) {
      C_74688326 s = sprite(atlas);
      float du = s == null ? 0.0F : s.m_53884276() - s.m_69911196();
      return du <= 0.0F ? 0 : Math.round((s.m_84112139() - 0.02F) / du);
   }

   static int height(C_83717615 atlas) {
      C_74688326 s = sprite(atlas);
      float dv = s == null ? 0.0F : s.m_50184343() - s.m_77620165();
      return dv <= 0.0F ? 0 : Math.round((s.m_32165798() - 0.02F) / dv);
   }

   private static C_74688326 sprite(C_83717615 atlas) {
      return atlas == null ? null : atlas.m_09307214("minecraft:blocks/stone");
   }
}
