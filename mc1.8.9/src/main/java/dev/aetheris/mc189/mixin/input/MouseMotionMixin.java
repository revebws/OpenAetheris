package dev.aetheris.mc189.mixin.input;

import dev.aetheris.mc189.input.RawMouse;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {Mouse.class},
   remap = false
)
public abstract class MouseMotionMixin {
   @Inject(
      method = {"getDX"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void aetheris$rawX(CallbackInfoReturnable<Integer> cir) {
      int lwjgl = cir.getReturnValueI();
      int x = RawMouse.x(lwjgl);
      if (x != lwjgl) {
         cir.setReturnValue(x);
      }
   }

   @Inject(
      method = {"getDY"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void aetheris$rawY(CallbackInfoReturnable<Integer> cir) {
      int lwjgl = cir.getReturnValueI();
      int y = RawMouse.y(lwjgl);
      if (y != lwjgl) {
         cir.setReturnValue(y);
      }
   }
}
