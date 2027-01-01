package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.settings.FramerateSlider;
import java.io.File;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_76792751.C_92207510;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_76792751.class})
public abstract class FramerateSliderMixin {
   @Shadow
   public int f_35709851;
   @Shadow
   private File f_31155238;

   @Inject(
      method = {"loadOptions"},
      at = {@At("RETURN")}
   )
   private void aetheris$vsyncStep(CallbackInfo ci) {
      FramerateSlider.loaded((C_76792751)(Object)this, this.f_31155238 != null && this.f_31155238.exists());
   }

   @Inject(
      method = {"setOptionFloatValue"},
      at = {@At("TAIL")}
   )
   private void aetheris$vsyncFromSlider(C_92207510 option, float value, CallbackInfo ci) {
      if (option == C_92207510.f_94800606) {
         FramerateSlider.moved((C_76792751)(Object)this);
      }
   }

   @Inject(
      method = {"getKeyBinding"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$framerateText(C_92207510 option, CallbackInfoReturnable<String> cir) {
      if (option == C_92207510.f_94800606) {
         cir.setReturnValue(C_38554624.m_54126296(option.m_41044447()) + ": " + FramerateSlider.valueText(this.f_35709851));
      }
   }
}
