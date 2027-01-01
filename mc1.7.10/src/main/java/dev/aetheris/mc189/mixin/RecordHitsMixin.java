package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.util.EnumParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_57778754.class})
public abstract class RecordHitsMixin {
   @Inject(
      method = {"onCriticalHit"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordCritical(C_42232651 target, CallbackInfo ci) {
      if (Recorder.isWriting()) {
         Recorder.localParticle(target, EnumParticleTypes.CRIT);
      }
   }

   @Inject(
      method = {"onEnchantmentCritical"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordMagic(C_42232651 target, CallbackInfo ci) {
      if (Recorder.isWriting()) {
         Recorder.localParticle(target, EnumParticleTypes.CRIT_MAGIC);
      }
   }
}
