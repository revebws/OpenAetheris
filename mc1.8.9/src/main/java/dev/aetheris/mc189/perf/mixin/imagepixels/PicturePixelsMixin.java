package dev.aetheris.mc189.perf.mixin.imagepixels;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.boot.Pictures;
import java.awt.image.BufferedImage;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_88095733.class})
public abstract class PicturePixelsMixin {
   @WrapOperation(
      method = {"uploadTextureImageSubImpl", "readImageData"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/awt/image/BufferedImage;getRGB(IIII[III)[I",
         remap = false
      )}
   )
   private static int[] aetheris$pixels(BufferedImage image, int x, int y, int w, int h, int[] to, int at, int row, Operation<int[]> original) {
      if (!Pictures.argb(image, x, y, w, h, to, at, row)) {
         return original.call(image, x, y, w, h, to, at, row);
      } else {
         if (Pictures.CHECK) {
            Pictures.compare("imagepixels", new int[][]{original.call(image, x, y, w, h, to.clone(), at, row)}, new int[][]{to});
         }

         return to;
      }
   }
}
