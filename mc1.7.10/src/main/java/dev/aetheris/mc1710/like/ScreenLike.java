package dev.aetheris.mc1710.like;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;

public interface ScreenLike {
   default void onResize(Minecraft mc, int width, int height) {
      ((C_85740840)this).m_55923303(mc, width, height);
   }
}
