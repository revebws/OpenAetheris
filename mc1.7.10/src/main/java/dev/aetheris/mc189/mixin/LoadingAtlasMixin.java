package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.StartPicture;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_83717615.class})
public abstract class LoadingAtlasMixin {
   @Inject(
      method = {"loadTextureAtlas"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;loadSprite([Ljava/awt/image/BufferedImage;Lnet/minecraft/client/resources/data/AnimationMetadataSection;Z)V"
      )}
   )
   private void aetheris$step(C_52500310 manager, CallbackInfo ci) {
      StartPicture.step();
   }
}
