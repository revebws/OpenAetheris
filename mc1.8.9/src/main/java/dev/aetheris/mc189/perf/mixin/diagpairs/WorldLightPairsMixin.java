package dev.aetheris.mc189.perf.mixin.diagpairs;

import dev.aetheris.mc189.diag.LightPairs;
import java.util.List;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_50078015;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_92766678;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_64041439.class})
public abstract class WorldLightPairsMixin {
   @Shadow
   @Final
   public boolean f_50876584;
   @Shadow
   protected List<C_50078015> f_92573900;

   @Inject(
      method = {"checkLightFor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$pair(C_92766678 type, C_32594356 pos, CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         Boolean answer = LightPairs.run((C_64041439)(Object)this, type, pos, this.f_92573900);
         if (answer != null) {
            cir.setReturnValue(answer);
         }
      }
   }

   @Inject(
      method = {"notifyLightSet"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$heard(C_32594356 pos, CallbackInfo ci) {
      if (this.f_50876584 && LightPairs.heard(pos)) {
         ci.cancel();
      }
   }
}
