package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_96603444.class})
public abstract class TessellatorArcEntityMixin {
   @Inject(
      method = {"draw"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcDraw(CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.immediateDraw();
         C_93396801 wr = ((C_96603444)(Object)this).m_74061400();
         wr.m_21091689();
         wr.m_69412163();
         ci.cancel();
      }
   }
}
