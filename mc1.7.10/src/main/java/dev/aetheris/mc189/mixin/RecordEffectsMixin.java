package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.util.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class RecordEffectsMixin {
   @Inject(
      method = {"addBlockHitEffects"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordHit(int x, int y, int z, int side, CallbackInfo ci) {
      if (Recorder.isWriting()) {
         Recorder.localHit(new BlockPos(x, y, z), Game.side(side));
      }
   }
}
