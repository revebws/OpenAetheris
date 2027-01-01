package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.render.WorldBlur;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class TeleportCutMixin {
   @Inject(
      method = {"handlePlayerPosLook"},
      at = {@At("RETURN")}
   )
   private void aetheris$teleported(C_24866764 packet, CallbackInfo ci) {
      WorldBlur.teleported(Minecraft.m_20213497());
   }
}
