package dev.aetheris.mc189.perf.mixin.diagstandins;

import dev.aetheris.mc189.fixes.Outside;
import dev.aetheris.mc189.uitest.StandIns;
import java.io.File;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Outside.class},
   remap = false
)
public abstract class OutsideStandInMixin implements StandIns.InPlace {
   @Inject(
      method = {"open"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$standIn(File dir, CallbackInfo ci) {
      StandIns.folder(dir);
      ci.cancel();
   }
}
