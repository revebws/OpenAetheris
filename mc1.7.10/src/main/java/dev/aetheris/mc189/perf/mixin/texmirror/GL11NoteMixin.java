package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GL11.class},
   remap = false,
   priority = 500
)
public abstract class GL11NoteMixin {
   @Inject(
      method = {"glBindTexture"},
      at = {@At("HEAD")},
      remap = false
   )
   private static void aetheris$texMirrorBound(int target, int texture, CallbackInfo ci) {
      if (target == 3553) {
         TextureMirror.glBind(texture);
      }
   }
}
