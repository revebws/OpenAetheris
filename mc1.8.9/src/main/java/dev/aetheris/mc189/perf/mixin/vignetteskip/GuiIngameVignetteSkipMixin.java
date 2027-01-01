package dev.aetheris.mc189.perf.mixin.vignetteskip;

import dev.aetheris.mc189.perf.gui.VignetteSkip;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_97866173.class})
public abstract class GuiIngameVignetteSkipMixin {
   @Redirect(
      method = {"renderVignette"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"
      )}
   )
   private void aetheris$vignetteColor(float r, float g, float b, float a) {
      VignetteSkip.color(r, g, b);
      C_37925375.m_64365553(r, g, b, a);
   }

   @Redirect(
      method = {"renderVignette"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private void aetheris$vignetteDraw(C_96603444 tessellator) {
      if (VignetteSkip.skip()) {
         C_93396801 wr = tessellator.m_74061400();
         wr.m_21091689();
         wr.m_69412163();
      } else {
         tessellator.m_70070273();
      }
   }
}
