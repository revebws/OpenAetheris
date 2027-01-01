package dev.aetheris.mc189.perf.mixin.posememo;

import dev.aetheris.mc189.arc.PoseMemo;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82280655;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_82280655.class})
public abstract class ModelBipedPoseMemoMixin implements PoseMemo.Holder {
   @Unique
   private final PoseMemo.Inputs aetheris$pose = new PoseMemo.Inputs();

   @Override
   public PoseMemo.Inputs aetheris$pose() {
      return this.aetheris$pose;
   }

   @Inject(
      method = {"setRotationAngles"},
      at = {@At("HEAD")}
   )
   private void aetheris$poseBegin(float a, float b, float c, float d, float f, float scale, C_42232651 e, CallbackInfo ci) {
      PoseMemo.begin((C_82280655)(Object)this);
   }

   @Inject(
      method = {"setRotationAngles"},
      at = {@At("RETURN")}
   )
   private void aetheris$poseEnd(float a, float b, float c, float d, float f, float scale, C_42232651 e, CallbackInfo ci) {
      PoseMemo.end((C_82280655)(Object)this, C_82280655.class, e, a, b, c, d, f, scale);
   }
}
