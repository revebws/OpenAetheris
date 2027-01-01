package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_84615110.class})
public abstract class GlintAnimationsMixin {
   @Unique
   private boolean aetheris$itemSpace;
   @Unique
   private final int[] aetheris$quad = new int[28];

   @Inject(
      method = {"renderEffect"},
      at = {@At("HEAD")}
   )
   private void aetheris$glint(C_41102159 model, CallbackInfo ci) {
      AnimationsModule a = AnimationsModule.active();
      this.aetheris$itemSpace = a != null && a.glint.get() && !model.m_39719062();
   }

   @Inject(
      method = {"renderEffect"},
      at = {@At("RETURN")}
   )
   private void aetheris$endGlint(C_41102159 model, CallbackInfo ci) {
      this.aetheris$itemSpace = false;
   }

   @ModifyArg(
      method = {"renderEffect"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderModel(Lnet/minecraft/client/resources/model/IBakedModel;I)V"
      )},
      index = 1
   )
   private int aetheris$glintColor(int color) {
      AnimationsModule a = AnimationsModule.active();
      if (a != null && a.glint.get()) {
         int r = Math.round((color >> 16 & 0xFF) * 0.76F);
         int g = Math.round((color >> 8 & 0xFF) * 0.76F);
         int b = Math.round((color & 0xFF) * 0.76F);
         return color & 0xFF000000 | r << 16 | g << 8 | b;
      } else {
         return color;
      }
   }

   @ModifyExpressionValue(
      method = {"renderQuad"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/model/BakedQuad;getVertexData()[I"
      )}
   )
   private int[] aetheris$project(int[] src) {
      if (this.aetheris$itemSpace && src.length == this.aetheris$quad.length) {
         int[] out = this.aetheris$quad;
         System.arraycopy(src, 0, out, 0, src.length);

         for (int i = 0; i < out.length; i += 7) {
            out[i + 4] = Float.floatToRawIntBits(Float.intBitsToFloat(src[i]) / 64.0F);
            out[i + 5] = Float.floatToRawIntBits((1.0F - Float.intBitsToFloat(src[i + 1])) / 64.0F);
         }

         return out;
      } else {
         return src;
      }
   }
}
