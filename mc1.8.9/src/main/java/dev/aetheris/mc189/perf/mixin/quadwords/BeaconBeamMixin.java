package dev.aetheris.mc189.perf.mixin.quadwords;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.vertex.QuadWords;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_42182049;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_42182049.class})
public abstract class BeaconBeamMixin {
   @Unique
   private static final String RENDER = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V";
   @Unique
   private static final String WR = "Lnet/minecraft/client/renderer/WorldRenderer;";

   @WrapOperation(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/WorldRenderer;begin(ILnet/minecraft/client/renderer/vertex/VertexFormat;)V"
      )}
   )
   private void aetheris$begin(C_93396801 wr, int mode, C_26773790 format, Operation<Void> game) {
      game.call(wr, mode, format);
      QuadWords.begin(wr);
   }

   @WrapOperation(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/WorldRenderer;pos(DDD)Lnet/minecraft/client/renderer/WorldRenderer;"
      )}
   )
   private C_93396801 aetheris$pos(C_93396801 wr, double x, double y, double z, Operation<C_93396801> game) {
      return QuadWords.pos(wr, x, y, z) ? wr : game.call(wr, x, y, z);
   }

   @WrapOperation(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/WorldRenderer;tex(DD)Lnet/minecraft/client/renderer/WorldRenderer;"
      )}
   )
   private C_93396801 aetheris$tex(C_93396801 wr, double u, double v, Operation<C_93396801> game) {
      return QuadWords.tex(u, v) ? wr : game.call(wr, u, v);
   }

   @WrapOperation(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/WorldRenderer;color(FFFF)Lnet/minecraft/client/renderer/WorldRenderer;"
      )}
   )
   private C_93396801 aetheris$color(C_93396801 wr, float r, float g, float b, float a, Operation<C_93396801> game) {
      return QuadWords.color(r, g, b, a) ? wr : game.call(wr, r, g, b, a);
   }

   @WrapOperation(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/WorldRenderer;endVertex()V"
      )}
   )
   private void aetheris$endVertex(C_93396801 wr, Operation<Void> game) {
      if (!QuadWords.endVertex()) {
         game.call(wr);
      }
   }

   @WrapOperation(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private void aetheris$draw(C_96603444 t, Operation<Void> game) {
      QuadWords.draw(t.m_74061400());
      game.call(t);
   }
}
