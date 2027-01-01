package dev.aetheris.mc189.perf.mixin.packlist;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.perf.packs.PackList;
import java.awt.image.BufferedImage;
import java.io.File;
import net.minecraft.unmapped.C_02398648.C_53553981;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_53553981.class})
public abstract class PackEntryMixin {
   @Shadow
   @Final
   private File f_17750045;

   @WrapMethod(
      method = {"equals"}
   )
   private boolean aetheris$sameFile(Object other, Operation<Boolean> original) {
      if (PackList.on() && other instanceof C_53553981) {
         File file = ((PackEntryMixin)other).f_17750045;
         if (!file.getName().equals(this.f_17750045.getName())) {
            return false;
         }

         if (file.getPath().equals(this.f_17750045.getPath())) {
            return true;
         }
      }

      return original.call(other);
   }

   @ModifyExpressionValue(
      method = {"updateResourcePack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/IResourcePack;getPackImage()Ljava/awt/image/BufferedImage;"
      )}
   )
   private BufferedImage aetheris$icon(BufferedImage icon) {
      return PackList.small(icon);
   }
}
