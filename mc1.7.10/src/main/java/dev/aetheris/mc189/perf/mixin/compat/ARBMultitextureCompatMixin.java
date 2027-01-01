package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatHooks;
import org.lwjgl.opengl.ARBMultitexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ARBMultitexture.class},
   remap = false
)
public abstract class ARBMultitextureCompatMixin {
   @Inject(
      method = {"glActiveTextureARB(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$activeTexture(int unit, CallbackInfo ci) {
      CompatGl.activeTexture(unit);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glMultiTexCoord2fARB(IFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$multiTexCoord(int target, float s, float t, CallbackInfo ci) {
      CompatGl.texCoord(target - 33984, s, t);
      CompatHooks.off(ci);
   }
}
