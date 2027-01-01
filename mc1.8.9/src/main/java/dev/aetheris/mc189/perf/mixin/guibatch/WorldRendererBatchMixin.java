package dev.aetheris.mc189.perf.mixin.guibatch;

import dev.aetheris.mc189.perf.gui.GuiBatch;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_93396801.class})
public abstract class WorldRendererBatchMixin {
   @Inject(
      method = {"begin"},
      at = {@At("HEAD")}
   )
   private void aetheris$flushBatch(int glMode, C_26773790 format, CallbackInfo ci) {
      if ((Object)this == C_96603444.m_23865043().m_74061400()) {
         GuiBatch.beforeBegin();
      }
   }
}
