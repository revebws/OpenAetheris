package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.ArcEntityBridge;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_62577213;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_73390696.class})
public abstract class TileEntityRendererDispatcherArcEntityMixin {
   @Redirect(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/tileentity/TileEntitySpecialRenderer;renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"
      )}
   )
   private void aetheris$arcTile(C_62577213<C_40735137> renderer, C_40735137 te, double x, double y, double z, float partialTicks, int destroyStage) {
      ArcEntityBridge.tile(renderer, te, x, y, z, partialTicks, destroyStage);
   }
}
