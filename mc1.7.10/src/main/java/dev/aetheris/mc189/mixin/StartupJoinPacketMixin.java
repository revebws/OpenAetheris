package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.startup.StartupTimeline;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class StartupJoinPacketMixin {
   @Inject(
      method = {"handleJoinGame"},
      at = {@At("HEAD")}
   )
   private void aetheris$joinPacket(CallbackInfo ci) {
      StartupTimeline.mark("joinPacket");
   }
}
