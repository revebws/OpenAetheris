package dev.aetheris.mc189.perf.mixin.soundlistener;

import dev.aetheris.mc189.perf.frame.SoundListener;
import net.minecraft.unmapped.C_03111506;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulscode.sound.SoundSystem;

@Mixin({C_03111506.class})
public abstract class SoundManagerSoundListenerMixin {
   @Redirect(
      method = {"setListener"},
      at = {@At(
         value = "INVOKE",
         target = "setListenerPosition(FFF)V",
         remap = false
      )}
   )
   private void aetheris$position(@Coerce SoundSystem system, float x, float y, float z) {
      SoundListener.position(system, x, y, z);
   }

   @Redirect(
      method = {"setListener"},
      at = {@At(
         value = "INVOKE",
         target = "setListenerOrientation(FFFFFF)V",
         remap = false
      )}
   )
   private void aetheris$orientation(@Coerce SoundSystem system, float lookX, float lookY, float lookZ, float upX, float upY, float upZ) {
      SoundListener.orientation(system, lookX, lookY, lookZ, upX, upY, upZ);
   }

   @Inject(
      method = {"unloadSoundSystem"},
      at = {@At("HEAD")}
   )
   private void aetheris$unload(CallbackInfo ci) {
      SoundListener.discard();
   }
}
