package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_37925375;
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
         C_37925375.m_04437956();
         C_37925375.m_21251773();
         C_37925375.m_34926523();
         C_37925375.m_72824863();
         C_37925375.m_60522809();
         C_37925375.m_33736929();
         C_37925375.m_94091499(true);
         C_37925375.m_61633217(true, true, true, true);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (ArcFrame.replaced) {
         ci.cancel();
      }
   }
}
