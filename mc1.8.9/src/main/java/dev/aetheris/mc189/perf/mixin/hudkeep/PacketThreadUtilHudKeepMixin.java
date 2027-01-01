package dev.aetheris.mc189.perf.mixin.hudkeep;

import dev.aetheris.mc189.perf.gui.HudKeep;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05113611;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_64074579;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_64074579.class})
public abstract class PacketThreadUtilHudKeepMixin {
   @Inject(
      method = {"checkThreadAndEnqueue"},
      at = {@At("RETURN")}
   )
   private static void aetheris$handled(C_03562565<?> packet, C_10918870 handler, C_05113611 listener, CallbackInfo ci) {
      if (listener instanceof Minecraft mc) {
         HudKeep.packet(packet, mc);
      }
   }
}
