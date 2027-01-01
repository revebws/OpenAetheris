package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_03140863.class})
public abstract class ViewBobbingMixin {
   @Unique
   private float aetheris$bobbing = 1.0F;

   @WrapOperation(
      method = {"setupCameraTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;setupViewBobbing(F)V"
      )}
   )
   private void aetheris$camera(C_03140863 renderer, float partialTicks, Operation<Void> original) {
      this.aetheris$bob(renderer, partialTicks, Features.VIEW_BOBBING.camera() * Features.ZOOM.bobbing(), original);
   }

   @WrapOperation(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;setupViewBobbing(F)V"
      )}
   )
   private void aetheris$hand(C_03140863 renderer, float partialTicks, Operation<Void> original) {
      this.aetheris$bob(renderer, partialTicks, Features.VIEW_BOBBING.hand(), original);
   }

   @Unique
   private void aetheris$bob(C_03140863 renderer, float partialTicks, float part, Operation<Void> original) {
      if (!(part <= 0.0F)) {
         this.aetheris$bobbing = part;
         original.call(renderer, partialTicks);
         this.aetheris$bobbing = 1.0F;
      }
   }

   @ModifyArg(
      method = {"setupViewBobbing"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
         remap = false
      )},
      index = 0
   )
   private float aetheris$sideways(float x) {
      return x * this.aetheris$bobbing * Features.VIEW_BOBBING.sideways();
   }

   @ModifyArg(
      method = {"setupViewBobbing"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
         remap = false
      )},
      index = 1
   )
   private float aetheris$down(float y) {
      return y * this.aetheris$bobbing;
   }

   @ModifyArg(
      method = {"setupViewBobbing"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
         remap = false
      )},
      index = 0
   )
   private float aetheris$tilt(float angle, float x, float y, float z) {
      return angle * this.aetheris$bobbing * (z != 0.0F ? Features.VIEW_BOBBING.sideways() : 1.0F);
   }
}
