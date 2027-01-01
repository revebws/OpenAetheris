package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_83165386;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_83165386.class})
public abstract class ShadersEndermanEyesMixin {
   @Inject(
      method = {"doRenderLayer(Lnet/minecraft/entity/monster/EntityEnderman;FFFFFFF)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$eyesBegin(CallbackInfo ci) {
      Shaders.eyes(true);
   }

   @Inject(
      method = {"doRenderLayer(Lnet/minecraft/entity/monster/EntityEnderman;FFFFFFF)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$eyesEnd(CallbackInfo ci) {
      Shaders.eyes(false);
   }
}
