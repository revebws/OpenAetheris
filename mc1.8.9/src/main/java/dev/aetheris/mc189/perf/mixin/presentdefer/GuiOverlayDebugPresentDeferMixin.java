package dev.aetheris.mc189.perf.mixin.presentdefer;

import dev.aetheris.mc189.perf.present.PresentDefer;
import java.util.List;
import net.minecraft.unmapped.C_53551716;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_53551716.class})
public abstract class GuiOverlayDebugPresentDeferMixin {
   @Inject(
      method = {"call"},
      at = {@At("RETURN")}
   )
   private void aetheris$presentLine(CallbackInfoReturnable<List<String>> cir) {
      List<String> lines = cir.getReturnValue();
      if (lines != null) {
         lines.add(Math.min(2, lines.size()), PresentDefer.debugLine());
      }
   }
}
