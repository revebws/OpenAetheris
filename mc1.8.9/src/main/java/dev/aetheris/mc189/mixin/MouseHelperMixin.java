package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.input.RawMouse;
import net.minecraft.unmapped.C_49760106;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_49760106.class})
public abstract class MouseHelperMixin {
   @Inject(
      method = {"grabMouseCursor"},
      at = {@At("TAIL")}
   )
   private void aetheris$rawGrab(CallbackInfo ci) {
      RawMouse.grab();
   }

   @Inject(
      method = {"ungrabMouseCursor"},
      at = {@At("HEAD")}
   )
   private void aetheris$rawUngrab(CallbackInfo ci) {
      RawMouse.ungrab();
   }
}
