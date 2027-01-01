package dev.aetheris.mc189.perf.mixin.diagstand;

import dev.aetheris.mc189.diag.StandCount;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_64041439.class})
public abstract class WorldStandCountMixin {
   @Shadow
   @Final
   public boolean f_50876584;

   @Inject(
      method = {"updateEntityWithOptionalForce"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;onUpdate()V"
      )}
   )
   private void aetheris$standBefore(C_42232651 e, boolean force, CallbackInfo ci) {
      if (this.f_50876584 && e instanceof C_32974152 stand) {
         StandCount.before(stand);
      }
   }

   @Inject(
      method = {"updateEntityWithOptionalForce"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/entity/Entity;onUpdate()V"
      )}
   )
   private void aetheris$standAfter(C_42232651 e, boolean force, CallbackInfo ci) {
      if (this.f_50876584 && e instanceof C_32974152 stand) {
         StandCount.after(stand);
      }
   }
}
