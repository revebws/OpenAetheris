package dev.aetheris.mc189.perf.mixin.diagglsync;

import dev.aetheris.mc189.diag.GlSyncCount;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GL20.class},
   remap = false
)
public abstract class GL20SyncMixin {
   @Inject(
      method = {"glGetUniformLocation(ILjava/lang/CharSequence;)I", "glGetAttribLocation(ILjava/lang/CharSequence;)I", "glGetProgrami(II)I", "glGetShaderi(II)I"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncR(CallbackInfoReturnable<?> cir) {
      GlSyncCount.hit(cir.getId());
   }
}
