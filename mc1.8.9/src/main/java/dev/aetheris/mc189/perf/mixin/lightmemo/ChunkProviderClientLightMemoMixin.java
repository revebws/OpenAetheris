package dev.aetheris.mc189.perf.mixin.lightmemo;

import dev.aetheris.mc189.perf.light.LightMemo;
import net.minecraft.unmapped.C_30731159;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_30731159.class})
public abstract class ChunkProviderClientLightMemoMixin {
   @Inject(
      method = {"loadChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$loaded(int x, int z, CallbackInfoReturnable<?> cir) {
      LightMemo.changed();
   }

   @Inject(
      method = {"unloadChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$unloaded(int x, int z, CallbackInfo ci) {
      LightMemo.changed();
   }
}
