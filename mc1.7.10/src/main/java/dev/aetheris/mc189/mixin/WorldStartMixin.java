package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc1710.ServerLife;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class WorldStartMixin {
   @Shadow
   private boolean f_17185879;

   @WrapOperation(
      method = {"launchIntegratedServer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/integrated/IntegratedServer;serverIsInRunLoop()Z"
      )}
   )
   private boolean aetheris$startedOrGone(C_29144146 server, Operation<Boolean> running) {
      return running.call(server) || ((ServerLife)server).aetheris$stopped() || this.f_17185879;
   }
}
