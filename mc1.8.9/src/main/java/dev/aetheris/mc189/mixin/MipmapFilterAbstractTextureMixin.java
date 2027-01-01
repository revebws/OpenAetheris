package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.video.MipmapFilter;
import net.minecraft.unmapped.C_52359403;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_52359403.class})
public abstract class MipmapFilterAbstractTextureMixin {
   @Shadow
   protected int f_49682300;

   @ModifyExpressionValue(
      method = {"setBlurMipmapDirect"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=9986"}
      )}
   )
   private int aetheris$mipmapType(int vanilla) {
      return MipmapFilter.minFilter(vanilla);
   }

   @Inject(
      method = {"setBlurMipmapDirect"},
      at = {@At("TAIL")}
   )
   private void aetheris$anisotropy(boolean blur, boolean mipmap, CallbackInfo ci) {
      MipmapFilter.afterFilters(mipmap);
      MipmapFilter.count(this.f_49682300);
   }
}
