package dev.aetheris.mc189.perf.mixin.diagsound;

import dev.aetheris.mc189.diag.SoundPlays;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paulscode.sound.CommandObject;
import paulscode.sound.Library;
import paulscode.sound.SoundSystem;
import paulscode.sound.Source;

@Mixin(
   value = {SoundSystem.class},
   remap = false
)
public abstract class SoundSystemDiagMixin {
   @Shadow
   protected Library soundLibrary;
   @Unique
   private long aetheris$from;

   @Inject(
      method = {"CommandQueue"},
      at = {@At("HEAD")}
   )
   private void aetheris$call(CommandObject command, CallbackInfoReturnable<Boolean> cir) {
      if (command != null && SoundPlays.onGameThread()) {
         this.aetheris$from = System.nanoTime();
      }
   }

   @Inject(
      method = {"CommandQueue"},
      at = {@At("RETURN")}
   )
   private void aetheris$called(CommandObject command, CallbackInfoReturnable<Boolean> cir) {
      if (command != null && SoundPlays.onGameThread()) {
         SoundPlays.called(command, this.aetheris$from);
      }
   }

   @Inject(
      method = {"CommandPlay"},
      at = {@At("RETURN")}
   )
   private void aetheris$started(String source, CallbackInfo ci) {
      Source s = this.soundLibrary == null ? null : this.soundLibrary.getSource(source);
      SoundPlays.started(source, s != null && s.playing());
   }
}
