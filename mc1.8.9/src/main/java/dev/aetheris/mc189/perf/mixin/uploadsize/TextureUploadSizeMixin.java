package dev.aetheris.mc189.perf.mixin.uploadsize;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.awt.image.BufferedImage;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_88095733.class})
public abstract class TextureUploadSizeMixin {
   @ModifyExpressionValue(
      method = {"uploadTextureImageSubImpl"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=4194304"}
      )}
   )
   private static int aetheris$uploadPixels(int limit, BufferedImage image, int x, int y, boolean blur, boolean clamp) {
      return (int)Math.min((long)limit, (long)image.getWidth() * image.getHeight());
   }
}
