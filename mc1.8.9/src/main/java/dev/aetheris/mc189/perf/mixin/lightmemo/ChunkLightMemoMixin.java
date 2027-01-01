package dev.aetheris.mc189.perf.mixin.lightmemo;

import dev.aetheris.mc189.perf.light.LightMemo;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_56057114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_14917579.class})
public abstract class ChunkLightMemoMixin {
   @Inject(
      method = {"fillChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$filled(byte[] data, int sections, boolean full, CallbackInfo ci) {
      LightMemo.changed();
   }

   @Inject(
      method = {"setStorageArrays"},
      at = {@At("HEAD")}
   )
   private void aetheris$sectionsReplaced(C_56057114[] storage, CallbackInfo ci) {
      LightMemo.changed();
   }
}
