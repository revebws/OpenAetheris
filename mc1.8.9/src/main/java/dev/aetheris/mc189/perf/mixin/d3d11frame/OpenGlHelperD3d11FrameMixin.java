package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import net.minecraft.unmapped.C_16155876;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_16155876.class})
public abstract class OpenGlHelperD3d11FrameMixin {
   @Inject(
      method = {"useVbo"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11NoVbo(CallbackInfoReturnable<Boolean> cir) {
      if (ArcFrame.full()) {
         cir.setReturnValue(false);
      }
   }
}
