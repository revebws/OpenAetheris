package dev.aetheris.mc189.perf.mixin.diagglsync;

import dev.aetheris.mc189.diag.GlSyncCount;
import org.lwjgl.opengl.GL33;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GL33.class},
   remap = false
)
public abstract class GL33SyncMixin {
   @Inject(
      method = {"glGetQueryObject(IILjava/nio/LongBuffer;)V", "glGetQueryObjectu(IILjava/nio/LongBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncV(CallbackInfo ci) {
      GlSyncCount.hit(ci.getId());
   }

   @Inject(
      method = {"glGetQueryObjecti64(II)J", "glGetQueryObjectui64(II)J"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncR(CallbackInfoReturnable<?> cir) {
      GlSyncCount.hit(cir.getId());
   }
}
