package dev.aetheris.mc1710.like;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;

public interface RenderItemLike {
   default void renderItemAndEffectIntoGUI(C_88708284 item, int x, int y) {
      Minecraft mc = Minecraft.m_20213497();
      ((C_84615110)this).m_28591838(mc.f_21497584, mc.m_65924382(), item, x, y);
   }

   default void renderItemIntoGUI(C_88708284 item, int x, int y) {
      Minecraft mc = Minecraft.m_20213497();
      ((C_84615110)this).m_88764363(mc.f_21497584, mc.m_65924382(), item, x, y);
   }

   default void renderItemOverlays(C_23014920 font, C_88708284 item, int x, int y) {
      ((C_84615110)this).m_87954625(font, Minecraft.m_20213497().m_65924382(), item, x, y);
   }

   default void renderItemOverlayIntoGUI(C_23014920 font, C_88708284 item, int x, int y, String text) {
      ((C_84615110)this).m_69117106(font, Minecraft.m_20213497().m_65924382(), item, x, y, text);
   }
}
