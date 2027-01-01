package dev.aetheris.mc189.mixin.skins3d;

import dev.aetheris.mc189.features.Skins3D;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_34859172;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_34859172.class})
public abstract class RenderPlayerSolidMixin {
   @Shadow
   public abstract C_06682593 m_01101980();

   @Inject(
      method = {"doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$solid(C_23527099 player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      Skins3D.begin(this.m_01101980(), player);
   }

   @Inject(
      method = {"doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$flat(C_23527099 player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      Skins3D.end();
   }

   @Inject(
      method = {"renderRightArm", "renderLeftArm"},
      at = {@At("HEAD")}
   )
   private void aetheris$solidArm(C_23527099 player, CallbackInfo ci) {
      Skins3D.beginArm(this.m_01101980(), player);
   }

   @Inject(
      method = {"renderRightArm", "renderLeftArm"},
      at = {@At("RETURN")}
   )
   private void aetheris$flatArm(C_23527099 player, CallbackInfo ci) {
      Skins3D.end();
   }
}
