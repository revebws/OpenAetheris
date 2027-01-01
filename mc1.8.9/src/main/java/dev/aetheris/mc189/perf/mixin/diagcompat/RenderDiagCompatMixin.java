package dev.aetheris.mc189.perf.mixin.diagcompat;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.CompatCat;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53593123.class})
public abstract class RenderDiagCompatMixin {
   @Inject(
      method = {"renderShadow"},
      at = {@At("HEAD")}
   )
   private void aetheris$shadowEnter(C_42232651 e, double x, double y, double z, float a, float partialTicks, CallbackInfo ci) {
      CompatCat.push(26, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderShadow"},
      at = {@At("RETURN")}
   )
   private void aetheris$shadowLeave(C_42232651 e, double x, double y, double z, float a, float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }

   @Inject(
      method = {"renderEntityOnFire"},
      at = {@At("HEAD")}
   )
   private void aetheris$fireEnter(C_42232651 e, double x, double y, double z, float partialTicks, CallbackInfo ci) {
      CompatCat.push(28, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderEntityOnFire"},
      at = {@At("RETURN")}
   )
   private void aetheris$fireLeave(C_42232651 e, double x, double y, double z, float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }
}
