package dev.aetheris.mc189.perf.mixin.modelbatch;

import dev.aetheris.mc189.compat.ModelBatch;
import net.minecraft.unmapped.C_03946929;
import net.minecraft.unmapped.C_41102159;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03946929.class})
public abstract class BlockModelRendererModelBatchMixin {
   @Inject(
      method = {"renderModelBrightnessColor(Lnet/minecraft/client/resources/model/IBakedModel;FFFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$oneDraw(C_41102159 model, float brightness, float red, float green, float blue, CallbackInfo ci) {
      if (ModelBatch.ON && ModelBatch.draw(model, brightness, red, green, blue)) {
         ci.cancel();
      }
   }
}
