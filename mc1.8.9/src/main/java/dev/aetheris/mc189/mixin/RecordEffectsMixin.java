package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53395757;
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
   private void aetheris$recordHit(C_32594356 pos, C_28786548 side, CallbackInfo ci) {
      if (Recorder.isWriting()) {
         Recorder.localHit(pos, side);
      }
   }

   @Inject(
      method = {"emitParticleAtEntity"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordParticle(C_42232651 entity, C_53395757 type, CallbackInfo ci) {
      if (Recorder.isWriting()) {
         Recorder.localParticle(entity, type);
      }
   }
}
