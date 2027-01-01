package dev.aetheris.mc189.perf.mixin.arcterrain;

import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.bench.TurnProbe;
import dev.aetheris.mc189.perf.alloc.WalkGrid;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_93816630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_24384787.class})
public abstract class RenderGlobalNeighborMixin {
   @Shadow
   private C_61390454 f_46495713;
   @Shadow
   private int f_56565878;
   @Unique
   private final WalkGrid aetheris$grid = new WalkGrid();
   @Unique
   private static final boolean aetheris$useGrid = !Boolean.getBoolean("aetheris.disableWalkGrid");

   @Shadow
   private C_68333747 m_05329783(C_32594356 eye, C_68333747 from, C_28786548 side) {
      throw new AssertionError();
   }

   @Redirect(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;getRenderChunkOffset(Lnet/minecraft/util/BlockPos;Lnet/minecraft/client/renderer/chunk/RenderChunk;Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/client/renderer/chunk/RenderChunk;"
      )}
   )
   private C_68333747 aetheris$neighbor(C_24384787 owner, C_32594356 eye, C_68333747 from, C_28786548 side) {
      int distance = this.f_56565878;
      int span = distance * 2 + 1;
      if (aetheris$useGrid
         && ArcTerrainBridge.active()
         && this.f_46495713.getClass() == C_61390454.class
         && distance >= 1
         && distance <= 64
         && this.f_46495713.f_18242127.length == span * span * 16
         && (!TurnProbe.GRID || TurnProbe.fast)) {
         C_32594356 p = from.m_08421318();
         if (((p.m_32364273() | p.m_23514936()) & 15) != 0) {
            return this.m_05329783(eye, from, side);
         } else {
            C_93816630 delta = side.m_50026159();
            int slot = this.aetheris$grid
               .slot(
                  eye.m_32364273(),
                  eye.m_23514936(),
                  distance,
                  p.m_32364273() + delta.m_32364273() * 16,
                  p.m_62825721() + delta.m_62825721() * 16,
                  p.m_23514936() + delta.m_23514936() * 16
               );
            C_68333747 result = slot < 0 ? null : this.f_46495713.f_18242127[slot];
            if (TurnProbe.GRID && TurnProbe.CHECK) {
               C_68333747 actual = this.m_05329783(eye, from, side);
               TurnProbe.tests++;
               if (result != actual) {
                  TurnProbe.mismatches++;
               }

               return actual;
            } else {
               return result;
            }
         }
      } else {
         return this.m_05329783(eye, from, side);
      }
   }
}
