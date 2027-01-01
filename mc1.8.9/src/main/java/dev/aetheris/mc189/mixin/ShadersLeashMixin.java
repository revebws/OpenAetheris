package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_69418014;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_69418014.class})
public abstract class ShadersLeashMixin {
   @Inject(
      method = {"renderLeash(Lnet/minecraft/entity/EntityLiving;DDDFF)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$leashBegin(C_21461336 entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      Shaders.leash(true);
   }

   @Inject(
      method = {"renderLeash(Lnet/minecraft/entity/EntityLiving;DDDFF)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$leashEnd(C_21461336 entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      Shaders.leash(false);
   }
}
