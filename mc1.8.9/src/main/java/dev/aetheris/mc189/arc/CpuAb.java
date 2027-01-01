package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcSwitches;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.FrameCost;
import dev.aetheris.mc189.diag.ThreadCycles;
import dev.aetheris.mc189.diag.TickCost;
import dev.aetheris.mc189.features.DynamicLights;
import dev.aetheris.mc189.features.Skins3D;
import dev.aetheris.mc189.perf.CallbackFree;
import dev.aetheris.mc189.perf.GlDirect;
import dev.aetheris.mc189.perf.entity.IdleStands;
import dev.aetheris.mc189.perf.frame.SpecMemo;
import dev.aetheris.mc189.perf.light.LightSearches;
import dev.aetheris.mc189.perf.particle.DeadParticles;
import dev.aetheris.mc189.perf.particle.ParticleAir;
import dev.aetheris.mc189.perf.particle.ParticleList;
import dev.aetheris.mc189.perf.particle.ParticlePack;
import dev.aetheris.mc189.perf.particle.ParticleTouch;
import dev.aetheris.mc189.perf.text.StripMemo;
import dev.aetheris.mc189.perf.text.TextJoin;
import dev.aetheris.mc189.perf.vertex.QuadWords;
import dev.aetheris.mc189.perf.vertex.VertexFast;
import dev.aetheris.mc189.perf.walk.WideWalk;
import java.util.Locale;

public final class CpuAb {
   public static final String NAME = System.getProperty("aetheris.diag.cpuAB", "").trim().toLowerCase(Locale.ROOT);
   public static final boolean AB = !NAME.isEmpty();
   private static final boolean ALL = "all".equals(NAME);
   private static final boolean PACK = ALL || has("packdirect");
   private static final boolean STRIP = ALL || has("strip");
   private static final boolean STATSNAP = ALL || has("statsnap");
   private static final boolean INFOMEMO = ALL || has("infomemo");
   private static final boolean FLAGMEMO = ALL || has("flagmemo");
   private static final boolean ITEMDIRECT = ALL || has("itemdirect");
   private static final boolean ROTAXIS = ALL || has("rotaxis");
   private static final boolean LIGHTSEARCH = ALL || has("lightsearch");
   private static final boolean IDLESTANDS = ALL || has("idlestands");
   private static final boolean DEADORDER = ALL || has("deadorder");
   private static final boolean PARTICLEAIR = ALL || has("particleair");
   private static final boolean PARTICLEPACK = ALL || has("particlepack");
   private static final boolean PARTICLELIST = ALL || has("particlelist");
   private static final boolean PARTICLETICKS = ALL || has("particleticks");
   private static final boolean PARTICLETOUCH = ALL || has("particletouch");
   private static final boolean VERTEXFAST = ALL || has("vertexfast");
   private static final boolean QUADWORDS = ALL || has("quadwords");
   private static final boolean TEXTJOIN = ALL || has("textjoin");
   private static final boolean WIDEWALK = ALL || has("widewalk");
   private static final boolean LATESKY = ALL || has("latesky");
   private static final boolean GLDIRECT = has("gldirect");
   private static final boolean PARALLEL = has("parallel");
   private static final boolean CBFREE = has("cbfree");
   private static final boolean TICKSCENE = has("tickscene");
   private static final boolean TILEKEEP = has("tilekeep");
   private static final boolean LOBBYCUTS = has("lobbycuts");
   private static final boolean DEFERWIDE = has("deferwide");
   public static final boolean LIGHTS = has("lights");
   public static final boolean SKINS3D = has("skins3d");
   private static int row;
   private static int set = -1;
   private static int frames;
   private static long packCycles;
   private static long loopCycles;
   private static long loopStart = -1L;
   private static double cyclesPerNs;
   private static long statNanos;

   private CpuAb() {
   }

   private static boolean has(String name) {
      for (String s : NAME.split(",")) {
         if (s.trim().equals(name)) {
            return true;
         }
      }

      return false;
   }

   static void apply(ArcRenderer r) {
      if (AB) {
         frames++;
         if (StripMemo.timed == null) {
            StripMemo.timed = Thread.currentThread();
         }

         boolean want = (150 & 1 << row) != 0;
         if (set != (want ? 1 : 0)) {
            set = want ? 1 : 0;
            if (LATESKY) {
               CompatRecorder.lateSkyAbOff = !want;
            }

            if (PACK) {
               ArcSwitches.packDirect = want;
            }

            if (STRIP) {
               StripMemo.on = want;
            }

            if (STATSNAP) {
               ArcSwitches.statSnap = want;
            }

            if (INFOMEMO) {
               SpecMemo.acrossFrames = want;
            }

            if (FLAGMEMO) {
               CaptureFast.flagMemo = want;
            }

            if (ITEMDIRECT) {
               ItemDirect.ab(want);
            }

            if (ROTAXIS) {
               RotAxis.ab(want);
            }

            if (LIGHTSEARCH) {
               LightSearches.pair(want);
            }

            if (IDLESTANDS) {
               IdleStands.pair(want);
            }

            if (DEADORDER) {
               DeadParticles.pair(want);
            }

            if (PARTICLEAIR) {
               ParticleAir.pair(want);
            }

            if (PARTICLEPACK) {
               ParticlePack.pair(want);
            }

            if (PARTICLELIST) {
               ParticleList.pair(want);
            }

            if (PARTICLETICKS) {
               ParticlePack.pairTicks(want);
            }

            if (PARTICLETOUCH) {
               ParticleTouch.pair(want);
            }

            if (VERTEXFAST) {
               VertexFast.pair(want);
            }

            if (QUADWORDS) {
               QuadWords.pair(want);
            }

            if (TEXTJOIN) {
               TextJoin.pair(want);
            }

            if (WIDEWALK) {
               WideWalk.pair(want);
            }

            if (PARALLEL) {
               ParallelEntities.pair(want);
            }

            if (TICKSCENE) {
               TickScene.row(want);
            }

            if (TILEKEEP) {
               TileKeep.pair(want);
            }

            if (GLDIRECT && GlDirect.AB) {
               GlDirect.abOld = !want;
            }

            if (CBFREE && CallbackFree.AB) {
               CallbackFree.abOld = !want;
            }

            if (LOBBYCUTS) {
               TickCost.rowOn = want;
               FrameCost.rowOn = want;
            }

            if (DEFERWIDE) {
               r.tune(61, want ? 3L : 1L);
            }

            if (SKINS3D) {
               Skins3D.pair(want);
               TickScene.dirtyAll();
            }

            if (LIGHTS) {
               DynamicLights.pair(want);
            }
         }
      }
   }

   static long cycles() {
      return ThreadCycles.now();
   }

   static void packed(long c0) {
      long c1 = ThreadCycles.now();
      if (c0 >= 0L && c1 >= c0) {
         packCycles += c1 - c0;
      }
   }

   static void loopStart() {
      loopStart = ThreadCycles.now();
   }

   static void loopEnd() {
      long c0 = loopStart;
      loopStart = -1L;
      long c1 = ThreadCycles.now();
      if (c0 >= 0L && c1 >= c0) {
         loopCycles += c1 - c0;
      }
   }

   static void statRead(long ns) {
      statNanos += ns;
   }

   public static String finish() {
      if (cyclesPerNs == 0.0) {
         cyclesPerNs = ThreadCycles.perNanosecond(5);
      }

      String f = "," + (set < 0 ? "" : Integer.toString(set));
      if (frames > 0 && cyclesPerNs > 0.0) {
         double perFrameUs = 0.001 / cyclesPerNs / frames;
         f = f + String.format(Locale.ROOT, ",%.1f,%.1f,%.1f", packCycles * perFrameUs, loopCycles * perFrameUs, StripMemo.cycles * perFrameUs);
      } else {
         f = f + ",,,";
      }

      f = f + String.format(Locale.ROOT, ",%.2f", statNanos / 1000000.0);
      statNanos = 0L;
      frames = 0;
      loopCycles = 0L;
      packCycles = 0L;
      StripMemo.cycles = 0L;
      row = row + 1 & 7;
      return f;
   }
}
