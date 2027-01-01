package dev.aetheris.mc189.perf.mixin.texname;

import dev.aetheris.mc189.arc.CaptureFast;
import net.minecraft.unmapped.C_52359403;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_52359403.class})
public abstract class AbstractTextureTexNameMixin {
   @Inject(
      method = {"deleteGlTexture"},
      at = {@At("HEAD")}
   )
   private void aetheris$forgetTexNames(CallbackInfo ci) {
      CaptureFast.forgetNames();
   }
}
