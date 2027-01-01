package dev.aetheris.mc189.mixin;

import dev.aetheris.net.ServerNumbers;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_53729405;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53729405.class})
public abstract class ParticleCountMixin {
   @Shadow
   private int f_34191560;

   @Inject(
      method = {"readPacketData"},
      at = {@At("TAIL")}
   )
   private void aetheris$count(C_04635774 buf, CallbackInfo ci) {
      this.f_34191560 = ServerNumbers.particles(this.f_34191560);
   }
}
