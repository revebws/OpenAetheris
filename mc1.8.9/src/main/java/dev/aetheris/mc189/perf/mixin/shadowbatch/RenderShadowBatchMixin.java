package dev.aetheris.mc189.perf.mixin.shadowbatch;

import dev.aetheris.mc189.compat.ShadowBatch;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_53593123.class})
public abstract class RenderShadowBatchMixin {
   @Redirect(
      method = {"renderShadow"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private void aetheris$keepShadow(C_96603444 tessellator) {
      if (ShadowBatch.ON) {
         ShadowBatch.draw(tessellator);
      } else {
         tessellator.m_70070273();
      }
   }
}
