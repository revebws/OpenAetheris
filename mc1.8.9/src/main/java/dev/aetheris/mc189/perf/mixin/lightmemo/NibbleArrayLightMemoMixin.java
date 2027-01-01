package dev.aetheris.mc189.perf.mixin.lightmemo;

import dev.aetheris.mc189.perf.light.LightMemo;
import net.minecraft.unmapped.C_66617355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_66617355.class})
public abstract class NibbleArrayLightMemoMixin {
   @Inject(
      method = {"setIndex"},
      at = {@At("HEAD")}
   )
   private void aetheris$lightChanged(int index, int value, CallbackInfo ci) {
      LightMemo.changed();
   }
}
