package dev.aetheris.mc1710.like;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_97866173;

public interface MinecraftLike {
   default C_42232651 getRenderViewEntity() {
      return ((Minecraft)this).f_63700667;
   }

   default void setRenderViewEntity(C_42232651 e) {
      ((Minecraft)this).f_63700667 = (C_74425583)e;
   }

   default C_32232284 getRenderManager() {
      return C_32232284.f_14776289;
   }

   default C_84615110 getRenderItem() {
      return C_97866173.f_54845318;
   }

   default C_35412243 getItemRenderer() {
      return ((Minecraft)this).f_19113424.f_75697535;
   }

   default boolean isConnectedToRealms() {
      return false;
   }

   default void updateDisplay() {
      ((Minecraft)this).m_14973631();
   }
}
