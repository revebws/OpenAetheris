package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class ServerLinesMixin {
   @Inject(
      method = {"processChatMessage"},
      at = {@At("TAIL")}
   )
   private void aetheris$line(C_47185453 packet, CallbackInfo ci) {
      if (packet.m_02570234() != null && Features.KILL_EFFECT.isEnabled()) {
         Features.KILL_EFFECT.line(Minecraft.m_20213497(), C_49122968.m_43649046(packet.m_02570234().m_30058393()));
      }
   }
}
