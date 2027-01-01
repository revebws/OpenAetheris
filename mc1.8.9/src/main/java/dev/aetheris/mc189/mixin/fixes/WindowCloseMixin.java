package dev.aetheris.mc189.mixin.fixes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
   targets = {"org.lwjgl.opengl.WindowsDisplay"},
   remap = false
)
public abstract class WindowCloseMixin {
   private static final int WM_CLOSE = 16;
   private static final int WM_QUIT = 18;

   @ModifyVariable(
      method = {"doHandleMessage"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private int aetheris$askToClose(int msg) {
      return msg == 16 ? 18 : msg;
   }
}
