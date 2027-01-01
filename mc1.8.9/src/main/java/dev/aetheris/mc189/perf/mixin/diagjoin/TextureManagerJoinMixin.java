package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_82920792.class},
   priority = 900
)
public abstract class TextureManagerJoinMixin {
   @Inject(
      method = {"loadTexture"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginTexture(CallbackInfoReturnable<?> ci) {
      JoinTrace.begin(JoinTrace.Phase.TEXTURE);
   }

   @Inject(
      method = {"loadTexture"},
      at = {@At("RETURN")}
   )
   private void aetheris$endTexture(CallbackInfoReturnable<?> ci) {
      JoinTrace.end(JoinTrace.Phase.TEXTURE);
   }
}
