package dev.aetheris.mc189.perf.mixin.shadowfast;

import dev.aetheris.mc189.perf.shadow.ShadowFast;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53593123.class})
public abstract class RenderShadowFastMixin {
   @Shadow
   @Final
   protected C_32232284 f_93698334;

   @Inject(
      method = {"renderShadow"},
      at = {@At("HEAD")}
   )
   private void aetheris$shadowBegin(C_42232651 entity, double x, double y, double z, float alpha, float partialTicks, CallbackInfo ci) {
      ShadowFast.begin(entity);
   }

   @Inject(
      method = {"renderShadow"},
      at = {@At("RETURN")}
   )
   private void aetheris$shadowEnd(C_42232651 entity, double x, double y, double z, float alpha, float partialTicks, CallbackInfo ci) {
      ShadowFast.end();
   }

   @Redirect(
      method = {"renderShadow"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/BlockPos;)Lnet/minecraft/block/state/IBlockState;"
      )}
   )
   private C_15815210 aetheris$shadowBelow(C_64041439 world, C_32594356 down) {
      return ShadowFast.below(world, down);
   }

   @Redirect(
      method = {"renderShadow"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getLightFromNeighbors(Lnet/minecraft/util/BlockPos;)I"
      )}
   )
   private int aetheris$shadowLight(C_64041439 world, C_32594356 pos) {
      return ShadowFast.light(world, pos);
   }

   @Inject(
      method = {"renderShadowBlock"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$shadowBlock(
      C_81592558 block, double x, double y, double z, C_32594356 pos, float alpha, float size, double dx, double dy, double dz, CallbackInfo ci
   ) {
      if (ShadowFast.block(this.f_93698334.f_66534697, block, x, y, z, pos, alpha, size, dx, dy, dz)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderShadowBlock"},
      at = {@At("RETURN")}
   )
   private void aetheris$shadowBlockCheck(
      C_81592558 block, double x, double y, double z, C_32594356 pos, float alpha, float size, double dx, double dy, double dz, CallbackInfo ci
   ) {
      if (ShadowFast.CHECK) {
         ShadowFast.verify();
      }
   }
}
