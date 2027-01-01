package dev.aetheris.mc1710;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.AetherisClient;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_93577926;
import org.lwjgl.opengl.GL11;

public final class WorldVisuals {
   private WorldVisuals() {
   }

   public static void setupFog(Minecraft minecraft, float partialTicks) {
      AetherisCore core = AetherisCore.get();
      if (core != null && !core.modules.video.fog.get()) {
         C_74425583 view = minecraft.f_63700667;
         boolean keepFog = view != null
            && minecraft.f_26407825 != null
            && (view.m_27258118(C_26934808.f_80991810) || keepsLiquidFog(C_93577926.m_96885764(minecraft.f_26407825, view, partialTicks).m_80029306()));
         AetherisClient.suppressFog = !keepFog;
         if (!keepFog) {
            GL11.glDisable(2912);
         }
      } else {
         AetherisClient.suppressFog = false;
      }
   }

   static boolean keepsLiquidFog(C_89604096 material) {
      return material == C_89604096.f_99458234 || material == C_89604096.f_70482856;
   }

   public static boolean enables(int capability) {
      if (capability == 2912 && AetherisClient.suppressFog) {
         AetherisClient.fogSkipped++;
         return false;
      } else {
         return true;
      }
   }
}
