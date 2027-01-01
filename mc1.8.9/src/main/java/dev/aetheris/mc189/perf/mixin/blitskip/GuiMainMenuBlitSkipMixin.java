package dev.aetheris.mc189.perf.mixin.blitskip;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.perf.present.PresentDefer;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_95462098;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_95462098.class})
public abstract class GuiMainMenuBlitSkipMixin {
   @Inject(
      method = {"drawPanorama"},
      at = {@At("HEAD")}
   )
   private void aetheris$clearedDepth(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      if (PresentDefer.frameDeferred() && C_16155876.m_16091954() && !PresentDefer.blitSkipAbOff && !CompatGl.glOff) {
         C_37925375.m_10221654(256);
      }
   }
}
