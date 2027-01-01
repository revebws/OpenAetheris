package dev.aetheris.mc189.perf.mixin.diagcompat;

import dev.aetheris.mc189.diag.CompatCat;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class RenderManagerDiagCompatMixin {
   @Unique
   private static final int[] aetheris$saved = new int[16];
   @Unique
   private static int aetheris$depth;

   @Inject(
      method = {"doRenderEntity"},
      at = {@At("HEAD")}
   )
   private void aetheris$catEnter(
      C_42232651 e, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      if (aetheris$depth < aetheris$saved.length) {
         aetheris$saved[aetheris$depth] = CompatCat.entity;
      }

      aetheris$depth++;
      CompatCat.entity = e instanceof C_40996800
         ? 20
         : (e instanceof C_32974152 ? 21 : (e instanceof C_26894433 ? 24 : (e instanceof C_06774341 ? 23 : (e instanceof C_74425583 ? 22 : 25))));
   }

   @Inject(
      method = {"doRenderEntity"},
      at = {@At("RETURN")}
   )
   private void aetheris$catLeave(
      C_42232651 e, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      if (aetheris$depth > 0) {
         aetheris$depth--;
      }

      CompatCat.entity = aetheris$depth < aetheris$saved.length ? aetheris$saved[aetheris$depth] : 0;
   }
}
