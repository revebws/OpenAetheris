package dev.aetheris.mc189.perf.mixin.diagsection;

import dev.aetheris.mc189.diag.SectionCost;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_64041439.class},
   priority = 1900
)
public abstract class WorldSectionCostMixin {
   @Shadow
   @Final
   public boolean f_50876584;

   @Inject(
      method = {"setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"},
      at = {@At("HEAD")}
   )
   private void aetheris$placeStart(C_32594356 pos, C_15815210 state, int flags, CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         SectionCost.placeStart((C_64041439)(Object)this, pos, state);
      }
   }

   @Inject(
      method = {"setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"},
      at = {@At("RETURN")}
   )
   private void aetheris$placeEnd(C_32594356 pos, C_15815210 state, int flags, CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         SectionCost.placeEnd((C_64041439)(Object)this, pos, cir.getReturnValueZ());
      }
   }

   @Inject(
      method = {"notifyLightSet"},
      at = {@At("HEAD")}
   )
   private void aetheris$told(C_32594356 pos, CallbackInfo ci) {
      if (this.f_50876584) {
         SectionCost.told();
      }
   }
}
