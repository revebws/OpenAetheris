package dev.aetheris.mc1710.perf.mixin.glerror;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftGlErrorMixin {
   private static final boolean AETHERIS_GLCHECK = Boolean.getBoolean("aetheris.glcheck");

   @Inject(
      method = {"checkGLError"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$skipGlErrorCheck(String message, CallbackInfo ci) {
      if (!AETHERIS_GLCHECK) {
         ci.cancel();
      }
   }
}
