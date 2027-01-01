package dev.aetheris.mc1710.mixin;

import java.awt.image.BufferedImage;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({C_88095733.class})
abstract class TextureUploadSizeMixin {
   @ModifyConstant(
      method = {"uploadTextureImageSubImpl(Ljava/awt/image/BufferedImage;IIZZ)V"},
      constant = {@Constant(
         intValue = 4194304
      )}
   )
   private static int aetheris$uploadPixels(int limit, BufferedImage image, int x, int y, boolean blur, boolean clamp) {
      return (int)Math.min((long)limit, (long)image.getWidth() * image.getHeight());
   }
}
