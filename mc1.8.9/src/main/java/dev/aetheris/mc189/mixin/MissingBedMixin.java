package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37072611;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_40996800.class})
public abstract class MissingBedMixin {
   @Shadow
   public C_32594356 f_54902628;

   @Inject(
      method = {"getBedOrientationInDegrees"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$bedIsThere(CallbackInfoReturnable<Float> cir) {
      if (this.f_54902628 != null) {
         C_64041439 world = ((C_40996800)(Object)this).f_94306729;
         C_15815210 there = world.m_77852500(this.f_54902628);
         if (!there.m_74675380().containsKey(C_37072611.f_68133861)) {
            cir.setReturnValue(0.0F);
         }
      }
   }
}
