package dev.aetheris.mc189.perf;

import dev.aetheris.mc189.diag.FrameCost;
import dev.aetheris.mc189.diag.SoundPlays;
import dev.aetheris.mc189.diag.TerrainOnly;
import dev.aetheris.mc189.diag.TickCost;
import dev.aetheris.mc189.perf.limits.EntityLimits;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.logging.log4j.LogManager;

public final class Opt {
   static final String MIXIN_PACKAGE = "dev.aetheris.mc189.perf.mixin.";
   private static final Set<String> APPLIED = ConcurrentHashMap.newKeySet();
   private static final boolean HUD_KEEP_DEFAULT = false;
   private static final boolean ARCTERRAIN_DEFAULT = true;
   private static final boolean TEBAKE_DEFAULT = true;
   private static final boolean ARCENTITY_DEFAULT = true;
   private static final boolean CAPFAST_DEFAULT = true;
   private static final boolean BLITSKIP_DEFAULT = true;
   static final boolean NATIVEMESH_DEFAULT = true;
   private static final AtomicBoolean NATIVEMESH_JAVA_LOGGED = new AtomicBoolean();

   private Opt() {
   }

   public static boolean enabled(String name) {
      return PerfMixinPlugin.perfEnabled() && !"false".equalsIgnoreCase(System.getProperty("aetheris.opt." + name)) && !ForeignCalls.off(name);
   }

   static boolean inert(String name) {
      if ("d3d11probe".equals(name)) {
         return !"d3d11-probe".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim()) || Runtime.version().feature() < 22;
      } else if ("skinprefetch".equals(name)) {
         return !enabled("skincache");
      } else if ("d3d11frame".equals(name)) {
         return !arcFrameRequested() || Runtime.version().feature() < 22;
      } else if ("texmirror".equals(name)) {
         return !texMirrorRequested();
      } else if ("presentdefer".equals(name) && arcFrameRequested()) {
         return true;
      } else if ("arc".equals(name)) {
         return !arcRequested() && !arcFrameRequested();
      } else if ("arcterrain".equals(name)) {
         return !arcTerrainRequested() && !arcFrameTerrainRequested() || Runtime.version().feature() < 22;
      } else if ("widewalk".equals(name)) {
         return inert("arcterrain");
      } else if ("tebake".equals(name)) {
         return !tebakeRequested() || Runtime.version().feature() < 22;
      } else if ("tilekeep".equals(name)) {
         return !tebakeRequested() || Runtime.version().feature() < 22;
      } else if ("arcentity".equals(name)) {
         return !arcEntityRequested() && !arcFrameEntityRequested() || Runtime.version().feature() < 22;
      } else if ("compat".equals(name)) {
         return !compatRequested();
      } else if ("entityonly".equals(name)) {
         return !arcEntityOnlyRequested() || Runtime.version().feature() < 22;
      } else if ("heaplimit".equals(name)) {
         return !Boolean.getBoolean("aetheris.opt.heaplimit");
      } else if ("hudkeep".equals(name)) {
         return !hudKeepRequested();
      } else if ("capfast".equals(name)) {
         return !capFastRequested() || Runtime.version().feature() < 22;
      } else if ("groupmemo".equals(name)) {
         return !capFastRequested() || Runtime.version().feature() < 22;
      } else if ("texname".equals(name)) {
         return !capFastRequested() || Runtime.version().feature() < 22;
      } else if ("modeldirect".equals(name)) {
         return !capFastRequested() || Runtime.version().feature() < 22;
      } else if ("posememo".equals(name)) {
         return !enabled("modeldirect") || inert("modeldirect");
      } else if ("itemdirect".equals(name)) {
         return !capFastRequested() || Runtime.version().feature() < 22;
      } else if ("modeldirectcheck".equals(name)) {
         return !enabled("modeldirect") || inert("modeldirect") || !Boolean.getBoolean("aetheris.diag.modelDirectCheck");
      } else if ("diagparticle".equals(name)) {
         return !Boolean.getBoolean("aetheris.diag.particleTime");
      } else if ("diagsound".equals(name)) {
         return !SoundPlays.ON;
      } else if ("diagcrowd".equals(name)) {
         return !Boolean.getBoolean("aetheris.bench.crowdEvents");
      } else if ("diagblockstates".equals(name)) {
         return !Boolean.getBoolean("aetheris.startup.trace");
      } else if ("diagjoin".equals(name)) {
         return System.getProperty("aetheris.diag.join", "").isEmpty();
      } else if ("parallel".equals(name)) {
         return !parallelRequested();
      } else if ("tickscene".equals(name)) {
         return !tickSceneRequested();
      } else if ("diagparallel".equals(name)) {
         return !Boolean.getBoolean("aetheris.diag.parallelProbe");
      } else if ("diaggl".equals(name)) {
         return System.getProperty("aetheris.diag.glcount", "").isEmpty();
      } else if ("gldirect".equals(name)) {
         return "false".equalsIgnoreCase(System.getProperty("aetheris.gl.direct", "").trim());
      } else if ("diagoverwrite".equals(name)) {
         return !PerfConfig.bool("aetheris.diag.gloverwrite", false);
      } else if ("diagcbfree".equals(name)) {
         return !PerfConfig.bool("aetheris.diag.cbfreeOrder", false);
      } else if ("cutalloc".equals(name)) {
         return !cutAllocRequested();
      } else if ("diagcompat".equals(name)) {
         return !PerfConfig.bool("aetheris.diag.compatcat", false);
      } else if ("diaglight".equals(name)) {
         return !Boolean.getBoolean("aetheris.diag.lightCost");
      } else if ("diagslow".equals(name)) {
         return System.getProperty("aetheris.diag.slowFrames", "").trim().isEmpty();
      } else if ("diagsection".equals(name)) {
         return !Boolean.getBoolean("aetheris.diag.sectionCost");
      } else if ("diagpairs".equals(name)) {
         return !Boolean.getBoolean("aetheris.diag.lightPairs");
      } else if ("diagstand".equals(name)) {
         return !Boolean.getBoolean("aetheris.diag.standCount");
      } else if ("diagtick".equals(name)) {
         return !TickCost.ON;
      } else if ("diagframe".equals(name)) {
         return !FrameCost.ON;
      } else if ("diagprof".equals(name)) {
         return !PerfConfig.bool("aetheris.diag.prof", false);
      } else if ("diaggpu".equals(name)) {
         return !PerfConfig.bool("aetheris.diag.gpu", false);
      } else if ("diagsave".equals(name)) {
         return !PerfConfig.bool("aetheris.diag.saveLog", false);
      } else if ("diagstandins".equals(name)) {
         return !Boolean.getBoolean("aetheris.uitest");
      } else if ("diagterrainonly".equals(name)) {
         return !TerrainOnly.ON;
      } else if ("diagglsync".equals(name)) {
         return !PerfConfig.bool("aetheris.diag.glsync", false);
      } else if ("fboblit".equals(name)) {
         return !PerfConfig.bool("aetheris.fboblit", false) || blitSkipRequested();
      } else if ("blitskip".equals(name)) {
         return !blitSkipRequested();
      } else if ("nativemesh".equals(name)) {
         return !nativeMeshRequested();
      } else if ("vignetteskip".equals(name)) {
         return !PerfConfig.bool("aetheris.vignetteskip", true);
      } else if ("modelbatch".equals(name) || "shadowbatch".equals(name)) {
         return !batchAsked(name);
      } else if ("headprofile".equals(name)) {
         return !enabled("leathermemo") || inert("leathermemo");
      } else if ("particlepack".equals(name)) {
         return !enabled("particlejob") || !enabled("quads") || !enabled("lightmemo");
      } else {
         return "shadowfast".equals(name) ? !enabled("lightmemo") : "entlimits".equals(name) && !EntityLimits.ANY;
      }
   }

   public static boolean arcRequested() {
      return arcHudRequested() || arcTerrainRequested() || compatRequested() && !arcFrameRequested();
   }

   public static boolean compatRequested() {
      return arcFullRequested()
         ? texMirrorRequested() && enabled("arc") && enabled("compat")
         : enabled("arc") && enabled("compat") && PerfConfig.bool("aetheris.compat", false) && Runtime.version().feature() >= 22 && !arcFrameRequested();
   }

   public static boolean hudKeepRequested() {
      return hudKeepPossible() && (hudKeepAsked() || Boolean.getBoolean("aetheris.uitest"));
   }

   public static boolean hudKeepPossible() {
      return enabled("hudkeep") && arcFullRequested() && compatRequested();
   }

   public static boolean hudKeepAsked() {
      return Boolean.getBoolean("aetheris.opt.hudkeep") || Boolean.getBoolean("aetheris.diag.hudKeepAB") || Boolean.getBoolean("aetheris.diag.hudKeepCheck");
   }

   public static boolean arcHudRequested() {
      return enabled("arc") && PerfConfig.bool("aetheris.arc", false) && !arcFrameRequested();
   }

   public static boolean arcFrameRequested() {
      String r = System.getProperty("aetheris.renderer", "").trim();
      return "d3d11-frame".equalsIgnoreCase(r) || vkFrameRequested() || arcFullRequested();
   }

   public static boolean arcFullRequested() {
      return arcFullAsked() && RendererCheck.arcUnavailable() == null;
   }

   public static boolean arcFullAsked() {
      return "d3d11".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim()) || autoAsked() || d3d12Asked() || vulkanFullAsked();
   }

   public static boolean autoAsked() {
      return "auto".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim());
   }

   public static boolean d3d12Asked() {
      return "d3d12".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim());
   }

   public static boolean batchAsked(String name) {
      return enabled(name) && arcFullAsked() && !vulkanFullAsked() && PerfConfig.bool("aetheris." + name, false);
   }

   public static boolean vulkanFullAsked() {
      return "vulkan".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim());
   }

   public static boolean vkFrameRequested() {
      return "vk-frame".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim()) || vulkanFullAsked() && arcFullRequested();
   }

   public static boolean texMirrorRequested() {
      return arcFrameRequested()
         && Runtime.version().feature() >= 22
         && enabled("d3d11frame")
         && enabled("texmirror")
         && PerfConfig.bool("aetheris.arcframe.texmirror", true);
   }

   public static boolean arcFrameTerrainRequested() {
      return texMirrorRequested()
         && enabled("matrices")
         && enabled("arcterrain")
         && PerfConfig.bool("aetheris.arcframe.own", true)
         && PerfConfig.bool("aetheris.arcframe.terrain", true);
   }

   public static boolean arcTerrainRequested() {
      return enabled("arc") && enabled("arcterrain") && PerfConfig.bool("aetheris.arcterrain", true) && !arcFrameRequested();
   }

   public static boolean tebakeRequested() {
      return (arcTerrainRequested() || arcFrameTerrainRequested()) && enabled("tebake") && PerfConfig.bool("aetheris.tebake", true);
   }

   public static boolean arcEntityRequested() {
      return arcTerrainRequested() && enabled("arcentity") && PerfConfig.bool("aetheris.arcentity", true);
   }

   public static boolean capFastRequested() {
      return (arcEntityRequested() || arcFrameEntityRequested()) && enabled("capfast") && PerfConfig.bool("aetheris.capfast", true);
   }

   public static boolean cutAllocRequested() {
      return enabled("cutalloc")
         && (
            PerfConfig.bool("aetheris.opt.cutalloc", false)
               || PerfConfig.bool("aetheris.diag.cutallocCheck", false)
               || System.getProperty("aetheris.abshot.opt", "").contains("cutalloc")
         );
   }

   public static boolean tickSceneRequested() {
      return capFastRequested() && Runtime.version().feature() >= 22 && enabled("tickscene") && PerfConfig.bool("aetheris.opt.tickscene", true);
   }

   public static boolean parallelRequested() {
      return capFastRequested() && Runtime.version().feature() >= 22 && enabled("parallel") && PerfConfig.bool("aetheris.parallel", false);
   }

   public static boolean arcFrameEntityRequested() {
      return texMirrorRequested() && enabled("arcentity") && enabled("matrices") && PerfConfig.bool("aetheris.arcframe.entity", true);
   }

   public static boolean arcEntityOnlyRequested() {
      return arcEntityRequested() && enabled("matrices") && PerfConfig.bool("aetheris.arcentity.only", false);
   }

   public static boolean blitSkipRequested() {
      return enabled("presentdefer") && enabled("blitskip") && PerfConfig.bool("aetheris.blitskip", true);
   }

   public static boolean nativeMeshRequested() {
      if (enabled("nativemesh") && PerfConfig.bool("aetheris.opt.nativemesh", true)) {
         int java = Runtime.version().feature();
         if (java < 22) {
            if (!NATIVEMESH_JAVA_LOGGED.getAndSet(true)) {
               LogManager.getLogger("aetheris").info("[nativemesh] off: Java {} has no FFM (needs 22 or later), chunk sections are meshed in Java", java);
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   static String nameOf(String mixinClassName) {
      if (!mixinClassName.startsWith("dev.aetheris.mc189.perf.mixin.")) {
         return null;
      } else {
         String rest = mixinClassName.substring("dev.aetheris.mc189.perf.mixin.".length());
         int dot = rest.indexOf(46);
         return dot > 0 ? rest.substring(0, dot) : null;
      }
   }

   static void markApplied(String name) {
      APPLIED.add(name);
   }

   public static boolean isApplied(String name) {
      return APPLIED.contains(name);
   }

   public static void markUsed(String name) {
      APPLIED.add(name);
   }

   public static List<String> applied() {
      List<String> out = new ArrayList<>(APPLIED);
      Collections.sort(out);
      return out;
   }

   static {
      RendererStart.choice();
   }
}
