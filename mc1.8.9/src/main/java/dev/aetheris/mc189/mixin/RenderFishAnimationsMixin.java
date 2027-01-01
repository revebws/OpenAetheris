package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_93457121;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_93457121.class})
public abstract class RenderFishAnimationsMixin {
   private static final String RENDER = "doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V";

   @ModifyExpressionValue(
      method = {"doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V"},
      at = {@At(
         value = "CONSTANT",
         args = {"doubleValue=-0.36"}
      )}
   )
   private double aetheris$rodTipX(double vanilla) {
      AnimationsModule a = AnimationsModule.active();
      return a != null && a.rod.get() ? -0.5 : vanilla;
   }

   @ModifyExpressionValue(
      method = {"doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V"},
      at = {@At(
         value = "CONSTANT",
         args = {"doubleValue=0.35"},
         ordinal = 0
      )}
   )
   private double aetheris$rodTipZ(double vanilla) {
      AnimationsModule a = AnimationsModule.active();
      return a != null && a.rod.get() ? 0.8 : vanilla;
   }

   @ModifyExpressionValue(
      method = {"doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V"},
      at = {@At(
         value = "CONSTANT",
         args = {"doubleValue=0.8"}
      )}
   )
   private double aetheris$handOffset(double vanilla) {
      AnimationsModule a = AnimationsModule.active();
      return a != null && a.thirdPerson.get() ? 0.85 : vanilla;
   }
}
