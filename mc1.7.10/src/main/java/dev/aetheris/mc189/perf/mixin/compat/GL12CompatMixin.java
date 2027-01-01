package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatHooks;
import dev.aetheris.mc189.compat.CompatRecorder;
import org.lwjgl.opengl.GL12;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GL12.class},
   remap = false
)
public abstract class GL12CompatMixin {
   @Inject(
      method = {"glDrawRangeElements(IIILjava/nio/ByteBuffer;)V", "glDrawRangeElements(IIILjava/nio/IntBuffer;)V", "glDrawRangeElements(IIILjava/nio/ShortBuffer;)V", "glDrawRangeElements(IIIIIJ)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$draw(CallbackInfo ci) {
      CompatRecorder.glDraw();
      CompatHooks.off(ci);
   }
}
