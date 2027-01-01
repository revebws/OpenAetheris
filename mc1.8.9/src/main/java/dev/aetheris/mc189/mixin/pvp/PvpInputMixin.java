package dev.aetheris.mc189.mixin.pvp;

import dev.aetheris.mc189.modules.PvpModules;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class PvpInputMixin {
   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/input/Mouse;getEventButton()I",
         remap = false
      )}
   )
   private void aetheris$mouseEvent(CallbackInfo ci) {
      PvpModules.onMouseEvent((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/input/Keyboard;getEventKey()I",
         remap = false
      )}
   )
   private void aetheris$keyEvent(CallbackInfo ci) {
      if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) {
         int key = Keyboard.getEventKey();
         PvpModules.onKeyPress((Minecraft)(Object)this, key == 0 ? 256 + Keyboard.getEventCharacter() : key);
      }
   }

   @Inject(
      method = {"clickMouse"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;attackEntity(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)V"
      )}
   )
   private void aetheris$attackDistance(CallbackInfo ci) {
      PvpModules.onAttack((Minecraft)(Object)this);
   }
}
