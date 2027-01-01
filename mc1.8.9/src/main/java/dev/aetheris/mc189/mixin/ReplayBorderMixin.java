package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.unmapped.C_28680650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_28680650.class})
public abstract class ReplayBorderMixin {
   @WrapOperation(
      method = {"getDiameter", "getTimeUntilTarget", "setTransition(D)V", "setTransition(DDJ)V"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/System;currentTimeMillis()J"
      )}
   )
   private long aetheris$replayTime(Operation<Long> original) {
      return Replay.active() ? ReplayClock.millis() : original.call();
   }
}
