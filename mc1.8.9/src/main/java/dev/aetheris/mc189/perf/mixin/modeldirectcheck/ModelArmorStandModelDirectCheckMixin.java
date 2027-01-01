package dev.aetheris.mc189.perf.mixin.modeldirectcheck;

import dev.aetheris.mc189.arc.ModelDirect;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42875126;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_42875126.class})
public abstract class ModelArmorStandModelDirectCheckMixin {
   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void aetheris$checkReturn(C_42232651 entity, float a, float b, float c, float d, float f, float scale, CallbackInfo ci) {
      ModelDirect.renderReturn();
   }
}
