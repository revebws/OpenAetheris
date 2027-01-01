package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_71252617.class})
public abstract class UserLogoTagMixin {
   @ModifyExpressionValue(
      method = {"renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/IChatComponent;getFormattedText()Ljava/lang/String;"
      )}
   )
   private String aetheris$logo(String text, @Local(argsOnly = true) C_74425583 entity) {
      return Features.USER_LOGO.tag(entity, text);
   }
}
