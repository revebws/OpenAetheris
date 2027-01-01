package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class WorldStartMixin {
   @WrapOperation(
      method = {"launchIntegratedServer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/integrated/IntegratedServer;serverIsInRunLoop()Z"
      )}
   )
   private boolean aetheris$startedOrGone(C_29144146 server, Operation<Boolean> running) {
      return running.call(server) || server.m_22559215();
   }
}
