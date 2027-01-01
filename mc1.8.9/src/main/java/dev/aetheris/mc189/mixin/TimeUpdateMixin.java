package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.worldhud.TpsHud;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23459903;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class TimeUpdateMixin {
   @Inject(
      method = {"handleTimeUpdate"},
      at = {@At("TAIL")}
   )
   private void aetheris$time(C_23459903 packet, CallbackInfo ci) {
      TpsHud.received(Minecraft.m_20213497().f_26407825, packet.m_34960538());
   }
}
