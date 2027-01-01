package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.screenshot.Screenshots;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import net.minecraft.unmapped.C_51413985;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_51413985.class})
public abstract class ScreenShotHelperMixin {
   @WrapOperation(
      method = {"saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;"},
      at = {@At(
         value = "INVOKE",
         target = "Ljavax/imageio/ImageIO;write(Ljava/awt/image/RenderedImage;Ljava/lang/String;Ljava/io/File;)Z"
      )}
   )
   private static boolean aetheris$writeLater(RenderedImage image, String format, File file, Operation<Boolean> original) throws IOException {
      return Screenshots.background && image instanceof BufferedImage buffered && "png".equals(format)
         ? Screenshots.writeAsync(buffered, file)
         : original.call(image, format, file);
   }
}
