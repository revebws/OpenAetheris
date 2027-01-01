package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.MenuSwap;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftMenuSwapMixin {
   @Inject(
      method = {"displayGuiScreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$menuSwap(C_85740840 screen, CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      if (Replay.interceptScreen(mc, screen)) {
         ci.cancel();
      } else {
         C_85740840 swapped = MenuSwap.swap(mc, screen);
         if (swapped != screen) {
            mc.m_52715402(swapped);
            ci.cancel();
         }
      }
   }
}
