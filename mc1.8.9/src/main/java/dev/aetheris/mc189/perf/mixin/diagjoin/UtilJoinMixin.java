package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_11429682;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_11429682.class},
   priority = 900
)
public abstract class UtilJoinMixin {
   @Inject(
      method = {"runTask"},
      at = {@At("HEAD")}
   )
   private static void aetheris$beginTask(CallbackInfoReturnable<?> ci) {
      JoinTrace.begin(JoinTrace.Phase.TASK);
   }

   @Inject(
      method = {"runTask"},
      at = {@At("RETURN")}
   )
   private static void aetheris$endTask(CallbackInfoReturnable<?> ci) {
      JoinTrace.end(JoinTrace.Phase.TASK);
   }
}
