package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class RenderManagerJoinMixin {
   @Unique
   private static JoinTrace.Phase aetheris$phase(C_42232651 e) {
      if (e instanceof C_40996800) {
         return JoinTrace.Phase.PLAYERS;
      } else {
         return e instanceof C_32974152 ? JoinTrace.Phase.STANDS : JoinTrace.Phase.OTHER;
      }
   }

   @Inject(
      method = {"renderEntityStatic"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginEntity(C_42232651 e, float dt, boolean debug, CallbackInfoReturnable<Boolean> ci) {
      JoinTrace.begin(aetheris$phase(e));
   }

   @Inject(
      method = {"renderEntityStatic"},
      at = {@At("RETURN")}
   )
   private void aetheris$endEntity(C_42232651 e, float dt, boolean debug, CallbackInfoReturnable<Boolean> ci) {
      JoinTrace.end(aetheris$phase(e));
   }
}
