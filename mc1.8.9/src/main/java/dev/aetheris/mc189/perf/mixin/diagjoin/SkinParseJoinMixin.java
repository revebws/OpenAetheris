package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_68075090;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_68075090.class})
public abstract class SkinParseJoinMixin {
   @Inject(
      method = {"parseUserSkin"},
      at = {@At("HEAD")}
   )
   private void aetheris$enterParse(CallbackInfoReturnable<?> ci) {
      JoinTrace.begin(JoinTrace.Phase.SKINPARSE);
   }

   @Inject(
      method = {"parseUserSkin"},
      at = {@At("RETURN")}
   )
   private void aetheris$exitParse(CallbackInfoReturnable<?> ci) {
      JoinTrace.end(JoinTrace.Phase.SKINPARSE);
   }
}
