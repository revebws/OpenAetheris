package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererJoinMixin {
   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;updateChunks(J)V"
      )}
   )
   private void aetheris$beginRebuild(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.REBUILD);
   }

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;updateChunks(J)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$endRebuild(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.REBUILD);
   }
}
