package dev.aetheris.mc189.mixin;

import dev.aetheris.net.ServerNumbers;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_04635774;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_04411667.class})
public abstract class ExplosionPushMixin {
   @Shadow
   private float f_01074667;
   @Shadow
   private float f_37183581;
   @Shadow
   private float f_58067149;

   @Inject(
      method = {"readPacketData"},
      at = {@At("TAIL")}
   )
   private void aetheris$push(C_04635774 buf, CallbackInfo ci) {
      this.f_01074667 = ServerNumbers.push(this.f_01074667);
      this.f_37183581 = ServerNumbers.push(this.f_37183581);
      this.f_58067149 = ServerNumbers.push(this.f_58067149);
   }
}
