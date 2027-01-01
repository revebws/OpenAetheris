package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class ShadersEntityIdMixin {
   @Unique
   private static final int[] aetheris$saved = new int[64];
   @Unique
   private static int aetheris$depth;

   @Inject(
      method = {"doRenderEntity"},
      at = {@At("HEAD")}
   )
   private void aetheris$entityIdBegin(
      C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      if (Shaders.tracksIds()) {
         int prev = Shaders.beginEntity(entity);
         if (aetheris$depth < aetheris$saved.length) {
            aetheris$saved[aetheris$depth] = prev;
         }

         aetheris$depth++;
      }
   }

   @Inject(
      method = {"doRenderEntity"},
      at = {@At("RETURN")}
   )
   private void aetheris$entityIdEnd(
      C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      if (aetheris$depth > 0) {
         aetheris$depth--;
         Shaders.endEntity(aetheris$depth < aetheris$saved.length ? aetheris$saved[aetheris$depth] : -1);
      }
   }
}
