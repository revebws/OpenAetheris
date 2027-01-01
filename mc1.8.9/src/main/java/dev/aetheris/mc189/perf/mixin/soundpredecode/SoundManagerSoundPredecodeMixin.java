package dev.aetheris.mc189.perf.mixin.soundpredecode;

import dev.aetheris.mc189.perf.frame.SoundPredecode;
import java.net.URL;
import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_53396390;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulscode.sound.SoundSystem;

@Mixin({C_03111506.class})
public abstract class SoundManagerSoundPredecodeMixin {
   @Redirect(
      method = {"playSound"},
      at = {@At(
         value = "INVOKE",
         target = "newSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V",
         remap = false
      )}
   )
   private void aetheris$newSource(
      @Coerce SoundSystem system,
      boolean priority,
      String source,
      URL url,
      String name,
      boolean loop,
      float x,
      float y,
      float z,
      int attenuation,
      float distance,
      C_53396390 sound
   ) {
      system.newSource(priority, source, url, name, loop, x, y, z, attenuation, distance);
      SoundPredecode.heard(sound.m_45862396().toString());
   }

   @Inject(
      method = {"unloadSoundSystem"},
      at = {@At("HEAD")}
   )
   private void aetheris$unload(CallbackInfo ci) {
      SoundPredecode.stop();
   }
}
