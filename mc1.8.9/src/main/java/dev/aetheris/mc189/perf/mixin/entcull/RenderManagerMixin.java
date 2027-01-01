package dev.aetheris.mc189.perf.mixin.entcull;

import dev.aetheris.mc189.perf.cull.CullFlag;
import dev.aetheris.mc189.perf.cull.CullHooks;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class RenderManagerMixin {
   @Inject(
      method = {"shouldRender"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$cullOccluded(C_42232651 entity, C_93187338 camera, double camX, double camY, double camZ, CallbackInfoReturnable<Boolean> cir) {
      if (EntityCuller.active && ((CullFlag)entity).aetheris$isOccluded()) {
         C_53593123<C_42232651> render = ((C_32232284)(Object)this).m_12262986(entity);
         if (render != null && ((RenderInvoker)render).aetheris$canRenderName(entity)) {
            CullHooks.nameOnlyTarget = entity;
         } else {
            cir.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"doRenderEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$renderLabelOnly(
      C_42232651 entity, double x, double y, double z, float entityYaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      if (entity == CullHooks.nameOnlyTarget && !Shaders.shadowDrawing()) {
         CullHooks.nameOnlyTarget = null;
         if (EntityCuller.active && ((CullFlag)entity).aetheris$isOccluded()) {
            C_53593123<C_42232651> render = ((C_32232284)(Object)this).m_12262986(entity);
            if (render != null) {
               ((RenderInvoker)render).aetheris$renderName(entity, x, y, z);
            }

            cir.setReturnValue(true);
         }
      }
   }
}
