package dev.aetheris.mc189.perf.mixin.diaglight;

import dev.aetheris.mc189.diag.LightCost;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_92766678;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_64041439.class},
   priority = 1900
)
public abstract class WorldLightCostMixin {
   @Shadow
   @Final
   public boolean f_50876584;

   @Inject(
      method = {"setActivePlayerChunksAndCheckLight"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;checkLight(Lnet/minecraft/util/BlockPos;)Z"
      )}
   )
   private void aetheris$nearStart(CallbackInfo ci) {
      if (this.f_50876584) {
         LightCost.jobStart(0, (C_64041439)(Object)this, null);
      }
   }

   @Inject(
      method = {"setActivePlayerChunksAndCheckLight"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/world/World;checkLight(Lnet/minecraft/util/BlockPos;)Z"
      )}
   )
   private void aetheris$nearEnd(CallbackInfo ci) {
      if (this.f_50876584) {
         LightCost.jobEnd();
      }
   }

   @Inject(
      method = {"playMoodSoundAndCheckLight"},
      at = {@At("HEAD")}
   )
   private void aetheris$queueStart(int x, int z, C_14917579 chunk, CallbackInfo ci) {
      if (this.f_50876584) {
         LightCost.jobStart(1, (C_64041439)(Object)this, chunk);
      }
   }

   @Inject(
      method = {"playMoodSoundAndCheckLight"},
      at = {@At("RETURN")}
   )
   private void aetheris$queueEnd(int x, int z, C_14917579 chunk, CallbackInfo ci) {
      if (this.f_50876584) {
         LightCost.jobEnd();
      }
   }

   @Inject(
      method = {"checkLightFor"},
      at = {@At("HEAD")}
   )
   private void aetheris$searchStart(C_92766678 type, C_32594356 pos, CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         LightCost.searchStart((C_64041439)(Object)this, type, pos);
      }
   }

   @Inject(
      method = {"checkLightFor"},
      at = {@At("RETURN")}
   )
   private void aetheris$searchEnd(C_92766678 type, C_32594356 pos, CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         LightCost.searchEnd((C_64041439)(Object)this, type, cir.getReturnValueZ());
      }
   }

   @Inject(
      method = {"checkLightFor"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/world/World;getLightFor(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/BlockPos;)I"
      )}
   )
   private void aetheris$visitToRemove(CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         LightCost.visitToRemove((C_64041439)(Object)this);
      }
   }

   @Inject(
      method = {"checkLightFor"},
      at = {@At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lnet/minecraft/world/World;getLightFor(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/BlockPos;)I"
      )}
   )
   private void aetheris$visitToSpread(CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         LightCost.visitToSpread((C_64041439)(Object)this);
      }
   }

   @Redirect(
      method = {"checkLightFor"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;setLightFor(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/BlockPos;I)V"
      )}
   )
   private void aetheris$write(C_64041439 world, C_92766678 type, C_32594356 pos, int value) {
      if (this.f_50876584) {
         LightCost.write(world, type, pos);
      }

      world.m_35880932(type, pos, value);
   }
}
