package dev.aetheris.mc189.perf.mixin.lightmemo;

import dev.aetheris.mc189.perf.light.LightMemo;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_66617355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_56057114.class})
public abstract class ExtendedBlockStorageLightMemoMixin {
   @Inject(
      method = {"set"},
      at = {@At("HEAD")}
   )
   private void aetheris$blockChanged(int x, int y, int z, C_15815210 state, CallbackInfo ci) {
      LightMemo.changed();
   }

   @Inject(
      method = {"setData"},
      at = {@At("HEAD")}
   )
   private void aetheris$blocksReplaced(char[] data, CallbackInfo ci) {
      LightMemo.changed();
   }

   @Inject(
      method = {"setBlocklightArray"},
      at = {@At("HEAD")}
   )
   private void aetheris$blockLightReplaced(C_66617355 array, CallbackInfo ci) {
      LightMemo.changed();
   }

   @Inject(
      method = {"setSkylightArray"},
      at = {@At("HEAD")}
   )
   private void aetheris$skyLightReplaced(C_66617355 array, CallbackInfo ci) {
      LightMemo.changed();
   }
}
