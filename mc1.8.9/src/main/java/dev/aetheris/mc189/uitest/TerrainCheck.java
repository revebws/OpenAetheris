package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.arc.ArcRenderChunk;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.mixin.ChunkProbeDispatcherAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderChunkAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderGlobalAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderInfoAccessor;
import dev.aetheris.mc189.mixin.RenderGlobalAccessor;
import dev.aetheris.mc189.perf.mesh.WholeQuads;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_57103744;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_81669619;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_10443251.C_56152438;
import net.minecraft.unmapped.C_32594356.C_55814880;

final class TerrainCheck {
   private static final C_77523700[] LAYERS = C_77523700.values();
   private static C_93396801[] scratch;

   private TerrainCheck() {
   }

   static boolean available(Minecraft mc) {
      if (mc.f_48619021 == null) {
         return false;
      } else {
         C_61390454 vf = ((RenderGlobalAccessor)mc.f_48619021).aetheris$viewFrustum();
         return vf != null && vf.f_18242127.length > 0 && ((ArcRenderChunk)vf.f_18242127[0]).aetheris$built() != null && ArcTerrainBridge.active();
      }
   }

   static boolean queuesEmpty(Minecraft mc) {
      ChunkProbeRenderGlobalAccessor rg = (ChunkProbeRenderGlobalAccessor)mc.f_48619021;
      if (!rg.aetheris$probeChunksToUpdate().isEmpty()) {
         return false;
      } else {
         ChunkProbeDispatcherAccessor d = (ChunkProbeDispatcherAccessor)rg.aetheris$probeDispatcher();
         if (!d.aetheris$probeCompileQueue().isEmpty()) {
            return false;
         } else {
            Queue<?> uploads = d.aetheris$probeUploadQueue();
            synchronized (uploads) {
               return uploads.isEmpty();
            }
         }
      }
   }

   static TerrainCheck.Result run(Minecraft mc, int cx, int cz, int radius) {
      TerrainCheck.Result r = new TerrainCheck.Result();
      C_64041439 world = mc.f_26407825;
      C_61390454 vf = ((RenderGlobalAccessor)mc.f_48619021).aetheris$viewFrustum();
      Map<Long, C_68333747> grid = new HashMap<>();

      for (C_68333747 rc : vf.f_18242127) {
         C_32594356 p = rc.m_08421318();
         if (Math.abs((p.m_32364273() >> 4) - cx) <= radius && Math.abs((p.m_23514936() >> 4) - cz) <= radius) {
            grid.put(p.m_14165896(), rc);
         }
      }

      Set<C_68333747> walked = new HashSet<>();
      List<?> infos = ((ChunkProbeRenderGlobalAccessor)mc.f_48619021).aetheris$probeRenderInfos();

      for (Object info : infos) {
         walked.add(((ChunkProbeRenderInfoAccessor)info).aetheris$probeRenderChunk());
      }

      r.walked = infos.size();
      Set<C_68333747> inGrid = Collections.newSetFromMap(new IdentityHashMap<>());
      Collections.addAll(inGrid, vf.f_18242127);

      for (C_68333747 rcx : walked) {
         if (!inGrid.contains(rcx)) {
            r.walkedGone++;
         }
      }

      int[] want = new int[4];

      for (int x = cx - radius; x <= cx + radius; x++) {
         for (int z = cz - radius; z <= cz + radius; z++) {
            for (int y = 0; y < 16; y++) {
               C_32594356 origin = new C_32594356(x << 4, y << 4, z << 4);
               C_68333747 rcxx = grid.get(origin.m_14165896());
               if (rcxx != null && walked.contains(rcxx)) {
                  r.visible.add(origin.m_14165896());
                  C_10443251 task = ((ChunkProbeRenderChunkAccessor)rcxx).aetheris$probeCompileTask();
                  if (!rcxx.m_34795040() && (task == null || task.m_42040679() == C_56152438.f_56781779)) {
                     r.checked++;
                     expected(mc, world, origin, want);
                     C_78125257 cc = rcxx.m_06437328();
                     int[] meshes = ((ArcRenderChunk)rcxx).aetheris$meshes();
                     int[] built = ((ArcRenderChunk)rcxx).aetheris$built();
                     StringBuilder bad = null;

                     for (int l = 0; l < 4; l++) {
                        boolean drawn = !cc.m_72421443(LAYERS[l]) && meshes[l] > 0;
                        int has = drawn ? built[4 * l] : 0;
                        boolean placed = !drawn
                           || built[4 * l + 1] == origin.m_32364273() && built[4 * l + 2] == origin.m_62825721() && built[4 * l + 3] == origin.m_23514936();
                        if (has != want[l] || !placed) {
                           if (bad == null) {
                              bad = new StringBuilder();
                           }

                           bad.append(' ').append(LAYERS[l]).append(" drawn ").append(has).append(" world ").append(want[l]);
                           if (!placed) {
                              bad.append(" built at ").append(built[4 * l + 1]).append(',').append(built[4 * l + 2]).append(',').append(built[4 * l + 3]);
                           }
                        }
                     }

                     if (bad != null) {
                        if (r.differ < 4) {
                           r.detail
                              .append(" section ")
                              .append(origin.m_32364273())
                              .append(',')
                              .append(origin.m_62825721())
                              .append(',')
                              .append(origin.m_23514936())
                              .append(cc == C_78125257.f_72200739 ? " (no build)" : "")
                              .append(':')
                              .append((CharSequence)bad)
                              .append(';');
                        }

                        r.differ++;
                     }
                  } else {
                     r.unsettled++;
                  }
               }
            }
         }
      }

      return r;
   }

   private static void expected(Minecraft mc, C_64041439 world, C_32594356 origin, int[] out) {
      Arrays.fill(out, 0);
      if (scratch == null) {
         scratch = new C_93396801[4];

         for (int l = 0; l < 4; l++) {
            scratch[l] = new C_93396801(131072);
         }
      }

      C_32594356 to = origin.m_78204897(15, 15, 15);
      C_81669619 cache = new C_81669619(world, origin.m_78204897(-1, -1, -1), to.m_78204897(1, 1, 1), 1);
      if (!cache.m_58307127()) {
         C_57103744 blocks = mc.m_01427411();
         boolean[] begun = new boolean[4];
         boolean[] used = new boolean[4];

         for (C_55814880 p : C_32594356.m_84075973(origin, to)) {
            C_15815210 state = cache.m_77852500(p);
            C_81592558 block = state.m_41958956();
            if (block.m_43136364() != -1) {
               int l = block.m_52943252().ordinal();
               C_93396801 wr = scratch[l];
               if (!begun[l]) {
                  begun[l] = true;
                  wr.m_90389466(7, C_90362304.f_51724203);
                  wr.m_57169809(-origin.m_32364273(), -origin.m_62825721(), -origin.m_23514936());
               }

               used[l] |= blocks.m_04667098(state, p, cache, wr);
            }
         }

         WholeQuads.Scratch whole = begun[1] ? WholeQuads.take(scratch[1]) : null;
         if (whole != null) {
            if (!begun[0]) {
               begun[0] = true;
               scratch[0].m_90389466(7, C_90362304.f_51724203);
            }

            whole.into(scratch[0]);
            used[0] = true;
         }

         for (int l = 0; l < 4; l++) {
            if (begun[l]) {
               out[l] = used[l] ? scratch[l].m_34710145() : 0;
               scratch[l].m_21091689();
               scratch[l].m_57169809(0.0, 0.0, 0.0);
            }
         }
      }
   }

   static final class Result {
      int checked;
      int differ;
      int unsettled;
      final Set<Long> visible = new HashSet<>();
      final StringBuilder detail = new StringBuilder();
      int walked;
      int walkedGone;
   }
}
