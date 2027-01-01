package dev.aetheris.mc189.perf.mixin.tickscene;

import dev.aetheris.mc189.arc.TickScene;
import net.minecraft.unmapped.C_50148095;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_50148095.class})
public abstract class LayerCustomHeadSceneMixin {
   @Inject(
      method = {"doRenderLayer"},
      at = {@At("HEAD")}
   )
   private void aetheris$sceneLayer(
      C_74425583 entity, float limbSwing, float amount, float partialTicks, float age, float yaw, float pitch, float scale, CallbackInfo ci
   ) {
      if (TickScene.capturing) {
         TickScene.layer(false);
      }
   }
}
