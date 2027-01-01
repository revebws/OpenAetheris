package dev.aetheris.mc189.perf.mixin.diagpairs;

import dev.aetheris.mc189.diag.LightPairs;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_34399650.class})
public abstract class WorldClientLightPairsMixin {
   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   private void aetheris$stories(CallbackInfo ci) {
      LightPairs.tick((C_64041439)(Object)this);
   }
}
