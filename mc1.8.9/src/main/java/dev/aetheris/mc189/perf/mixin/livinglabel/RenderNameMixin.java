package dev.aetheris.mc189.perf.mixin.livinglabel;

import dev.aetheris.mc189.perf.text.LivingLabel;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {C_71252617.class},
   priority = 900
)
public abstract class RenderNameMixin {
   @Redirect(
      method = {"renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V"},
      require = 0,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/EntityLivingBase;getDisplayName()Lnet/minecraft/util/IChatComponent;"
      )}
   )
   private C_95231345 aetheris$label(C_74425583 entity) {
      return LivingLabel.resolve(entity);
   }

   @Redirect(
      method = {"renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/IChatComponent;getFormattedText()Ljava/lang/String;"
      )}
   )
   private String aetheris$text(C_95231345 component) {
      return LivingLabel.text(component);
   }
}
