package dev.aetheris.mc189.perf.light;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.diag.LightCost;
import dev.aetheris.mc189.diag.LightPairs;
import dev.aetheris.mc189.diag.ThreadCycles;
import dev.aetheris.mc189.diag.TickCost;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_30731159;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_50078015;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66617355;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_90532916;
import net.minecraft.unmapped.C_92766678;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class LightSearches {
   public static final boolean ON = Opt.enabled("lightsearch") && !LightCost.ON;
   private static final boolean SWITCHED = TickCost.switched("lightsearch");
   private static final boolean TIME = Boolean.getBoolean("aetheris.diag.lightTime");
   private static final long[][] TIMED = new long[2][3];
   private static double perMs;
   private static long visitedBefore;
   private static boolean on = true;
   private static int gate;
   private static String off;
   private static boolean eachWrite;
   private static LightSearch search;
   private static long answered;
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.AmbienceMixin",
      "dev.aetheris.mc189.mixin.ChunkProviderClientAccessor",
      "dev.aetheris.mc189.mixin.CloudHeightMixin",
      "dev.aetheris.mc189.mixin.RecordWorldMixin",
      "dev.aetheris.mc189.perf.mixin.activechunks.WorldActiveChunksMixin",
      "dev.aetheris.mc189.perf.mixin.activechunks.WorldClientRetainMixin",
      "dev.aetheris.mc189.perf.mixin.chunkfill.ChunkChunkFillMixin",
      "dev.aetheris.mc189.perf.mixin.chunkfill.ExtendedBlockStorageChunkFillMixin",
      "dev.aetheris.mc189.perf.mixin.chunkindex.ClientChunkIndexMixin",
      "dev.aetheris.mc189.perf.mixin.diaglight.ChunkLightCostMixin",
      "dev.aetheris.mc189.perf.mixin.diaglight.WorldLightCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagpairs.ChunkLightPairsAccessor",
      "dev.aetheris.mc189.perf.mixin.diagpairs.WorldClientLightPairsMixin",
      "dev.aetheris.mc189.perf.mixin.diagpairs.WorldLightPairsMixin",
      "dev.aetheris.mc189.perf.mixin.diagparticle.WorldClientParticleTimeMixin",
      "dev.aetheris.mc189.perf.mixin.diagsection.ChunkSectionCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagsection.WorldClientSectionCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagsection.WorldSectionCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagstand.WorldStandCountMixin",
      "dev.aetheris.mc189.perf.mixin.diagtick.WorldClientTickCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagtick.WorldTickPartsMixin",
      "dev.aetheris.mc189.perf.mixin.fastlight.WorldClientFastLightMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.ChunkLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.ExtendedBlockStorageLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.NibbleArrayLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.WorldClientLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.WorldLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lightmemo.ChunkLightMemoMixin",
      "dev.aetheris.mc189.perf.mixin.lightmemo.ChunkProviderClientLightMemoMixin",
      "dev.aetheris.mc189.perf.mixin.lightmemo.ExtendedBlockStorageLightMemoMixin",
      "dev.aetheris.mc189.perf.mixin.lightmemo.NibbleArrayLightMemoMixin",
      "dev.aetheris.mc189.perf.mixin.lightsearch.WorldLightSearchMixin",
      "dev.aetheris.mc189.perf.mixin.nativemesh.ChunkNativeMeshDebugMixin",
      "dev.aetheris.mc189.perf.mixin.particlecollide.WorldParticleCollideMixin",
      "dev.aetheris.mc189.perf.mixin.sectionskip.ChunkWalkMixin"
   );

   private LightSearches() {
   }

   public static void pair(boolean use) {
      on = use;
   }

   public static int check(C_64041439 w, C_92766678 type, C_32594356 pos, List<C_50078015> listeners) {
      if (!LightPairs.ON && on && TickCost.use(ON, SWITCHED) && ready(w)) {
         answered++;
         return TIME ? timed(w, type, pos, eachWrite(listeners)) : search.check(w, type, pos, eachWrite(listeners));
      } else {
         return -1;
      }
   }

   private static int timed(C_64041439 w, C_92766678 type, C_32594356 pos, boolean each) {
      if (perMs == 0.0) {
         perMs = ThreadCycles.perNanosecond(5) * 1000000.0;
      }

      long c0 = ThreadCycles.now();
      long t0 = System.nanoTime();
      int answer = search.check(w, type, pos, each);
      long ns = System.nanoTime() - t0;
      long cycles = ThreadCycles.now() - c0;
      int kind = search.visited == 0 ? 0 : 1;
      TIMED[kind][0]++;
      TIMED[kind][1] = TIMED[kind][1] + ns;
      TIMED[kind][2] = TIMED[kind][2] + search.visited;
      if (search.visited > 500) {
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[lightsearch] %s light at y %d: %.2f ms (%.2f ms on the processor), %d blocks visited, %d positions written, %d sections made in %.2f ms; %d blocks visited before",
                  type,
                  pos.m_62825721(),
                  ns / 1000000.0,
                  perMs > 0.0 ? cycles / perMs : 0.0,
                  search.visited,
                  search.written,
                  search.made,
                  search.madeNs / 1000000.0,
                  visitedBefore
               )
            );
      }

      visitedBefore = visitedBefore + search.visited;
      if (TIMED[0][0] + TIMED[1][0] >= 2000L) {
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[lightsearch] sums: %d searches with nothing to do, %.2f us each; %d others, %.2f ms, %d blocks visited",
                  TIMED[0][0],
                  TIMED[0][1] / 1000.0 / Math.max(1L, TIMED[0][0]),
                  TIMED[1][0],
                  TIMED[1][1] / 1000000.0,
                  TIMED[1][2]
               )
            );

         for (long[] t : TIMED) {
            Arrays.fill(t, 0L);
         }
      }

      return answer;
   }

   public static boolean ready(C_64041439 w) {
      return ON && Thread.currentThread() == CaptureFast.clientThread && !w.f_68173051.f_19273817 && open();
   }

   public static LightSearch search() {
      return search;
   }

   public static boolean eachWrite(List<C_50078015> listeners) {
      return eachWrite || listeners.size() != 1 || listeners.get(0).getClass() != C_24384787.class;
   }

   public static long testCount() {
      return answered;
   }

   public static String offReason() {
      return !ON ? "switched off by property" : (gate == 0 ? "never asked" : off);
   }

   private static boolean open() {
      if (gate == 0) {
         off = MixinTargets.changing(
            KNOWN,
            C_64041439.class,
            C_34399650.class,
            C_30731159.class,
            C_14917579.class,
            C_56057114.class,
            C_66617355.class,
            C_90532916.class,
            C_81592558.class
         );
         gate = off == null ? 1 : 2;
         if (off == null) {
            String renderer = rendererHook();
            eachWrite = renderer != null;
            search = new LightSearch();
            AetherisClient.LOGGER
               .info("[lightsearch] on: only known mixins on the light search{}", renderer == null ? "" : "; the renderer hears of every position: " + renderer);
         } else {
            AetherisClient.LOGGER.info("[lightsearch] off, light is searched the vanilla way: {}", off);
         }
      }

      return gate == 1;
   }

   private static String rendererHook() {
      try {
         for (IMixinInfo m : MixinTargets.on(C_24384787.class)) {
            String name = m.getClassName().replace('/', '.');
            if (!name.startsWith("dev.aetheris.mc189.") && !MixinTargets.onlySits(m, C_24384787.class)) {
               return name;
            }
         }

         return null;
      } catch (Throwable var3) {
         return "mixins not readable";
      }
   }
}
