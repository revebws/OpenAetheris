package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import dev.aetheris.mc189.perf.mixin.d3d11frame.EntityRendererD3d11WorldAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_59676445;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_93577926;

public final class ArcWorld {
   private static long frames;
   private static long skippedNoMatrices;

   private ArcWorld() {
   }

   public static boolean terrain() {
      return ArcTerrainBridge.active();
   }

   static long frames() {
      return frames;
   }

   static long skippedNoMatrices() {
      return skippedNoMatrices;
   }

   public static void render(C_03140863 er, float partialTicks, long finishNanos) {
      if (ArcTerrainBridge.active()) {
         Minecraft mc = Minecraft.m_20213497();
         C_42232651 view = mc.m_67314413();
         if (view != null && mc.f_28396371 != null && mc.f_48619021 != null) {
            EntityRendererD3d11WorldAccessor acc = (EntityRendererD3d11WorldAccessor)er;
            EntityCapture.glOff = true;

            try {
               acc.aetheris$d3d11SetupCamera(partialTicks, 2);
            } finally {
               EntityCapture.glOff = false;
            }

            if (!MatrixMirror.valid) {
               skippedNoMatrices++;
            } else {
               C_93577926.m_15661785(mc.f_28396371, mc.f_58088711.f_33865429 == 2);
               C_59676445.m_47060041();
               C_60973827 frustum = new C_60973827();
               double x = view.f_09368719 + (view.f_78826675 - view.f_09368719) * partialTicks;
               double y = view.f_93723721 + (view.f_31030949 - view.f_93723721) * partialTicks;
               double z = view.f_84066837 + (view.f_97691941 - view.f_84066837) * partialTicks;
               frustum.m_17202372(x, y, z);
               acc.aetheris$d3d11SetupFog(0, partialTicks);
               C_24384787 rg = mc.f_48619021;
               int frameCount = acc.aetheris$d3d11FrameCount();
               acc.aetheris$d3d11SetFrameCount(frameCount + 1);
               rg.m_72725110(view, partialTicks, frustum, frameCount, mc.f_28396371.m_13836848());
               rg.m_47246933(finishNanos);
               ArcTerrainBridge.alphaRef = 0.5F;
               rg.m_32240019(C_77523700.f_21649834, partialTicks, 2, view);
               rg.m_32240019(C_77523700.f_85080407, partialTicks, 2, view);
               rg.m_32240019(C_77523700.f_49326711, partialTicks, 2, view);
               ArcEntityLoop.inWorld(er, partialTicks, frustum);
               ArcTerrainBridge.alphaRef = 0.1F;
               rg.m_32240019(C_77523700.f_89803079, partialTicks, 2, view);
               MatrixMirror.valid = false;
               frames++;
            }
         }
      }
   }
}
