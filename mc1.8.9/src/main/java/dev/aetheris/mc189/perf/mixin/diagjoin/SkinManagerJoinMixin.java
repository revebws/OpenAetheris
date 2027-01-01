package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_30227151;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_30227151.class},
   priority = 900
)
public abstract class SkinManagerJoinMixin {
   @Inject(
      method = {"loadSkin"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginSkin(CallbackInfoReturnable<?> ci) {
      JoinTrace.begin(JoinTrace.Phase.SKIN);
   }

   @Inject(
      method = {"loadSkin"},
      at = {@At("RETURN")}
   )
   private void aetheris$endSkin(CallbackInfoReturnable<?> ci) {
      JoinTrace.end(JoinTrace.Phase.SKIN);
   }
}
