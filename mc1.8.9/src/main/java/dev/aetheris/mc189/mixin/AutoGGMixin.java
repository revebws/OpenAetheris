package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class AutoGGMixin {
   @Inject(
      method = {"handleChat"},
      at = {@At("TAIL")}
   )
   private void aetheris$autoGG(C_47185453 packet, CallbackInfo ci) {
      if (packet.m_75486485() != 2 && packet.m_02570234() != null && Features.AUTO_GG.isEnabled()) {
         Features.AUTO_GG.onChat(Minecraft.m_20213497(), packet.m_02570234().m_30058393());
      }

      if (packet.m_75486485() != 2 && packet.m_02570234() != null && Features.GAME_STATS.isEnabled()) {
         Features.GAME_STATS.onChat(packet.m_02570234().m_30058393());
      }
   }
}
