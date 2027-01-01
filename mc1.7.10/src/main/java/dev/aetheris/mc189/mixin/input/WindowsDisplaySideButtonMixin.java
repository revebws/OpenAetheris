package dev.aetheris.mc189.mixin.input;

import java.awt.Canvas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"org.lwjgl.opengl.WindowsDisplay"},
   remap = false
)
public abstract class WindowsDisplaySideButtonMixin {
   private static final int WM_XBUTTONDOWN = 523;
   private static final int XBUTTON1 = 1;
   @Shadow
   private Canvas parent;

   @Shadow
   private void handleMouseButton(int button, int state, long millis) {
      throw new AssertionError();
   }

   @Inject(
      method = {"doHandleMessage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$sideButtonDown(long hwnd, int msg, long wParam, long lParam, long millis, CallbackInfoReturnable<Long> cir) {
      if (msg == 523 && this.parent == null) {
         this.handleMouseButton((wParam >>> 16 & 65535L) == 1L ? 3 : 4, 1, millis);
         cir.setReturnValue(1L);
      }
   }
}
