package dev.aetheris.mc189.perf.mixin.lightsearch;

import dev.aetheris.mc189.perf.light.LightSearches;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_64041439.class})
public abstract class WorldLightSearchMixin {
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
   private void aetheris$search(C_92766678 type, C_32594356 pos, CallbackInfoReturnable<Boolean> cir) {
      if (this.f_50876584) {
         int answer = LightSearches.check((C_64041439)(Object)this, type, pos, this.f_92573900);
         if (answer != -1) {
            cir.setReturnValue(answer == 1);
         }
      }
   }
}
