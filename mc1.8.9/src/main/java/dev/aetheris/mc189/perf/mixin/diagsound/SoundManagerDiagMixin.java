package dev.aetheris.mc189.perf.mixin.diagsound;

import dev.aetheris.mc189.diag.SoundPlays;
import net.minecraft.unmapped.C_03111506;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import paulscode.sound.SoundSystem;

@Mixin({C_03111506.class})
public abstract class SoundManagerDiagMixin {
   @Redirect(
      method = {"updateAllSounds", "isSoundPlaying"},
      at = {@At(
         value = "INVOKE",
         target = "playing(Ljava/lang/String;)Z",
         remap = false
      )}
   )
   private boolean aetheris$playing(@Coerce SoundSystem system, String source) {
      long start = System.nanoTime();
      boolean playing = system.playing(source);
      SoundPlays.called(null, start);
      return playing;
   }
}
