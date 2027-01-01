package dev.aetheris.mc189.perf.mixin.diagtick;

import dev.aetheris.mc189.diag.TickCost;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_42232651.class},
   priority = 1900
)
public abstract class EntityTickPartsMixin {
   @Shadow
   public C_64041439 f_94306729;
   @Unique
   private static long aetheris$blocksStart;

   @Unique
   private boolean aetheris$counted() {
      return TickCost.ENTITY_PARTS && this.f_94306729 != null && this.f_94306729.f_50876584 && TickCost.inEntity && (Object)this instanceof C_74425583;
   }

   @Inject(
      method = {"handleWaterMovement", "isInLava", "isEntityInsideOpaqueBlock", "isInsideOfMaterial"},
      at = {@At("HEAD")}
   )
   private void aetheris$blocksCostStart(CallbackInfoReturnable<Boolean> cir) {
      if (this.aetheris$counted()) {
         aetheris$blocksStart = TickCost.begin();
      }
   }

   @Inject(
      method = {"handleWaterMovement", "isInLava", "isEntityInsideOpaqueBlock", "isInsideOfMaterial"},
      at = {@At("RETURN")}
   )
   private void aetheris$blocksCostEnd(CallbackInfoReturnable<Boolean> cir) {
      if (this.aetheris$counted()) {
         TickCost.end(TickCost.Item.LIVING_BLOCKS, aetheris$blocksStart);
      }
   }
}
