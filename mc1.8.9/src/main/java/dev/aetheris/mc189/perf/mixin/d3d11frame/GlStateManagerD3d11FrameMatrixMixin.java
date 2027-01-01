package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.perf.GlDirect;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerD3d11FrameMatrixMixin {
   @Inject(
      method = {"pushMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FramePush(CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         if (ArcFrame.replaced) {
            if (EntityCapture.MAIN.capturing) {
               EntityCapture.MAIN.push();
            }

            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"popMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FramePop(CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         if (ArcFrame.replaced) {
            if (EntityCapture.MAIN.capturing) {
               EntityCapture.MAIN.pop();
            }

            ci.cancel();
         }
      }
   }
}
