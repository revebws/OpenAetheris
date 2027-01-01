package dev.aetheris.mc189.perf.mixin.hudglyphs;

import dev.aetheris.mc189.perf.font.LabelStream;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameHudGlyphsMixin {
   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("HEAD")}
   )
   private void aetheris$hudMeshBudget(float partialTicks, CallbackInfo ci) {
      LabelStream.beginBatch();
   }
}
