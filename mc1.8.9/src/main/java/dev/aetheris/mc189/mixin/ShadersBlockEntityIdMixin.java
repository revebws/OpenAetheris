package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class ShadersBlockEntityIdMixin {
   @Unique
   private static final int[] aetheris$saved = new int[16];
   @Unique
   private static int aetheris$depth;

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$blockEntityIdBegin(C_40735137 te, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) {
      if (Shaders.tracksIds()) {
         int prev = Shaders.beginBlockEntity(te);
         if (aetheris$depth < aetheris$saved.length) {
            aetheris$saved[aetheris$depth] = prev;
         }

         aetheris$depth++;
      }
   }

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$blockEntityIdEnd(C_40735137 te, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) {
      if (aetheris$depth > 0) {
         aetheris$depth--;
         Shaders.endBlockEntity(aetheris$depth < aetheris$saved.length ? aetheris$saved[aetheris$depth] : -1);
      }
   }
}
