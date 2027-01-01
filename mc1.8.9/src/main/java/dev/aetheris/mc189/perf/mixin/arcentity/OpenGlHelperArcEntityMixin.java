package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_16155876;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16155876.class})
public abstract class OpenGlHelperArcEntityMixin {
   @Inject(
      method = {"setLightmapTextureCoords"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcLightmap(int target, float s, float t, CallbackInfo ci) {
      if (target == C_16155876.f_37399854) {
         EntityCapture.MAIN.lightS = s;
         EntityCapture.MAIN.lightT = t;
      }

      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }
}
