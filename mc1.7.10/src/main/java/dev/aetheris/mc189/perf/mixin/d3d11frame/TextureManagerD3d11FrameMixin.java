package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_82920792.class})
public abstract class TextureManagerD3d11FrameMixin {
   @Inject(
      method = {"tick"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameTextures(CallbackInfo ci) {
      if (ArcFrame.claimed && !TextureMirror.active) {
         ci.cancel();
      }
   }
}
