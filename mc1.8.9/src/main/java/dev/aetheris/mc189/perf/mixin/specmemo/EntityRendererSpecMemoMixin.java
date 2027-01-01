package dev.aetheris.mc189.perf.mixin.specmemo;

import dev.aetheris.mc189.perf.frame.SpecMemo;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererSpecMemoMixin {
   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At("HEAD")}
   )
   private void aetheris$frameBegins(float partialTicks, long nanoTime, CallbackInfo ci) {
      SpecMemo.beginFrame();
   }

   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At("RETURN")}
   )
   private void aetheris$frameEnds(float partialTicks, long nanoTime, CallbackInfo ci) {
      SpecMemo.endFrame();
   }
}
