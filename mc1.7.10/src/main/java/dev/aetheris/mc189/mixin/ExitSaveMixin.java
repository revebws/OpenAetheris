package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.world.ExitSave;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class ExitSaveMixin {
   @Shadow
   private C_29144146 f_54883745;
   @Shadow
   private boolean f_17185879;

   @Inject(
      method = {"startGame"},
      at = {@At("HEAD")}
   )
   private void aetheris$ready(CallbackInfo ci) {
      ExitSave.GAME.ready();
   }

   @Inject(
      method = {"freeMemory"},
      at = {@At(
         value = "FIELD",
         opcode = 179,
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/Minecraft;memoryReserve:[B"
      )}
   )
   private void aetheris$crash(CallbackInfo ci) {
      ExitSave.GAME.crash(true);
   }

   @Inject(
      method = {"freeMemory"},
      at = {@At("RETURN")}
   )
   private void aetheris$worldLeft(CallbackInfo ci) {
      ExitSave.GAME.crash(false);
   }

   @Inject(
      method = {"displayCrashReport", "shutdownMinecraftApplet"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/System;exit(I)V",
         remap = false
      )}
   )
   private void aetheris$save(CallbackInfo ci) {
      ExitSave.GAME.beforeExit((ExitSave.World)this.f_54883745, this.f_17185879);
   }

   @WrapOperation(
      method = {"stopIntegratedServer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/integrated/IntegratedServer;stopServer()V"
      )}
   )
   private static void aetheris$saveOnce(C_29144146 server, Operation<Void> original) {
      if (ExitSave.GAME.hookMaySave((ExitSave.World)server)) {
         original.call(server);
      }
   }
}
