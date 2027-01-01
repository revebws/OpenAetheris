package dev.aetheris.mc189.perf.mixin.tickscene;

import dev.aetheris.mc189.arc.SceneLooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.minecraft.client.network.NetworkPlayerInfo$1"}
)
public abstract class PlayerTexturesSceneMixin {
   @Inject(
      method = {"skinAvailable"},
      at = {@At("HEAD")}
   )
   private void aetheris$sceneLooksBegin(CallbackInfo ci) {
      SceneLooks.begin();
   }

   @Inject(
      method = {"skinAvailable"},
      at = {@At("RETURN")}
   )
   private void aetheris$sceneLooksEnd(CallbackInfo ci) {
      SceneLooks.end();
   }
}
