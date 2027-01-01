package dev.aetheris.mc189.perf.mixin.entlimits;

import dev.aetheris.mc189.perf.limits.EntityLimits;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_02954055.class})
public abstract class LayerArmorBaseMixin {
   @Inject(
      method = {"doRenderLayer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$limitArmor(C_74425583 entity, float f, float g, float partialTicks, float h, float i, float j, float scale, CallbackInfo ci) {
      if (EntityLimits.currentDistSq > EntityLimits.ARMOR_SQ) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderGlint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$limitGlint(CallbackInfo ci) {
      if (EntityLimits.currentDistSq > EntityLimits.GLINT_SQ) {
         ci.cancel();
      }
   }
}
