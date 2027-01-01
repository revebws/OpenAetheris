package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.InventoryPose;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_82280655.class})
public abstract class ModelBipedAnimationsMixin extends C_36076665 {
   @Shadow
   public C_94760802 f_05228680;
   @Shadow
   public int f_91462512;
   @Shadow
   public boolean f_73607057;
   @Shadow
   public boolean f_60604394;

   @Inject(
      method = {"setRotationAngles"},
      at = {@At("HEAD")}
   )
   private void aetheris$preview(float limbSwing, float amount, float age, float yaw, float pitch, float scale, C_42232651 entity, CallbackInfo ci) {
      if (InventoryPose.active(entity)) {
         this.f_60604394 = false;
         this.f_73607057 = false;
         if (this.f_91462512 == 3) {
            this.f_91462512 = 1;
         }
      }
   }

   @Inject(
      method = {"setRotationAngles"},
      at = {@At("TAIL")}
   )
   private void aetheris$blockingArm(
      float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch, float scale, C_42232651 entity, CallbackInfo ci
   ) {
      if (this.f_91462512 == 3 && entity instanceof C_23527099) {
         AnimationsModule animations = AnimationsModule.active();
         if (animations != null && animations.blockPose.get()) {
            this.f_05228680.f_79014262 += (float) (Math.PI / 6);
         }
      }
   }
}
