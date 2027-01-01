package dev.aetheris.mc189.perf.mixin.guibatch;

import dev.aetheris.mc189.perf.gui.GuiBatch;
import net.minecraft.unmapped.C_29058632;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_29058632.class})
public abstract class GuiTexturedRectMixin {
   @Shadow
   protected float f_02657644;

   @Inject(
      method = {"drawTexturedModalRect(IIIIII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$batchRect(int x, int y, int textureX, int textureY, int width, int height, CallbackInfo ci) {
      if (GuiBatch.quad(x, y, textureX, textureY, width, height, this.f_02657644)) {
         ci.cancel();
      }
   }
}
