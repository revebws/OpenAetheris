package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_73783232;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73783232.class})
public abstract class ShadersSpiderEyesMixin {
   @Inject(
      method = {"doRenderLayer(Lnet/minecraft/entity/monster/EntitySpider;FFFFFFF)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$eyesBegin(CallbackInfo ci) {
      Shaders.eyes(true);
   }

   @Inject(
      method = {"doRenderLayer(Lnet/minecraft/entity/monster/EntitySpider;FFFFFFF)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$eyesEnd(CallbackInfo ci) {
      Shaders.eyes(false);
   }
}
