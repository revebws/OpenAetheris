package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_32232284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_32232284.class})
public abstract class RenderManagerPlayerAnimationsMixin {
   @ModifyExpressionValue(
      method = {"getEntityRenderObject"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getSkinType()Ljava/lang/String;"
      )}
   )
   private String aetheris$useWidePlayerModel(String skinType) {
      AnimationsModule animations = AnimationsModule.active();
      return animations != null && animations.wideArms.get() && "slim".equals(skinType) ? "default" : skinType;
   }
}
