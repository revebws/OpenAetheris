package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Replay;
import net.minecraft.unmapped.C_76792751;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_76792751.class})
public abstract class ReplayOptionsMixin {
   @Inject(
      method = {"saveOptions"},
      at = {@At("HEAD")}
   )
   private void aetheris$ownOptions(CallbackInfo ci) {
      Replay.savingOptions(true);
   }

   @Inject(
      method = {"saveOptions"},
      at = {@At("RETURN")}
   )
   private void aetheris$replayOptions(CallbackInfo ci) {
      Replay.savingOptions(false);
   }
}
