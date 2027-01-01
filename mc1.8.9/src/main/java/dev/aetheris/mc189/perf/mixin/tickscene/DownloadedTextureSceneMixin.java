package dev.aetheris.mc189.perf.mixin.tickscene;

import dev.aetheris.mc189.arc.SceneLooks;
import net.minecraft.unmapped.C_63022874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_63022874.class})
public abstract class DownloadedTextureSceneMixin {
   @Inject(
      method = {"setBufferedImage"},
      at = {@At("HEAD")}
   )
   private void aetheris$sceneLooksBegin(CallbackInfo ci) {
      SceneLooks.begin();
   }

   @Inject(
      method = {"setBufferedImage"},
      at = {@At("RETURN")}
   )
   private void aetheris$sceneLooksEnd(CallbackInfo ci) {
      SceneLooks.end();
   }
}
