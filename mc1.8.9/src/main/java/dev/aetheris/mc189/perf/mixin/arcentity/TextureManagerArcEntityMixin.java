package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.ParallelEntities;
import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_82920792.class})
public abstract class TextureManagerArcEntityMixin {
   @Shadow
   @Final
   private Map<C_22168528, C_65241354> f_50449118;

   @Inject(
      method = {"bindTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcBind(C_22168528 location, CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         if (c.isHelper()) {
            ParallelEntities.bind(c, this.f_50449118.get(location));
            ci.cancel();
         } else if (c.activeTexture == 33984) {
            C_65241354 t = CaptureFast.ON ? CaptureFast.texture(location, this.f_50449118) : this.f_50449118.get(location);
            if (t != null) {
               c.bindTexture(t.m_94041999());
               ci.cancel();
            }
         }
      }
   }
}
