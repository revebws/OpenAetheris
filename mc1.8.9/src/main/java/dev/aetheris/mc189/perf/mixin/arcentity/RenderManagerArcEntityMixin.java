package dev.aetheris.mc189.perf.mixin.arcentity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.arc.ArcEntityBridge;
import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class RenderManagerArcEntityMixin {
   @Inject(
      method = {"doRenderEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcNested(
      C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.abort("entity rendered by a layer");
         cir.setReturnValue(true);
      }
   }

   @Redirect(
      method = {"doRenderEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/Render;doRender(Lnet/minecraft/entity/Entity;DDDFF)V"
      )}
   )
   private void aetheris$arcRender(C_53593123<?> render, C_42232651 entity, double x, double y, double z, float yaw, float partialTicks) {
      ArcEntityBridge.doRender((C_53593123<C_42232651>)render, entity, x, y, z, yaw, partialTicks);
   }

   @Redirect(
      method = {"doRenderEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/Render;doRenderShadowAndFire(Lnet/minecraft/entity/Entity;DDDFF)V"
      )}
   )
   private void aetheris$arcShadow(C_53593123<?> render, C_42232651 entity, double x, double y, double z, float yaw, float partialTicks) {
      ArcEntityBridge.shadowAndFire((C_53593123<C_42232651>)render, entity, x, y, z, yaw, partialTicks);
   }

   @WrapOperation(
      method = {"doRenderEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RenderManager;renderDebugBoundingBox(Lnet/minecraft/entity/Entity;DDDFF)V"
      )}
   )
   private void aetheris$arcBox(C_32232284 manager, C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, Operation<Void> box) {
      if (!ArcEntityBridge.boxAfter(() -> box.call(manager, entity, x, y, z, yaw, partialTicks))) {
         box.call(manager, entity, x, y, z, yaw, partialTicks);
      }
   }
}
