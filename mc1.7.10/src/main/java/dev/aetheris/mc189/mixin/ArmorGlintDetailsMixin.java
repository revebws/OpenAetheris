package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_71252617;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin({C_71252617.class})
public abstract class ArmorGlintDetailsMixin {
   private static final String COLOR = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V";

   @ModifyExpressionValue(
      method = {"renderF"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;bindTextureF(Lnet/minecraft/entity/EntityLivingBase;IF)I"
      )}
   )
   private int aetheris$glint(int layer) {
      AetherisCore core = AetherisCore.get();
      return layer > 0 && (layer & 15) == 15 && core != null && !core.modules.video.glint.get() ? layer & -16 | 1 : layer;
   }

   @ModifyArg(
      method = {"renderF"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         ordinal = 1,
         remap = false
      )},
      index = 0
   )
   private float aetheris$red(float vanilla) {
      return Features.CUSTOM_GLINT.armorChannel(0, vanilla);
   }

   @ModifyArg(
      method = {"renderF"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         ordinal = 1,
         remap = false
      )},
      index = 1
   )
   private float aetheris$green(float vanilla) {
      return Features.CUSTOM_GLINT.armorChannel(1, vanilla);
   }

   @ModifyArg(
      method = {"renderF"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         ordinal = 1,
         remap = false
      )},
      index = 2
   )
   private float aetheris$blue(float vanilla) {
      return Features.CUSTOM_GLINT.armorChannel(2, vanilla);
   }

   @ModifyArg(
      method = {"renderF"},
      slice = {@Slice(
         from = @At(
            value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
            ordinal = 1,
            remap = false
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
         ordinal = 0,
         remap = false
      )},
      index = 1
   )
   private float aetheris$scroll(float vanilla) {
      return Features.CUSTOM_GLINT.armorScroll(vanilla);
   }
}
