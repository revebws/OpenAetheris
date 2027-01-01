package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_84615110.class})
public abstract class CustomGlintMixin {
   private static final String DROPPED = "renderF(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/client/render/texture/Sprite;IFFFF)V";

   @WrapOperation(
      method = {"renderItemAndEffectIntoGUI"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      )}
   )
   private void aetheris$glintColor(float r, float g, float b, float a, Operation<Void> original) {
      int color = Features.CUSTOM_GLINT.itemColor(0);
      if (color == 0) {
         original.call(r, g, b, a);
      } else {
         original.call((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, a);
      }
   }

   @WrapOperation(
      method = {"renderF(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/client/render/texture/Sprite;IFFFF)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      )}
   )
   private void aetheris$droppedColor(float r, float g, float b, float a, Operation<Void> original) {
      original.call(Features.CUSTOM_GLINT.armorChannel(0, r), Features.CUSTOM_GLINT.armorChannel(1, g), Features.CUSTOM_GLINT.armorChannel(2, b), a);
   }

   @ModifyExpressionValue(
      method = {"renderEffect", "renderF(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/client/render/texture/Sprite;IFFFF)V"},
      expect = 3,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;getSystemTime()J"
      )}
   )
   private long aetheris$glintTime(long time) {
      return Features.CUSTOM_GLINT.clock(time);
   }
}
