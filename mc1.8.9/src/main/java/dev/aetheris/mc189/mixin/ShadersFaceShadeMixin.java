package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_48507627;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_48507627.class})
public abstract class ShadersFaceShadeMixin {
   @Inject(
      method = {"getFaceBrightness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$flatFace(C_28786548 facing, CallbackInfoReturnable<Float> cir) {
      if (Shaders.flatFaces()) {
         cir.setReturnValue(1.0F);
      }
   }
}
