package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_71252617.class})
public abstract class NametagsMixin {
   @Inject(
      method = {"canRenderName(Lnet/minecraft/entity/EntityLivingBase;)Z"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$ownTag(C_74425583 entity, CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ() && Features.NAMETAGS.showsOwn(entity, ((C_53593123)(Object)this).m_92313062())) {
         cir.setReturnValue(true);
      }
   }

   @ModifyExpressionValue(
      method = {"renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V"},
      at = {@At(
         value = "CONSTANT",
         args = {"floatValue=0.25"}
      )}
   )
   private float aetheris$sneakingBackground(float alpha) {
      return Features.NAMETAGS.backgroundAlpha();
   }
}
