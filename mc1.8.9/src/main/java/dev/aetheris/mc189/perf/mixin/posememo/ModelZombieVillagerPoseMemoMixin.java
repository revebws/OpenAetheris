package dev.aetheris.mc189.perf.mixin.posememo;

import dev.aetheris.mc189.arc.PoseMemo;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_81412501;
import net.minecraft.unmapped.C_82280655;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_81412501.class})
public abstract class ModelZombieVillagerPoseMemoMixin {
   @Inject(
      method = {"setRotationAngles"},
      at = {@At("RETURN")}
   )
   private void aetheris$poseEnd(float a, float b, float c, float d, float f, float scale, C_42232651 e, CallbackInfo ci) {
      PoseMemo.end((C_82280655)(Object)this, C_81412501.class, e, a, b, c, d, f, scale);
   }
}
