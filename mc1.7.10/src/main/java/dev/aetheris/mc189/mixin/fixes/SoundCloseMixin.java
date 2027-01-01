package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.sound.GameSound;
import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_95503740;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_95503740.class})
public abstract class SoundCloseMixin {
   @Shadow
   @Final
   private C_03111506 f_90086216;

   @Inject(
      method = {"unloadSounds"},
      at = {@At("HEAD")}
   )
   private void aetheris$end(CallbackInfo ci) {
      ((GameSound.Manager)this.f_90086216).aetheris$close();
   }
}
