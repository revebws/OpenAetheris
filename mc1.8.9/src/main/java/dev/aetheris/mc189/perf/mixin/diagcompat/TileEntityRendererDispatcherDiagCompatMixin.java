package dev.aetheris.mc189.perf.mixin.diagcompat;

import dev.aetheris.mc189.diag.CompatCat;
import net.minecraft.unmapped.C_13509111;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_85546361;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class TileEntityRendererDispatcherDiagCompatMixin {
   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$catEnter(C_40735137 te, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) {
      CompatCat.blockEntity = te instanceof C_22460678
         ? 29
         : (te instanceof C_44755940 ? 30 : (te instanceof C_13509111 ? 31 : (!(te instanceof C_51369719) && !(te instanceof C_85546361) ? 33 : 32)));
   }

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$catLeave(C_40735137 te, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) {
      CompatCat.blockEntity = 0;
   }
}
