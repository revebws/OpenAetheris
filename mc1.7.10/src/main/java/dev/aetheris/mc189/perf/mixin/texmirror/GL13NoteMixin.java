package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import org.lwjgl.opengl.GL13;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GL13.class},
   remap = false,
   priority = 500
)
public abstract class GL13NoteMixin {
   @Inject(
      method = {"glActiveTexture"},
      at = {@At("HEAD")},
      remap = false
   )
   private static void aetheris$texMirrorUnit(int texture, CallbackInfo ci) {
      TextureMirror.glUnit(texture);
   }
}
