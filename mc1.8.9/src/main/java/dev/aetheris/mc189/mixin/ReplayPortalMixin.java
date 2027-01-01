package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.unmapped.C_86127799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_86127799.class})
public abstract class ReplayPortalMixin {
   @WrapOperation(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityEndPortal;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;getSystemTime()J"
      )}
   )
   private long aetheris$replayTime(Operation<Long> original) {
      return Replay.active() ? ReplayClock.millis() : original.call();
   }
}
