package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.video.MipmapFilter;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88095733.class})
public abstract class MipmapFilterTextureUtilMixin {
   @ModifyExpressionValue(
      method = {"setTextureBlurMipmap"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=9986"}
      )}
   )
   private static int aetheris$mipmapType(int vanilla) {
      return MipmapFilter.minFilter(vanilla);
   }

   @Inject(
      method = {"setTextureBlurMipmap"},
      at = {@At("TAIL")}
   )
   private static void aetheris$anisotropy(boolean blur, boolean mipmap, CallbackInfo ci) {
      MipmapFilter.afterFilters(mipmap);
   }
}
