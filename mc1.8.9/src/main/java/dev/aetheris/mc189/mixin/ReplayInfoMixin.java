package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Replay;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_93577926.class})
public abstract class ReplayInfoMixin {
   @ModifyVariable(
      method = {"updateRenderInfo"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private static C_40996800 aetheris$replayEyes(C_40996800 player) {
      C_40996800 watched = Replay.watched();
      return watched == null ? player : watched;
   }
}
