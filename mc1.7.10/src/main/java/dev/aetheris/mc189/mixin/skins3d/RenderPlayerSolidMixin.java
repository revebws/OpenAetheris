package dev.aetheris.mc189.mixin.skins3d;

import dev.aetheris.mc189.features.Skins3D;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_82280655;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_34859172.class})
public abstract class RenderPlayerSolidMixin {
   private static final String AETHERIS$PLAYER = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V";
   @Shadow
   private C_82280655 f_91533630;

   @Inject(
      method = {"doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$solid(C_23527099 player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      Skins3D.begin(this.f_91533630, player);
   }

   @Inject(
      method = {"doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$flat(C_23527099 player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      Skins3D.end();
   }
}
