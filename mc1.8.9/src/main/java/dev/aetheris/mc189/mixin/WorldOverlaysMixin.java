package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class WorldOverlaysMixin {
   @Shadow
   @Final
   private Minecraft f_61271335;

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;renderWorldBorder(Lnet/minecraft/entity/Entity;F)V"
      )}
   )
   private void aetheris$worldOverlays(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      Features.CHUNK_BORDERS.render(this.f_61271335);
      Features.LIGHT_LEVELS.render(this.f_61271335);
      Features.WAYPOINTS.render(this.f_61271335);
   }
}
