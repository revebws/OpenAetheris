package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_53396390;
import net.minecraft.unmapped.C_86074376;
import net.minecraft.unmapped.C_95503740;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03111506.class})
public abstract class RecordSoundMixin {
   @WrapOperation(
      method = {"playSound"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/audio/SoundEventAccessorComposite;cloneEntry()Lnet/minecraft/client/audio/SoundPoolEntry;"
      )}
   )
   private C_13152511 aetheris$recordSound(C_86074376 event, Operation<C_13152511> original, C_53396390 sound) {
      C_13152511 entry = original.call(event);
      if (Recorder.isWriting() && entry != null && entry != C_95503740.f_53708995) {
         SoundManagerAccessor self = (SoundManagerAccessor)this;
         Recorder.sound(sound, entry, self.aetheris$volume(sound, entry, event.m_23232241()), self.aetheris$pitch(sound, entry));
      }

      return entry;
   }
}
