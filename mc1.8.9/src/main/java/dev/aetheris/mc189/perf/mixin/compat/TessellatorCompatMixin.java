package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_96603444.class})
public abstract class TessellatorCompatMixin {
   @Inject(
      method = {"draw"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$compatDraw(CallbackInfo ci) {
      if (CompatRecorder.tessellator(((C_96603444)(Object)this).m_74061400())) {
         ci.cancel();
      }
   }
}
