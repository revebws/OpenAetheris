package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class PlaceWhileMiningMixin {
   @Shadow
   private void m_61857590() {
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;clickMouse()V"
      )}
   )
   private void aetheris$attacks(CallbackInfo ci) {
      Features.PLACE_WHILE_MINING.attacks();
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/Minecraft;rightClickMouse()V"
      )}
   )
   private void aetheris$pressed(CallbackInfo ci) {
      Features.PLACE_WHILE_MINING.pressed();
   }

   @ModifyExpressionValue(
      method = {"rightClickMouse"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;getIsHittingBlock()Z"
      )}
   )
   private boolean aetheris$placeFirst(boolean mining) {
      return Features.PLACE_WHILE_MINING.refuses((Minecraft)(Object)this, mining);
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;sendClickBlockToController(Z)V"
      )}
   )
   private void aetheris$placeNow(CallbackInfo ci) {
      if (Features.PLACE_WHILE_MINING.due((Minecraft)(Object)this)) {
         this.m_61857590();
      }
   }

   @ModifyVariable(
      method = {"sendClickBlockToController"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private boolean aetheris$mines(boolean held) {
      return Features.PLACE_WHILE_MINING.mines((Minecraft)(Object)this, held);
   }
}
