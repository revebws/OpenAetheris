package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_02954055;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_02954055.class})
public abstract class LayerArmorBaseArcEntityMixin {
   @Inject(
      method = {"renderGlint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcGlint(CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         if (EntityCapture.glintAllowed()) {
            c.glintBegin();
         } else {
            c.abort("armour glint");
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"renderGlint"},
      at = {@At("RETURN")}
   )
   private void aetheris$arcGlintDone(CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.glintEnd();
      }
   }
}
