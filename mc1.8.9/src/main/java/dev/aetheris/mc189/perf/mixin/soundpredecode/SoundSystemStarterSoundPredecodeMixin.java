package dev.aetheris.mc189.perf.mixin.soundpredecode;

import dev.aetheris.mc189.perf.frame.SoundPredecode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulscode.sound.SoundSystem;

@Mixin(
   targets = {"net.minecraft.client.audio.SoundManager$SoundSystemStarterThread"}
)
public abstract class SoundSystemStarterSoundPredecodeMixin {
   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void aetheris$created(CallbackInfo ci) {
      SoundPredecode.start((SoundSystem)(Object)this, SoundManagerUrlAccessor::aetheris$url);
   }
}
