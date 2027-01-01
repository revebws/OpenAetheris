package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.video.TextureAnimations;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_83717615.class})
public abstract class TextureAnimationsMixin {
   @WrapWithCondition(
      method = {"updateAnimations"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;updateAnimation()V"
      )}
   )
   private boolean aetheris$animate(C_74688326 sprite) {
      return TextureAnimations.animate(sprite);
   }
}
