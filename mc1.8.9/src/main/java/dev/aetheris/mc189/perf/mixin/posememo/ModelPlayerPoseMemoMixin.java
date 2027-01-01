package dev.aetheris.mc189.perf.mixin.posememo;

import dev.aetheris.mc189.arc.PoseMemo;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82280655;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_06682593.class})
public abstract class ModelPlayerPoseMemoMixin {
   @Inject(
      method = {"setRotationAngles"},
      at = {@At("RETURN")}
   )
   private void aetheris$poseEnd(float a, float b, float c, float d, float f, float scale, C_42232651 e, CallbackInfo ci) {
      PoseMemo.end((C_82280655)(Object)this, C_06682593.class, e, a, b, c, d, f, scale);
   }
}
