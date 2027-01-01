package dev.aetheris.mc189.perf.mixin.diagtick;

import dev.aetheris.mc189.diag.TickCost;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_64041439.class},
   priority = 1900
)
public abstract class WorldTickPartsMixin {
   @Shadow
   @Final
   public boolean f_50876584;
   @Unique
   private long aetheris$entitiesStart;
   @Unique
   private long aetheris$entityStart;

   @Inject(
      method = {"updateEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$entitiesCostStart(CallbackInfo ci) {
      if (this.f_50876584) {
         this.aetheris$entitiesStart = TickCost.begin();
      }
   }

   @Inject(
      method = {"updateEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$entitiesCostEnd(CallbackInfo ci) {
      if (this.f_50876584) {
         TickCost.end(TickCost.Item.ENTITIES, this.aetheris$entitiesStart);
      }
   }

   @Inject(
      method = {"updateEntityWithOptionalForce"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;onUpdate()V"
      )}
   )
   private void aetheris$entityCostStart(C_42232651 e, boolean force, CallbackInfo ci) {
      if (this.f_50876584) {
         TickCost.inEntity = true;
         this.aetheris$entityStart = TickCost.begin();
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
   private void aetheris$entityCostEnd(C_42232651 e, boolean force, CallbackInfo ci) {
      if (this.f_50876584) {
         TickCost.inEntity = false;
         if (e instanceof C_32974152) {
            TickCost.end(TickCost.Item.STANDS, this.aetheris$entityStart);
         } else if (e instanceof C_54810664) {
            TickCost.end(TickCost.Item.OTHER_PLAYERS, this.aetheris$entityStart);
         }
      }
   }
}
