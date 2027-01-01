package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.InventoryPose;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_85589673;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_85589673.class})
public abstract class GuiInventoryAnimationsMixin {
   @WrapOperation(
      method = {"drawEntityOnScreen"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RenderManager;renderEntityWithPosYaw(Lnet/minecraft/entity/Entity;DDDFF)Z"
      )}
   )
   private static boolean aetheris$renderRelaxedPreview(
      C_32232284 renderer, C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, Operation<Boolean> original
   ) {
      AnimationsModule animations = AnimationsModule.active();
      return animations != null && animations.inventory.get() && entity instanceof C_23527099 player
         ? InventoryPose.render(player, () -> original.call(renderer, entity, x, y, z, yaw, partialTicks))
         : original.call(renderer, entity, x, y, z, yaw, partialTicks);
   }
}
