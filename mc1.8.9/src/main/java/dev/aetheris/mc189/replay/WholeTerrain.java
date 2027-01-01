package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.mixin.ChunkProbeRenderChunkAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderGlobalAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderInfoAccessor;
import dev.aetheris.mc189.mixin.RenderGlobalChunksAccessor;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_93187338;
import net.minecraft.unmapped.C_10443251.C_56152438;

final class WholeTerrain {
   private static final long SLICE_NANOS = 1000000L;
   private static final long AWAKE_NANOS = 3000000L;
   private static final long NAP_NANOS = 200000L;
   private static final boolean KEEPS_WALK = Opt.applied().contains("terrainwalk");
   private static int walk = -1;

   private WholeTerrain() {
   }

   private static boolean built(C_24384787 rg, boolean queued) {
      return !building(rg) && !walkBehind(rg) && (!queued || ((RenderGlobalChunksAccessor)rg).aetheris$chunksToUpdate().isEmpty());
   }

   static boolean await(Minecraft mc, C_93187338 camera, double partialTicks, boolean queued, long nanos) {
      C_24384787 rg = mc.f_48619021;
      if (built(rg, queued)) {
         return true;
      } else {
         long start = System.nanoTime();
         long now = start;

         do {
            if (walkBehind(rg)) {
               walk(mc, camera, partialTicks);
            }

            rg.m_47246933(now + 1000000L);
            if (built(rg, queued)) {
               return true;
            }

            if (now - start < 3000000L) {
               Thread.yield();
            } else {
               LockSupport.parkNanos(200000L);
            }

            now = System.nanoTime();
         } while (now - start < nanos);

         return false;
      }
   }

   static void walk(Minecraft mc, C_93187338 camera, double partialTicks) {
      mc.f_48619021.m_75387701();
      mc.f_48619021.m_72725110(mc.m_67314413(), partialTicks, camera, --walk, mc.f_28396371.m_13836848());
   }

   private static boolean building(C_24384787 rg) {
      List<?> seen = ((ChunkProbeRenderGlobalAccessor)rg).aetheris$probeRenderInfos();
      int i = 0;

      for (int n = seen.size(); i < n; i++) {
         C_68333747 section = ((ChunkProbeRenderInfoAccessor)seen.get(i)).aetheris$probeRenderChunk();
         C_78125257 build = section.m_06437328();
         if (build.m_46166969() && (build == C_78125257.f_72200739 || section.m_34795040() || inWork(section))) {
            return true;
         }
      }

      return false;
   }

   private static boolean inWork(C_68333747 section) {
      C_10443251 task = ((ChunkProbeRenderChunkAccessor)section).aetheris$probeCompileTask();
      return task != null && task.m_42040679() != C_56152438.f_56781779;
   }

   private static boolean walkBehind(C_24384787 rg) {
      return KEEPS_WALK ? TerrainWalk.buildsChanged() : ((RenderGlobalChunksAccessor)rg).aetheris$terrainDirty();
   }
}
