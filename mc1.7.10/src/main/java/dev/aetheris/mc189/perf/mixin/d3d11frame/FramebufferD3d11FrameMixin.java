package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_06196994;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_06196994.class})
public abstract class FramebufferD3d11FrameMixin {
   @Inject(
      method = {"bindFramebuffer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameBind(boolean viewport, CallbackInfo ci) {
      if (ArcFrame.replaced) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"unbindFramebuffer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameUnbind(CallbackInfo ci) {
      if (ArcFrame.replaced) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"framebufferRender"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameBlit(int width, int height, CallbackInfo ci) {
      if (ArcFrame.full()) {
         GlStateManager.disableLighting();
         GlStateManager.disableDepth();
         GlStateManager.disableAlpha();
         GlStateManager.disableBlend();
         GlStateManager.enableColorMaterial();
         GlStateManager.enableTexture2D();
         GlStateManager.depthMask(true);
         GlStateManager.colorMask(true, true, true, true);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (ArcFrame.replaced) {
         ci.cancel();
      }
   }
}
