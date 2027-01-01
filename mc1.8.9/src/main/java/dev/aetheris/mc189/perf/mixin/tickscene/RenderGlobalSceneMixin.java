package dev.aetheris.mc189.perf.mixin.tickscene;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.arc.TickScene;
import java.util.List;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalSceneMixin {
   @Shadow
   private List<?> f_68578288;
   @Shadow
   private C_61390454 f_46495713;
   @Shadow
   private int f_61217664;

   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$sceneEnter(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      TickScene.enter(camera, partialTicks, this.f_68578288, this.f_46495713);
   }

   @WrapOperation(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/renderer/culling/ICamera;DDD)Z"
      )}
   )
   private boolean aetheris$sceneOwns(C_32232284 manager, C_42232651 entity, C_93187338 camera, double x, double y, double z, Operation<Boolean> original) {
      if (TickScene.owns(entity)) {
         if (TickScene.between(manager, entity, camera, x, y, z)) {
            this.f_61217664++;
         }

         return false;
      } else {
         return original.call(manager, entity, camera, x, y, z);
      }
   }
}
