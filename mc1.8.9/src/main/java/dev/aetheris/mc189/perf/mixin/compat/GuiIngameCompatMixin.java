package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameCompatMixin {
   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("HEAD")}
   )
   private void aetheris$compatEnter(float partialTicks, CallbackInfo ci) {
      CompatRecorder.push(1);
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("RETURN")}
   )
   private void aetheris$compatLeave(float partialTicks, CallbackInfo ci) {
      CompatRecorder.pop();
   }
}
