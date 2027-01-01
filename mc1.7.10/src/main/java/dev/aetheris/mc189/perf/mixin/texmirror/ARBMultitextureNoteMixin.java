package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import org.lwjgl.opengl.ARBMultitexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ARBMultitexture.class},
   remap = false,
   priority = 500
)
public abstract class ARBMultitextureNoteMixin {
   @Inject(
      method = {"glActiveTextureARB"},
      at = {@At("HEAD")},
      remap = false
   )
   private static void aetheris$texMirrorUnit(int texture, CallbackInfo ci) {
      TextureMirror.glUnit(texture);
   }
}
