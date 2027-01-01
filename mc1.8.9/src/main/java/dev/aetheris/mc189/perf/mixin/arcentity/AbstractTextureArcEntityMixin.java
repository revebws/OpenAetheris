package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_52359403;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_52359403.class})
public abstract class AbstractTextureArcEntityMixin {
   @Shadow
   public abstract int m_94041999();

   @Inject(
      method = {"setBlurMipmap"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcBlurMipmap(boolean blur, boolean mipmap, CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.blurMipmap(this.m_94041999(), blur, mipmap);
         ci.cancel();
      }
   }

   @Inject(
      method = {"restoreLastBlurMipmap"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcRestoreBlurMipmap(CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.restoreBlurMipmap();
         ci.cancel();
      }
   }
}
