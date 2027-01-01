package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Replay;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_53396390;
import net.minecraft.unmapped.C_95503740;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_95503740.class})
public abstract class ReplaySoundMixin {
   @ModifyVariable(
      method = {"setListener"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private C_40996800 aetheris$replayEars(C_40996800 player) {
      C_40996800 watched = Replay.watched();
      return watched == null ? player : watched;
   }

   @Inject(
      method = {"playSound"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$replayMute(C_53396390 sound, CallbackInfo ci) {
      if (Replay.muteSound(sound)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"playDelayedSound"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$replayMuteDelayed(C_53396390 sound, int delay, CallbackInfo ci) {
      if (Replay.muteSound(sound)) {
         ci.cancel();
      }
   }
}
