package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.ArcOptions;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcShaders;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.arc.api.ArcSwitches;
import dev.aetheris.arc.api.PresentCadence;
import dev.aetheris.bench.BenchReport;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.compat.GlLimits;
import dev.aetheris.mc189.diag.FrameProf;
import dev.aetheris.mc189.diag.FrameTrace;
import dev.aetheris.mc189.diag.GpuProf;
import dev.aetheris.mc189.diag.SlowFrames;
import dev.aetheris.mc189.diag.TerrainOnly;
import dev.aetheris.mc189.diag.ThreadCycles;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.RendererCheck;
import dev.aetheris.mc189.perf.clouds.CloudCull;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.perf.mixin.d3d11frame.EntityRendererD3d11FrameAccessor;
import dev.aetheris.mc189.perf.mixin.d3d11frame.MinecraftD3d11FrameAccessor;
import dev.aetheris.mc189.replay.ExportSize;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.system.WindowsCalls;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.locks.LockSupport;
import java.util.function.ObjIntConsumer;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_94377999;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95265987;
import net.minecraft.unmapped.C_95807626;
import net.minecraft.unmapped.C_63482794.C_03200280;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GLContext;

public final class ArcFrame {
   public static final boolean REQUESTED = Opt.arcFrameRequested();
   private static final boolean VULKAN = Opt.vkFrameRequested();
   private static final String MODE = VULKAN ? "vk-frame" : "d3d11-frame";
   private static boolean twelve;
   private static final boolean GL_COUNT = PerfConfig.bool("aetheris.arcframe.glcount", true);
   private static final boolean TEST = PerfConfig.bool("aetheris.arcframe.test", false);
   private static final boolean CPU_LOG = PerfConfig.bool("aetheris.d3d11.cpulog", FrameProf.ON || GpuProf.ON);
   private static final boolean WORKER_LOG = Boolean.getBoolean("aetheris.diag.worker");
   private static final boolean LOG_SECONDS = PerfConfig.bool(
      "aetheris.log.seconds", CPU_LOG || WORKER_LOG || System.getProperty("aetheris.bench") != null || Boolean.getBoolean("aetheris.uitest")
   );
   private static final LogTurn logTurn = new LogTurn(LOG_SECONDS ? 1 : 60);
   private static double workerCyclesPerNs = -1.0;
   private static final String[] WORKER_OPS = new String[]{
      "begin",
      "submit",
      "end",
      "clear",
      "interval",
      "mark",
      "tex upload",
      "tex update",
      "tex sampler",
      "mesh commit",
      "mesh release",
      "model release",
      "compat release",
      "compat create"
   };
   private static long[] secWorker;
   private static final boolean RELEASE_GL = PerfConfig.bool("aetheris.arcframe.releasegl", false);
   static final boolean OWN = PerfConfig.bool("aetheris.arcframe.own", true);
   private static final boolean TEXVIEW = PerfConfig.bool("aetheris.arcframe.texview", TEST);
   private static final boolean ENTITIES = Opt.arcFrameEntityRequested();
   private static boolean arcTried;
   private static boolean glReleased;
   static boolean labelList;
   private static boolean glSwitching;
   static long glReacquires;
   public static boolean owned;
   public static boolean claimed;
   public static final boolean FULL = Opt.arcFullRequested();
   private static final int AHEAD_MIN = 3;
   private static final int AHEAD_MAX = 16;
   private static final int AHEAD_BUDGET_MS = 2;
   private static int aheadFixed = -1;
   private static int aheadNow;
   private static int deferLogSeconds;
   private static final int EVEN_PACE = PerfConfig.integer("aetheris.arc.evenPace", Runtime.getRuntime().availableProcessors() >= 6 ? 5 : 0);
   private static int ringSlots = 3;
   private static boolean full;
   public static boolean replaced;
   private static boolean lazy;
   static long loadingFrames;
   private static String fallbackReason;
   private static Minecraft mc;
   private static ArcRenderer arc;
   private static ArcHud hud;
   private static long parentHwnd;
   private static PresentCadence cadence;
   private static boolean childShown = true;
   private static boolean inFrame;
   private static long presentIntervalNs;
   private static String policy = "";
   private static ArcFrame.SelfTest test;
   private static RendererSelfTest rendererTest;
   private static ContextCapabilities glCapsAtStart;
   private static final int RING = 4096;
   private static final long[] endNanos = new long[4096];
   private static final boolean[] renderedAt = new boolean[4096];
   private static final boolean[] deferredAt = new boolean[4096];
   private static long reported;
   private static long lostSeen;
   static long loopFrames;
   static long ownedLoops;
   static long framesRendered;
   static long framesSkipped;
   static long framesCounted;
   static long framesDropped;
   static long presents;
   static long glSwapsSkipped;
   static long glSwapsDone;
   private static long presentsAtReset;
   private static long countedAtReset;
   private static long glCallsAtReset;
   private static boolean glCounting;
   static long glCalls;
   private static int glSamplesThisSecond;
   private static final Map<String, Integer> glCallers = new LinkedHashMap<>();
   private static final Map<String, Integer> glCallersSecond = new LinkedHashMap<>();
   private static final StackWalker WALKER = StackWalker.getInstance();
   private static float fogR = 0.5F;
   private static float fogG = 0.7F;
   private static float fogB = 1.0F;
   private static boolean shotWanted;
   public static boolean testTakenEarly;
   public static ObjIntConsumer<byte[]> testBefore;
   private static ArcFrame.FrameSink frameSink;
   private static boolean imagesLeft;
   private static final SinkReadback SINK_READBACK = new SinkReadback();
   private static final boolean DRAW_HIDDEN = !"false".equals(System.getProperty("aetheris.arc.drawhidden"));
   private static boolean drawsHidden;
   private static boolean shotInFlight;
   private static File shotFile;
   private static byte[] shotPixels = new byte[0];
   private static final int[] shotSize = new int[2];
   private static volatile String shotStatus;
   private static volatile long shotStatusUntil;
   static volatile File lastShotWritten;
   static volatile String lastShotError;
   private static long secStart;
   private static long secLoop;
   private static long secOwned;
   private static long secRendered;
   private static long secCounted;
   private static long secPresents;
   private static long secGlCalls;
   private static long secSwapsSkipped;
   private static long secSwapsDone;
   private static ArcStats secStats;
   private static long secEntitySkipped;
   private static long secBlockSkipped;
   private static TextureMirror.Stats secTex;
   private static TextureMirror.Stats texAtReset;
   private static long loopsAtReset;
   private static long resetNanos;
   private static final List<String> lines = new ArrayList<>();
   private static C_43718703 scaled;
   private static int scaledW = -1;
   private static int scaledH = -1;
   private static int scaledGui = -1;
   private static boolean fullscreenAtStart;
   private static boolean failReported;
   private static int[] captured;
   private static final int[] capturedSize = new int[2];
   private static ArcFrame.Pixels pixelsWanted;
   private static ArcFrame.Pixels pixelsInFlight;
   private static int nearLog;
   private static final int NEAR_DEPTH = Math.min(3, PerfConfig.integer("aetheris.d3d11.nearDepth", 1));
   private static long[] secCompat;
   private static long secDropped;
   private static long secApprox;
   private static long secClears;
   private static long secCopies;
   private static long secLoading;
   private static long[] secReplays = new long[2];

   public static long[] sinkTimes() {
      return new long[]{SINK_READBACK.waited, SINK_READBACK.copied};
   }

   public static void frameSink(ArcFrame.FrameSink sink) {
      imagesLeft = imagesLeft | (sink == null && frameSink != null);
      frameSink = sink;
   }

   public static boolean fixedSize(int w, int h) {
      ArcRenderer a = arc;
      if (a == null || inFrame) {
         return false;
      } else if (!a.sceneTarget(w, h, true)) {
         a.sceneTarget(0, 0, true);
         return false;
      } else {
         drawsHidden = a.tune(64, w != 0 && DRAW_HIDDEN ? 1L : 0L) && DRAW_HIDDEN;
         return true;
      }
   }

   public static boolean drawsHidden() {
      return !full() || drawsHidden;
   }

   private ArcFrame() {
   }

   public static boolean active() {
      return arc != null;
   }

   public static ArcRenderer renderer() {
      return arc;
   }

   public static boolean minimise(boolean down) {
      WindowsCalls windows = WindowsCalls.open();
      long hwnd = D3d11Probe.gameHwnd();
      if (windows != null && hwnd != 0L) {
         windows.minimise(hwnd, down);
         return true;
      } else {
         return false;
      }
   }

   public static ArcShaders shaders() {
      ArcRenderer a = arc;
      return a != null && !a.failed() ? a.shaders() : null;
   }

   public static boolean inFrame() {
      return inFrame;
   }

   public static boolean full() {
      return full;
   }

   public static String rendererName() {
      return VULKAN ? "vulkan" : (twelve ? "d3d12" : "d3d11");
   }

   public static String apiName() {
      return VULKAN ? "Vulkan" : (twelve ? "D3D12" : "D3D11");
   }

   public static long glCallsCounted() {
      return glCalls;
   }

   public static String checkLightmapMirror() {
      ArcRenderer a = arc;
      return a != null && TextureMirror.active ? TextureMirrorCheck.checkLightmap(mc, a, false) : "texture mirror not active";
   }

   public static String fallbackReason() {
      return fallbackReason;
   }

   private static void fallback(String why) {
      if (FULL && fallbackReason == null) {
         fallbackReason = why;
      }
   }

   public static void initArc(Minecraft minecraft) {
      if (REQUESTED && arc == null && !arcTried) {
         arcTried = true;
         mc = minecraft;
         int feature = Runtime.version().feature();
         if (feature < 22) {
            AetherisClient.LOGGER.warn("[d3d11frame] Java {} has no FFM (needs 22+): off, rendering with GL", feature);
            fallback("Java " + feature + " (needs 22+)");
         } else {
            long hwnd = D3d11Probe.gameHwnd();
            if (hwnd == 0L) {
               AetherisClient.LOGGER.warn("[d3d11frame] no LWJGL window: off, rendering with GL");
               fallback("no LWJGL window");
            } else {
               ArcOptions o = new ArcOptions();
               o.d3d11 = !VULKAN;
               twelve = FULL && RendererCheck.d3d12();
               o.d3d12 = twelve;
               o.vulkan = VULKAN;
               o.childWindow = true;
               o.nativeWindow = hwnd;
               o.framesInFlight = VULKAN ? Math.max(2, Math.min(8, PerfConfig.integer("aetheris.vk.slots", 8))) : 3 + Math.max(0, Math.min(5, EVEN_PACE));
               ringSlots = o.framesInFlight;
               o.terrain = Opt.arcFrameTerrainRequested();
               o.noIndirect = !PerfConfig.bool("aetheris.arc.indirect", true);
               o.gpuTimers = PerfConfig.bool("aetheris.arc.timers", System.getProperty("aetheris.bench") != null);
               o.entity = ENTITIES;
               o.compat = FULL;
               o.async = !VULKAN && Opt.enabled("asyncrender");
               String dll = System.getProperty("aetheris.arc.dll");
               if (dll != null && !dll.isEmpty()) {
                  o.dllOverride = Path.of(dll);
               }

               o.info = s -> AetherisClient.LOGGER.info(s);
               o.warn = s -> AetherisClient.LOGGER.warn(s);

               ArcRenderer r;
               try {
                  Class<?> factory = Class.forName("dev.aetheris.arc.ArcFactory", true, ArcFrame.class.getClassLoader());
                  if (!o.d3d12) {
                     r = null;
                  } else {
                     ArcRenderer on12 = null;
                     String why = "test: d3d12-late";
                     if (!"d3d12-late".equals(System.getProperty("aetheris.renderer.failtest"))) {
                        try {
                           on12 = (ArcRenderer)factory.getMethod("create", ArcOptions.class).invoke(null, o);
                           if (on12.compat() == null || !on12.sceneTarget(0, 0, true)) {
                              on12.shutdown();
                              on12 = null;
                              why = "it cannot draw a whole frame";
                           }
                        } catch (InvocationTargetException var11) {
                           why = String.valueOf(var11.getCause());
                        }
                     }

                     if (on12 == null) {
                        RendererCheck.noD3d12(why);
                        twelve = o.d3d12 = false;
                     }

                     r = on12;
                  }

                  try {
                     if (r == null) {
                        r = (ArcRenderer)factory.getMethod("create", ArcOptions.class).invoke(null, o);
                     }
                  } catch (InvocationTargetException var12) {
                     if (!o.terrain) {
                        throw var12;
                     }

                     AetherisClient.LOGGER.warn("[d3d11frame] ARC with the terrain pass unavailable ({}): trying without it", String.valueOf(var12.getCause()));
                     o.terrain = false;
                     r = (ArcRenderer)factory.getMethod("create", ArcOptions.class).invoke(null, o);
                  }
               } catch (InvocationTargetException var13) {
                  AetherisClient.LOGGER.warn("[d3d11frame] ARC {} unavailable ({}): rendering with GL", apiName(), String.valueOf(var13.getCause()));
                  fallback("ARC " + apiName() + " unavailable: " + var13.getCause());
                  return;
               } catch (Throwable var14) {
                  AetherisClient.LOGGER.warn("[d3d11frame] ARC {} unavailable ({}): rendering with GL", apiName(), var14.toString());
                  fallback("ARC " + apiName() + " unavailable: " + var14);
                  return;
               }

               if (!r.sceneTarget(0, 0, true)) {
                  AetherisClient.LOGGER.warn("[d3d11frame] no scene target: rendering with GL");
                  fallback("no scene target");
                  r.shutdown();
               } else if (!FULL || r.compat() != null && o.terrain && Opt.texMirrorRequested()) {
                  cadence = new PresentCadence(
                     r::windowRefreshHz, hwnd, Display.getDesktopDisplayMode().getFrequency(), PerfConfig.string("aetheris.arcframe.presenthz")
                  );
                  int refresh = cadence.refreshHz();
                  double hz = cadence.targetHz();
                  presentIntervalNs = cadence.intervalNs();
                  r.presentInterval(presentIntervalNs);
                  policy = presentIntervalNs > 0L
                     ? String.format(Locale.ROOT, "%s: present every %.0f us (%.0f/s), every frame rendered", MODE, presentIntervalNs / 1000.0, hz)
                     : MODE + ": every frame presented";
                  if (!OWN) {
                     policy = MODE + " with own=false: GL draws every frame, ARC only receives mirrored textures";
                  }

                  childShown = !r.setWindow(0L, true);
                  arc = r;
                  PresentOptions.reset();
                  if (r.ringSlots() > 0) {
                     ringSlots = r.ringSlots();
                  }

                  if (FULL) {
                     RendererStatus.describeDevice(r.describe(), VULKAN);
                  }

                  parentHwnd = hwnd;
                  AetherisClient.LOGGER.info("[d3d11frame] {}", r.describe());
                  if (!FULL) {
                     AetherisClient.LOGGER
                        .info(
                           "[d3d11frame] {} (desktop refresh {} Hz); loops without a world or with a screen open render and swap with GL; owned loops draw no world: not game frames",
                           policy,
                           refresh
                        );
                  }

                  if (Opt.texMirrorRequested()) {
                     TextureMirror.init(r);
                  }

                  if (o.terrain && TextureMirror.active) {
                     ArcTerrainBridge.start(minecraft, r);
                  }

                  if (FULL) {
                     startFull(r);
                     if (arc == null) {
                        return;
                     }
                  }

                  secStart = System.nanoTime();
                  secStats = r.stats();
                  secTex = TextureMirror.stats();
               } else {
                  String whyx = r.compat() == null ? "no compat pass" : (!o.terrain ? "no terrain pass" : "texture mirror off");
                  AetherisClient.LOGGER.warn("[d3d11frame] {} renderer: {}: rendering with GL", rendererName(), whyx);
                  fallback(whyx);
                  r.shutdown();
               }
            }
         }
      }
   }

   private static void startFull(ArcRenderer r) {
      boolean failLate = "late".equals(System.getProperty("aetheris.renderer.failtest"));
      if (TextureMirror.active && ArcTerrainBridge.active() && !failLate) {
         glCapsAtStart = GLContext.getCapabilities();
         CompatRecorder.startFull(r.compat(), ArcFrame::lazyFrame);
         TextureMirror.setGlOff(true);
         C_16155876.f_87214299 = false;
         C_16155876.f_55116004 = false;
         full = true;
         String aheadProp = PerfConfig.string("aetheris.renderer.ahead");
         aheadFixed = aheadProp != null && !aheadProp.trim().isEmpty() ? Math.max(0, Integer.parseInt(aheadProp.trim())) : -1;
         int ahead = aheadFixed >= 0 ? aheadFixed : 3;
         aheadNow = ahead > 0 && r.framesAhead(ahead) ? ahead : 0;
         policy = policy.replace(MODE, rendererName())
            + (
               aheadNow == 0
                  ? ""
                  : (aheadFixed >= 0 ? ", at most " + ahead + " frames ahead of the GPU" : ", at most 3-16 frames (about 2 ms) ahead of the GPU")
            )
            + (VULKAN && aheadNow != 0 ? " (and at most " + ringSlots + ", the ring slots)" : "");
         if (!VULKAN) {
            boolean clearDefer = Opt.enabled("d3d11clear") && r.tune(1, 1L);
            boolean aheadFlush = Opt.enabled("aheadflush") && r.tune(2, 1L);
            int deferMode = PerfConfig.integer("aetheris.d3d11.deferDepth", 2);
            boolean deferWanted = Opt.enabled("deferdepth") && deferMode > 0;
            boolean deferSleeps = deferWanted && deferMode == 2 && r.tune(34, 2L);
            boolean deferDepth = deferSleeps || deferWanted && r.tune(34, 1L);
            int blockedMode = Math.min(3, PerfConfig.integer("aetheris.d3d11.deferBlocked", 2));
            boolean deferBlocked = deferDepth && blockedMode > 0 && r.tune(61, blockedMode);
            boolean deferPaced = deferDepth && PerfConfig.integer("aetheris.d3d11.deferGpuPaced", 1) > 0 && r.tune(62, 1L);
            boolean aheadSleep = PerfConfig.integer("aetheris.d3d11.aheadSleep", 0) > 0 && r.tune(35, PerfConfig.integer("aetheris.d3d11.aheadSleep", 0));
            boolean workerLift = PerfConfig.integer("aetheris.threads.worker.lift", 0) > 0 && Runtime.getRuntime().availableProcessors() <= 2 && r.tune(63, 1L);
            boolean alphaDepth = Opt.enabled("alphadepth") && r.tune(4, 1L);
            boolean faceCull = Opt.enabled("facecull") && Boolean.getBoolean("aetheris.opt.facecull") && r.tune(3, 1L);
            boolean labelGroup = Opt.enabled("labelgroup") && r.tune(19, 2L);
            boolean labelBatch = Opt.enabled("labelbatch") && r.tune(20, 2L);
            boolean labelMerge = Opt.enabled("labelmerge") && Boolean.getBoolean("aetheris.opt.labelmerge") && r.tune(41, 1L);
            labelList = Opt.enabled("labellist") && r.tune(65, 1L);
            boolean compatKeys = Opt.enabled("compatkeys") && r.tune(42, 1L);
            boolean holoSkip = HoloSkip.start(CompatRecorder.deferAvailable());
            HudKeep.start(CompatRecorder.deferAvailable());
            boolean labelFaint = Opt.enabled("labelfaint") && Boolean.getBoolean("aetheris.opt.labelfaint") && r.tune(21, 1L);
            boolean cloudFill = Opt.enabled("clouddepthfill") && r.tune(22, 1L);
            boolean keptEqual = Opt.enabled("keptequal") || !r.tune(23, 0L);
            boolean cullOpt = Opt.enabled("terraincull");
            boolean terrainCull = r.tune(25, cullOpt ? 1L : 0L) && cullOpt;
            boolean cutoutPrepass = Boolean.getBoolean("aetheris.opt.cutoutprepass") && r.tune(24, 1L);
            boolean entityShort = Opt.enabled("entityshort") ? !Boolean.getBoolean("aetheris.diag.entityShortCheck") || r.tune(36, 2L) : !r.tune(36, 0L);
            boolean nearDepth = r.tune(37, Opt.enabled("entityneardepth") ? NEAR_DEPTH : 0L) && Opt.enabled("entityneardepth") && NEAR_DEPTH > 0;
            int compositeDraw = PerfConfig.integer("aetheris.d3d11.compositeDraw", 0);
            if (compositeDraw > 0) {
               r.tune(33, compositeDraw);
            }

            int lead = PerfConfig.integer("aetheris.d3d11.asyncLead", 0);
            if (lead > 0) {
               r.tune(5, lead);
            }

            boolean entityMesh = twelve && PerfConfig.integer("aetheris.d3d12.entityMesh", 0) > 0 && r.tune(54, 1L);
            int senderSpin = twelve ? PerfConfig.integer("aetheris.d3d12.sender", 0) : 0;
            boolean sender = senderSpin > 0 && r.tune(50, senderSpin);
            int spare = twelve && !CompatRecorder.deferAvailable() && Runtime.getRuntime().availableProcessors() >= 6 ? 1 : 0;
            boolean busy = twelve && PerfConfig.integer("aetheris.d3d12.busy", spare) > 0 && r.tune(68, 1L);
            boolean aside = twelve && PerfConfig.integer("aetheris.d3d12.presentAside", spare) > 0 && r.tune(69, 1L);
            boolean evenPace = EVEN_PACE > 0 && r.tune(73, EVEN_PACE);
            policy = policy
               + "; opts: asyncrender "
               + (Opt.enabled("asyncrender") ? "on" : "off")
               + ", evenpace "
               + (evenPace ? "on (" + EVEN_PACE + " frames)" : "off")
               + ", d3d11clear "
               + (clearDefer ? "on" : "off")
               + ", aheadflush "
               + (aheadFlush ? "on" : "off")
               + ", deferdepth "
               + (
                  deferDepth
                     ? (deferSleeps ? "on (fence event" : "on (polls")
                        + (deferPaced ? ", while the GPU sets the pace" : "")
                        + (
                           !deferBlocked
                              ? ""
                              : (blockedMode == 3 ? ", wider" : ", wider where Present blocks" + (blockedMode == 2 ? " and on integrated GPUs" : ""))
                        )
                        + ")"
                     : "off"
               )
               + (aheadSleep ? ", frames-ahead wait on the fence event, while the GPU sets the pace" : "")
               + (workerLift ? ", worker raised while waited for" : "")
               + ", alphadepth "
               + (alphaDepth ? "on" : "off")
               + ", facecull "
               + (faceCull ? "on" : "off")
               + ", cloudcull "
               + (CloudCull.ENABLED ? "on" : "off")
               + ", labelgroup "
               + (labelGroup ? "on discrete GPUs" : "off")
               + ", labelbatch "
               + (labelBatch ? "on integrated GPUs" : "off")
               + ", labelfaint "
               + (labelFaint ? "on" : "off")
               + ", labelmerge "
               + (labelMerge ? "on" : "off")
               + ", labellist "
               + (labelList ? "on with the tick scene" : "off")
               + ", compatkeys "
               + (compatKeys ? "on" : "off")
               + ", clouddepthfill "
               + (cloudFill ? "on" : "off")
               + ", keptequal "
               + (keptEqual ? "on" : "off")
               + ", cutoutprepass "
               + (cutoutPrepass ? "on" : "off")
               + ", terraincull "
               + (terrainCull ? "on" : "off")
               + ", entityshort "
               + (entityShort ? "on" : "off")
               + ", entityneardepth "
               + (!nearDepth ? "off" : (NEAR_DEPTH == 1 ? "on integrated GPUs" : (NEAR_DEPTH == 2 ? "on" : "on, checked")))
               + ", entitysort "
               + (EntitySort.ON ? "on integrated GPUs" : "off")
               + ", holoskip "
               + (holoSkip ? "on" : (HoloSkip.ON ? "off (integrated GPU)" : "off"))
               + ", hudkeep "
               + HudKeep.state()
               + ", tilekeep "
               + TileKeep.state()
               + (
                  !twelve
                     ? ""
                     : ", entities by mesh shader "
                        + (entityMesh ? "on" : "off")
                        + ", sending thread "
                        + (busy ? "while recording is the limit" : (sender ? "on (" + senderSpin + " us)" : "off"))
                        + (aside ? ", Present by it" : "")
               );
         }

         AetherisClient.LOGGER.info("[d3d11frame] {}", policy);
         String described = String.valueOf(r.describe());
         int tags = described.indexOf("name tags: ");
         if (tags >= 0) {
            int end = described.indexOf(" | ", tags);
            AetherisClient.LOGGER.info("[d3d11frame] {}", described.substring(tags, end < 0 ? described.length() : end));
         }

         AetherisClient.LOGGER
            .info(
               "[d3d11frame] "
                  + rendererName()
                  + " renderer: every frame drawn by ARC (terrain, entity and compat passes); GL draws and presents nothing; post-processing shaders off"
            );
      } else {
         fallback(failLate ? "test: late" : (!TextureMirror.active ? "texture mirror unavailable" : "terrain pass unavailable"));
         AetherisClient.LOGGER.warn("[d3d11frame] {} renderer: {}: rendering with GL", rendererName(), fallbackReason);
         ArcTerrainBridge.stop();
         TextureMirror.shutdown();
         arc = null;
         r.shutdown();
      }
   }

   private static boolean lazyFrame() {
      ArcRenderer a = arc;
      if (!full || a == null || a.failed() || inFrame) {
         return false;
      } else if (!window(a, true)) {
         return false;
      } else {
         AsyncMode.apply(a);
         WorkerSpin.apply(a);
         SceneEcho.apply(a);
         KeptDepthAb.apply(a);
         MeshAsyncAb.apply(a);
         BatchAb.apply(a);
         CpuAb.apply(a);
         DownSkipAb.apply(a);
         SceneDirectAb.apply(a);
         TuneAb.apply(a);
         FramePriority.apply(a);
         WaitSpins.apply(a);
         PresentOptions.apply(a);
         a.beginFrame();
         if (!a.inFrame()) {
            return false;
         } else {
            inFrame = true;
            owned = true;
            lazy = true;
            if (TextureMirror.active) {
               TextureMirror.flushSamplers();
            }

            return true;
         }
      }
   }

   private static boolean window(ArcRenderer a, boolean own) {
      long hwnd = D3d11Probe.gameHwnd();
      if (hwnd != 0L && hwnd != parentHwnd) {
         if (a.setWindow(hwnd, !own)) {
            AetherisClient.LOGGER.info("[d3d11frame] game window recreated: child moved to the new window");
            parentHwnd = hwnd;
            childShown = own;
            return true;
         } else {
            return false;
         }
      } else {
         if (own != childShown) {
            if (!a.setWindow(0L, !own)) {
               return false;
            }

            childShown = own;
         }

         return true;
      }
   }

   public static void startFullscreen(Minecraft minecraft) {
      fullscreenAtStart = true;
      ((MinecraftD3d11FrameAccessor)minecraft).aetheris$d3d11SetFullscreen(false);
   }

   public static boolean toggleFullscreen() {
      ArcRenderer a = arc;
      if (!full || a == null || inFrame) {
         return false;
      } else if (ExportSize.applied()) {
         return true;
      } else {
         boolean on = !mc.m_57789599();
         long hwnd = D3d11Probe.gameHwnd();
         int[] size = hwnd == 0L ? null : a.windowBorderless(hwnd, on);
         if (size == null) {
            AetherisClient.LOGGER.warn("[d3d11frame] borderless fullscreen {} failed: window unchanged", on ? "on" : "off");
            mc.f_58088711.f_68731069 = mc.m_57789599();
            return true;
         } else {
            MinecraftD3d11FrameAccessor acc = (MinecraftD3d11FrameAccessor)mc;
            acc.aetheris$d3d11SetFullscreen(on);
            mc.f_58088711.f_68731069 = on;
            int w = Math.max(1, size[0]);
            int h = Math.max(1, size[1]);
            AetherisClient.LOGGER.info("[d3d11frame] borderless fullscreen {}: client {}x{}", on ? "on" : "off", w, h);
            if (w != mc.f_31800787 || h != mc.f_74192110) {
               acc.aetheris$d3d11Resize(w, h);
            }

            return true;
         }
      }
   }

   public static void init(Minecraft minecraft) {
      if (REQUESTED) {
         initArc(minecraft);
         if (fullscreenAtStart && !minecraft.m_57789599()) {
            fullscreenAtStart = false;
            minecraft.m_87006267();
         }

         ArcRenderer r = arc;
         if (r != null) {
            if (!full) {
               try {
                  hud = new ArcHud(mc, r, false);
               } catch (RuntimeException var3) {
                  AetherisClient.LOGGER.warn("[d3d11frame] HUD unavailable ({}): clear colour only", var3.toString());
               }
            }

            ArcTerrainBridge.startTileBake(r);
            if (ENTITIES) {
               ArcEntityLoop.initArcFrame();
               ArcEntityBridge.start(mc, r);
            }

            if (TEST && !full) {
               test = new ArcFrame.SelfTest();
            }

            if (full && PerfConfig.bool("aetheris.renderer.test", false)) {
               rendererTest = new RendererSelfTest(mc, r);
            }
         }
      }
   }

   public static ContextCapabilities glCaps() {
      return full && glCapsAtStart != null ? glCapsAtStart : GLContext.getCapabilities();
   }

   public static long presentsTotal() {
      return presents;
   }

   public static long framesRenderedTotal() {
      return framesRendered;
   }

   public static String describeRenderer() {
      ArcRenderer a = arc;
      return a != null && !a.failed() ? String.valueOf(a.describe()) : "";
   }

   public static long refusedCommands() {
      ArcRenderer a = arc;
      return a == null ? 0L : a.refused();
   }

   public static long presentIntervalNanos() {
      return presentIntervalNs;
   }

   public static int framesAheadLimit() {
      return aheadNow;
   }

   public static String countedBy() {
      return VULKAN ? "vk" : (twelve ? "d3d12" : "d3d11");
   }

   static String glCallerSummary() {
      return glCallers.isEmpty() ? "none" : top(glCallers, 4);
   }

   public static void loopStart(long now) {
      ArcRenderer a = arc;
      owned = false;
      if (a == null) {
         claimed = false;
      } else {
         if (inFrame) {
            endFrame();
         }

         loopFrames++;
         if (ArcTerrainBridge.active() && a.failed()) {
            ArcTerrainBridge.onArcFailed();
         }

         pollCompleted();
         pollScreenshot();
         claimed = wantsFrame(a);
         glCounting = claimed && GL_COUNT;
         if (TextureMirror.active && !full) {
            TextureMirror.setGlOff(claimed);
         }

         if (full && a.failed()) {
            failedMidGame(a);
         }

         if (now - secStart >= 1000000000L) {
            logSecond(now);
            if (cadence.poll(parentHwnd)) {
               presentIntervalNs = cadence.intervalNs();
               a.presentInterval(presentIntervalNs);
               AetherisClient.LOGGER.info("[renderer] monitor {} Hz, present target {}/s", cadence.refreshHz(), cadence.targetHz());
            }
         }
      }
   }

   private static boolean wantsFrame(ArcRenderer a) {
      return full ? !a.failed() : OWN && mc.f_26407825 != null && mc.f_70816363 == null && !a.failed();
   }

   private static void failedMidGame(ArcRenderer a) {
      if (!failReported) {
         failReported = true;
         String why = a.deviceGone()
            ? "The graphics driver stopped answering and did not come back for a minute, so the game had to close: please start it again."
            : "ARC " + apiName() + " failed mid-game (the \"[arc] ... failed\" line of the log has the cause)";
         AetherisClient.LOGGER.error("[renderer] effective={} failed: {}", rendererName(), why);
         RendererStatus.failedMidGame(mc, why);
         throw new C_94377999(
            C_95807626.m_88527793(
               new IllegalStateException(a.deviceGone() ? why : why + ": start the game with the " + (twelve ? "DirectX 11" : "OpenGL") + " renderer"),
               "Aetheris " + rendererName() + " renderer"
            )
         );
      }
   }

   public static boolean countsFrames() {
      return arc != null && OWN;
   }

   public static void preRender() {
      ArcRenderer a = arc;
      if (a != null) {
         boolean own = claimed && wantsFrame(a);
         if (inFrame) {
            own = true;
         } else {
            if (!window(a, own)) {
               own = false;
            }

            if (own) {
               if (GpuProf.ON) {
                  GpuProf.beforeFrame(a, mc.f_40149437);
               }

               if (FrameProf.ON) {
                  FrameProf.start("d3d11.beginFrame");
               }

               long tb = FrameTrace.ON ? System.nanoTime() : 0L;
               if (SlowFrames.ON) {
                  SlowFrames.renderer(a);
                  SlowFrames.waitStart();
               }

               AsyncMode.apply(a);
               WorkerSpin.apply(a);
               SceneEcho.apply(a);
               SceneRate.frame(a, mc);
               KeptDepthAb.apply(a);
               MeshAsyncAb.apply(a);
               BatchAb.apply(a);
               CpuAb.apply(a);
               DownSkipAb.apply(a);
               SceneDirectAb.apply(a);
               TuneAb.apply(a);
               FramePriority.apply(a);
               if (NEAR_DEPTH == 3 && ++nearLog % 4000 == 0) {
                  logNearDepth(a);
               }

               WaitSpins.apply(a);
               PresentOptions.apply(a);
               Shaders.beforeFrame();
               a.beginFrame();
               own = a.inFrame();
               if (FrameTrace.ON) {
                  FrameTrace.beginFrame(System.nanoTime() - tb);
               }

               if (SlowFrames.ON) {
                  SlowFrames.waitEnd();
               }

               if (FrameProf.ON) {
                  FrameProf.end();
               }

               if (GpuProf.ON && own) {
                  GpuProf.frameStart();
               }
            }
         }

         if (RELEASE_GL) {
            glContext(!own);
         }

         owned = own;
         replaced = own && !full;
         inFrame = own;
         lazy = false;
         glCounting = glCounting && own;
         if (own) {
            ownedLoops++;
         }

         if (TextureMirror.active) {
            if (!full) {
               TextureMirror.setGlOff(own);
            }

            TextureMirror.flushSamplers();
         }
      }
   }

   public static void displayUpdate() {
      if (full && inFrame) {
         endFrame();
      }
   }

   public static void endFrame() {
      ArcRenderer a = arc;
      if (a != null && inFrame) {
         boolean loading = lazy;
         lazy = false;
         if (loading) {
            owned = false;
         }

         boolean free = SINK_READBACK.free(a, frameSink != null);
         if (shotWanted && !shotInFlight && !loading && free) {
            if (a.requestReadback()) {
               shotInFlight = true;
            } else {
               shotFailed("readback request refused");
            }

            shotWanted = false;
         } else if (pixelsWanted != null && !shotInFlight && !loading && free) {
            if (a.requestReadback()) {
               shotInFlight = true;
               pixelsInFlight = pixelsWanted;
            }

            pixelsWanted = null;
         }

         if (testBefore != null && frameSink != null && !loading && !shotInFlight && free) {
            SINK_READBACK.readNow(a, testBefore);
         }

         ArcFrame.FrameSink to = loading ? null : frameSink;
         int texture = to != null && free && !shotInFlight && !testTakenEarly ? to.texture() : -1;
         long image = -1L;
         if (texture >= 0) {
            if (to.also() != null) {
               SINK_READBACK.readNow(a, to.also());
            }

            image = a.imageTo(texture);
            if (image == -2L) {
               to.texturesLost();
            }
         }

         boolean sink = to != null && !shotInFlight && image == -1L && SINK_READBACK.request(a);
         if (full && to != null && (!sink || testTakenEarly || a.readbackNow())) {
            to.taken();
         }

         inFrame = false;
         if (FrameProf.ON) {
            FrameProf.start("d3d11.endFrame");
         }

         long te = FrameTrace.ON ? System.nanoTime() : 0L;
         if (SlowFrames.ON) {
            SlowFrames.endStart();
         }

         a.endFrame();
         if (SlowFrames.ON) {
            SlowFrames.endEnd();
         }

         if (sink) {
            SINK_READBACK.deliver(a, frameSink);
         } else if (image > 0L) {
            to.textured(image);
         } else if (image == 0L) {
            to.notRendered();
         }

         if (imagesLeft) {
            imagesLeft = false;
            a.closeImages();
         }

         if (frameSink != null && !loading) {
            frameSink.between(a);
         }

         long end = System.nanoTime();
         if (FrameTrace.ON && !loading) {
            int fl = a.lastFrameFlags();
            FrameTrace.frame(end, end - te, 0L, ((fl & 1) != 0 ? 1 : 0) | ((fl & 2) != 0 ? 2 : 0));
         }

         if (FrameProf.ON) {
            FrameProf.end();
         }

         long n = a.framesEnded();
         if (n > 0L) {
            int flags = a.lastFrameFlags();
            if (GpuProf.ON) {
               GpuProf.afterDisplayUpdate(n, (flags & 1) != 0);
            }

            boolean rendered = (flags & 2) == 0;
            boolean deferred = (flags & 4) != 0;
            int k = (int)(n - 1L & 4095L);
            endNanos[k] = end;
            renderedAt[k] = rendered && !loading;
            deferredAt[k] = deferred;
            if (loading) {
               loadingFrames++;
            } else if (rendered) {
               if (!deferred) {
                  framesRendered++;
               }
            } else {
               framesSkipped++;
               if (full) {
                  LockSupport.parkNanos(2000000L);
               }
            }

            if (!deferred && (flags & 1) != 0) {
               presents++;
            }

            if (!deferred && (flags & 8) != 0) {
               TickScene.refusedList();
            }
         }
      }
   }

   static String lostWhy(String described) {
      for (String part : String.valueOf(described).split(" \\| ")) {
         if (part.startsWith("device lost: ")) {
            return part;
         }
      }

      return "device not lost";
   }

   private static void pollCompleted() {
      long done = arc.framesCompleted();
      if (done >= 0L) {
         long ended = arc.framesEnded();
         done = Math.min(done, ended);
         if (done > reported) {
            long lost = arc.framesLost();
            boolean drop = lost != lostSeen;
            if (drop) {
               AetherisClient.LOGGER
                  .warn(
                     "[d3d11frame] {} frame(s) lost with the device: frames {}..{} are not counted. {}",
                     lost - lostSeen,
                     reported,
                     done - 1L,
                     lostWhy(arc.describe())
                  );
               lostSeen = lost;
            }

            if (done - reported > 4096L) {
               framesDropped = framesDropped + (done - reported - 4096L);
               reported = done - 4096L;
            }

            for (long i = reported; i < done; i++) {
               int k = (int)(i & 4095L);
               if (deferredAt[k]) {
                  int f = arc.frameFlags(i);
                  if (f >= 0 && (f & 1) != 0) {
                     presents++;
                  }

                  if (f >= 0 && (f & 8) != 0) {
                     TickScene.refusedList();
                  }

                  if (renderedAt[k]) {
                     if (f < 0) {
                        framesDropped++;
                        continue;
                     }

                     if ((f & 2) != 0) {
                        framesSkipped++;
                        continue;
                     }

                     framesRendered++;
                  }
               }

               if (renderedAt[k]) {
                  if (drop) {
                     framesDropped++;
                  } else {
                     framesCounted++;
                     AetherisClient.onRenderedFrame(endNanos[k], -1L);
                  }
               }
            }

            reported = done;
         }
      }
   }

   public static void drain() {
      if (arc != null) {
         pollCompleted();
      }
   }

   public static void fogColour(float r, float g, float b) {
      fogR = GlLimits.unit(r);
      fogG = GlLimits.unit(g);
      fogB = GlLimits.unit(b);
   }

   public static void scene() {
      arc.clearColor(fogR, fogG, fogB, 1.0F);
   }

   static int lightmapGlName() {
      return ((EntityRendererD3d11FrameAccessor)mc.f_19113424).aetheris$d3d11Lightmap().m_94041999();
   }

   public static void hud() {
      if (!TerrainOnly.ON) {
         if (TEXVIEW && TextureMirror.active) {
            try {
               hudOnly();
            } finally {
               TextureMirrorCheck.drawView(mc, arc, Display.getWidth(), Display.getHeight());
            }
         } else {
            hudOnly();
         }
      }
   }

   private static void hudOnly() {
      if (hud != null) {
         String status = shotStatus;
         if (status != null && System.nanoTime() > shotStatusUntil) {
            shotStatus = null;
            status = null;
         }

         if (status != null) {
            lines.add(status);
            hud.render(AetherisClient.core().modules.getHudModules(), resolution(), lines, true);
            lines.remove(lines.size() - 1);
         } else {
            hud.render(AetherisClient.core().modules.getHudModules(), resolution(), lines, true);
         }
      }
   }

   private static C_43718703 resolution() {
      if (scaled == null || scaledW != mc.f_31800787 || scaledH != mc.f_74192110 || scaledGui != mc.f_58088711.f_16434998) {
         scaled = new C_43718703(mc);
         scaledW = mc.f_31800787;
         scaledH = mc.f_74192110;
         scaledGui = mc.f_58088711.f_16434998;
      }

      return scaled;
   }

   public static boolean skipGlSwap() {
      if (!owned && !full) {
         glSwapsDone++;
         return false;
      } else {
         glSwapsSkipped++;
         return true;
      }
   }

   private static void glContext(boolean current) {
      if (current == glReleased && !glSwitching) {
         glSwitching = true;

         try {
            if (current) {
               Display.makeCurrent();
            } else {
               Display.releaseContext();
            }

            glReleased = !current;
         } catch (Exception var5) {
            AetherisClient.LOGGER.warn("[d3d11frame] releasegl: could not {} the GL context: {}", current ? "acquire" : "release", var5.toString());
         } finally {
            glSwitching = false;
         }
      }
   }

   public static void glCall() {
      if (glReleased && !glSwitching) {
         glReacquires++;
         glContext(true);
      }

      if (glCounting) {
         glCalls++;
         if (glSamplesThisSecond < 16) {
            glSamplesThisSecond++;
            String where = WALKER.walk(
               s -> s.filter(f -> !f.getClassName().startsWith("org.lwjgl.") && !f.getClassName().equals(ArcFrame.class.getName()))
                  .limit(4L)
                  .map(f -> f.getClassName().substring(f.getClassName().lastIndexOf(46) + 1) + "." + f.getMethodName() + ":" + f.getLineNumber())
                  .collect(Collectors.joining(" <- "))
            );
            glCallers.merge(where, 1, Integer::sum);
            glCallersSecond.merge(where, 1, Integer::sum);
         }
      }
   }

   public static C_95231345 screenshot(File gameDirectory, String name) {
      File dir = new File(gameDirectory, "screenshots");
      dir.mkdir();
      if (screenshotBusy()) {
         return new C_52592795("screenshot.failure", "a screenshot is still being saved");
      } else {
         File file = name == null ? Screenshots.claimName(dir, new Date()) : new File(dir, name);
         shotFile = file;
         shotWanted = true;
         C_69136080 link = new C_69136080(file.getName());
         link.m_07293437().m_77998104(new C_63482794(C_03200280.f_59553737, file.getAbsolutePath()));
         link.m_07293437().m_91270562(true);
         return new C_52592795("screenshot.success", link);
      }
   }

   public static boolean requestCapture() {
      if (arc != null && full && !shotWanted && !shotInFlight) {
         captured = null;
         shotFile = null;
         shotWanted = true;
         return true;
      } else {
         return false;
      }
   }

   public static int[] takeCapture(int[] size) {
      int[] px = captured;
      if (px != null) {
         captured = null;
         size[0] = capturedSize[0];
         size[1] = capturedSize[1];
      }

      return px;
   }

   public static boolean requestPixels(ArcFrame.Pixels to) {
      if (arc != null && full && !shotWanted && !shotInFlight && pixelsWanted == null && frameSink == null) {
         pixelsWanted = to;
         return true;
      } else {
         return false;
      }
   }

   public static boolean screenshotWaits() {
      return shotWanted && shotFile != null;
   }

   public static boolean screenshotBusy() {
      return shotWanted || shotInFlight && pixelsInFlight == null;
   }

   private static void logNearDepth(ArcRenderer a) {
      String d = String.valueOf(a.describe());
      StringBuilder s = new StringBuilder();

      for (int at = d.indexOf("near depth"); at >= 0; at = d.indexOf("near depth", at + 1)) {
         int end = d.indexOf(" | ", at);
         s.append(s.length() == 0 ? "" : "; ").append(d, at, end < 0 ? d.length() : end);
      }

      AetherisClient.LOGGER.info("[arc] {}", s);
   }

   public static boolean abTune(String opt, boolean on) {
      ArcRenderer a = arc;
      if (a != null && FULL && !inFrame) {
         int key = "d3d11clear".equals(opt)
            ? 1
            : (
               "aheadflush".equals(opt)
                  ? 2
                  : (
                     "deferdepth".equals(opt)
                        ? 34
                        : (
                           "alphadepth".equals(opt)
                              ? 4
                              : (
                                 "facecull".equals(opt)
                                    ? 3
                                    : (
                                       "keptdepth".equals(opt)
                                          ? 15
                                          : (
                                             "keptequal".equals(opt)
                                                ? 23
                                                : (
                                                   "cutoutprepass".equals(opt)
                                                      ? 24
                                                      : (
                                                         "terraincull".equals(opt)
                                                            ? 25
                                                            : (
                                                               "terraingpu".equals(opt)
                                                                  ? 27
                                                                  : (
                                                                     "labeldirect".equals(opt)
                                                                        ? 28
                                                                        : (
                                                                           "labelgpu".equals(opt)
                                                                              ? 29
                                                                              : (
                                                                                 "labelgroup".equals(opt)
                                                                                    ? 19
                                                                                    : (
                                                                                       "labelmerge".equals(opt)
                                                                                          ? 41
                                                                                          : (
                                                                                             "labellist".equals(opt)
                                                                                                ? 65
                                                                                                : (
                                                                                                   "compatkeys".equals(opt)
                                                                                                      ? 42
                                                                                                      : (
                                                                                                         "clouddepthfill".equals(opt)
                                                                                                            ? 22
                                                                                                            : (
                                                                                                               "fewinputs".equals(opt)
                                                                                                                  ? 80
                                                                                                                  : (
                                                                                                                     "terrainseen".equals(opt)
                                                                                                                        ? 81
                                                                                                                        : (
                                                                                                                           "terrainplain".equals(opt)
                                                                                                                              ? 82
                                                                                                                              : (
                                                                                                                                 "entityshort".equals(opt)
                                                                                                                                    ? 36
                                                                                                                                    : 0
                                                                                                                              )
                                                                                                                        )
                                                                                                                  )
                                                                                                            )
                                                                                                      )
                                                                                                )
                                                                                          )
                                                                                    )
                                                                              )
                                                                        )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
         return "entityneardepth".equals(opt) ? a.tune(37, on ? Math.max(1, NEAR_DEPTH) : 0L) : key != 0 && a.tune(key, on ? 1L : 0L);
      } else {
         return false;
      }
   }

   private static void pollScreenshot() {
      if (shotInFlight) {
         int r = arc.pollReadback(shotPixels, shotSize);
         if (r == -1) {
            shotPixels = new byte[shotSize[0] * shotSize[1] * 4];
            r = arc.pollReadback(shotPixels, shotSize);
         }

         if (r != 0) {
            shotInFlight = false;
            ArcFrame.Pixels to = pixelsInFlight;
            pixelsInFlight = null;
            if (to != null) {
               byte[] mine = shotPixels;
               shotPixels = new byte[0];
               if (r == 1) {
                  to.take(mine, shotSize[0], shotSize[1]);
               }
            } else if (r != 1) {
               shotFailed("readback failed (" + r + ")");
            } else {
               int w = shotSize[0];
               int h = shotSize[1];
               if (shotFile != null) {
                  byte[] px = shotPixels;
                  shotPixels = new byte[0];
                  File file = shotFile;
                  Screenshots.submit(() -> writePng(px, w, h, file));
               } else {
                  int[] argb = new int[w * h];
                  byte[] b = shotPixels;
                  int i = 0;

                  for (int o = 0; i < argb.length; o += 4) {
                     argb[i] = 0xFF000000 | (b[o] & 255) << 16 | (b[o + 1] & 255) << 8 | b[o + 2] & 255;
                     i++;
                  }

                  capturedSize[0] = w;
                  capturedSize[1] = h;
                  captured = argb;
               }
            }
         }
      }
   }

   private static void writePng(byte[] rgba, int w, int h, File file) {
      try {
         int[] argb = new int[w * h];
         int i = 0;

         for (int o = 0; i < argb.length; o += 4) {
            argb[i] = (rgba[o] & 255) << 16 | (rgba[o + 1] & 255) << 8 | rgba[o + 2] & 255;
            i++;
         }

         BufferedImage img = new BufferedImage(w, h, 1);
         img.setRGB(0, 0, w, h, argb, 0, w);
         Screenshots.writePng(img, file);
         AetherisClient.LOGGER.info("[d3d11frame] screenshot {} ({}x{}, read back from the {} scene target)", file, w, h, apiName());
         lastShotWritten = file;
         status("Saved screenshot as " + file.getName());
      } catch (RuntimeException | IOException var7) {
         AetherisClient.LOGGER.warn("[d3d11frame] could not write {}: {}", file, var7.toString());
         lastShotError = var7.toString();
         status("Couldn't save screenshot: " + var7);
      }
   }

   private static void shotFailed(String why) {
      AetherisClient.LOGGER.warn("[d3d11frame] screenshot failed: {}", why);
      lastShotError = why;
      Screenshots.unclaim(shotFile);
      status("Couldn't save screenshot: " + why);
   }

   private static void status(String text) {
      shotStatus = text;
      shotStatusUntil = System.nanoTime() + 5000000000L;
   }

   private static void logSecond(long now) {
      boolean snap = ArcSwitches.statSnap;
      long t0 = CpuAb.AB ? System.nanoTime() : 0L;
      ArcStats s = !snap ? arc.stats() : (ArcRow.takesSnapshots() ? ArcRow.newest() : arc.statsSnapshot());
      long[] compatStats = null;
      if (full) {
         ArcCompat c = arc.compat();
         compatStats = c == null ? null : (snap ? (s != null ? s.compat : null) : c.stats());
      }

      if (CpuAb.AB) {
         CpuAb.statRead(System.nanoTime() - t0);
      }

      if (s == null) {
         s = secStats;
      }

      ArcStats o = secStats;
      double secs = (now - secStart) / 1.0E9;
      boolean log = logTurn.next();
      long pres = s.presents - o.presents;
      long presNs = s.presentNs - o.presentNs;
      if (pres < 0L || presNs < 0L) {
         pres = s.presents;
         presNs = s.presentNs;
         o = new ArcStats();
      }

      double presentUs = pres > 0L ? presNs / 1000.0 / pres : 0.0;
      double waitUs = pres > 0L ? (s.presentWaitNs - o.presentWaitNs) / 1000.0 / pres : 0.0;
      long loop = loopFrames - secLoop;
      long own = ownedLoops - secOwned;
      long rendered = framesRendered - secRendered;
      long counted = framesCounted - secCounted;
      long gl = glCalls - secGlCalls;
      if (log) {
         String callers = glCallersSecond.isEmpty() ? "" : " | GL callers: " + top(glCallersSecond, 4);
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[d3d11frame] sec %.2f: loop %d (owned %d), %s frames rendered %d, confirmed complete %d, presents %d (Present %.1f us avg, %.1f us max, latency wait %.1f us/present), GL calls in owned loops %d, GL swaps skipped %d / done %d%s",
                  secs,
                  loop,
                  own,
                  countedBy(),
                  rendered,
                  counted,
                  presents - secPresents,
                  presentUs,
                  s.presentMaxNs / 1000.0,
                  waitUs,
                  gl,
                  glSwapsSkipped - secSwapsSkipped,
                  glSwapsDone - secSwapsDone,
                  (full ? ", frames ahead " + (VULKAN ? Math.min(aheadNow, ringSlots) : aheadNow) : "") + callers
               )
            );
      }

      if (full) {
         logCompatSecond(secs, compatStats, log);
      }

      if (CPU_LOG && s.frames > o.frames) {
         double f = s.frames - o.frames;
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[d3d11frame] cpu sec %.2f: %d ARC frames; native us/frame: acquire %.2f (ahead waits %d, %.2f), collect %.2f, begin %.2f, submit %.2f (terrain %.2f, entity %.2f), end %.2f (Present %.2f, latency wait %.2f), textures %.2f; GPU frames timed %d",
                  secs,
                  (long)f,
                  (s.cpuAcquireNs - o.cpuAcquireNs) / 1000.0 / f,
                  s.ringWaits - o.ringWaits,
                  (s.ringWaitNs - o.ringWaitNs) / 1000.0 / f,
                  (s.cpuCollectNs - o.cpuCollectNs) / 1000.0 / f,
                  (s.cpuBeginNs - o.cpuBeginNs) / 1000.0 / f,
                  (s.cpuSubmitNs - o.cpuSubmitNs) / 1000.0 / f,
                  (s.terrainCpuNs - o.terrainCpuNs) / 1000.0 / f,
                  (s.entityCpuNs - o.entityCpuNs) / 1000.0 / f,
                  (s.cpuEndNs - o.cpuEndNs) / 1000.0 / f,
                  (s.presentNs - o.presentNs) / 1000.0 / f,
                  (s.presentWaitNs - o.presentWaitNs) / 1000.0 / f,
                  (s.texCpuNs - o.texCpuNs) / 1000.0 / f,
                  s.gpuFrames - o.gpuFrames
               )
            );
      }

      if (WORKER_LOG) {
         logWorkerSecond(secs);
      }

      if (CPU_LOG && full && !VULKAN && ++deferLogSeconds >= 10) {
         deferLogSeconds = 0;
         String d = String.valueOf(arc.describe());
         int at = twelve ? 0 : d.indexOf("deferdepth: ");
         if (at >= 0) {
            AetherisClient.LOGGER.info("[d3d11frame] {}", d.substring(at));
         }
      }

      long framesPerSecond = Math.round(counted / secs);
      if (full) {
         RendererStatus.updateRates(framesPerSecond, Math.round((presents - secPresents) / secs));
      }

      if (full && aheadFixed < 0 && aheadNow > 0) {
         int want = (int)Math.max(3L, Math.min(16L, framesPerSecond * 2L / 1000L));
         if (!VULKAN) {
            want = cadence.limitAhead(framesPerSecond, want, 3);
         }

         if (want != aheadNow && arc.framesAhead(want)) {
            aheadNow = want;
         }
      }

      lines.clear();
      lines.add(
         VULKAN
            ? "Aetheris Vulkan frame (M3 step V2, dev): "
               + (ArcWorld.terrain() ? "terrain + " : "no terrain, ")
               + (ENTITIES ? "ARC entities + " : "")
               + "HUD only - the FPS counter shows Vulkan frames, not game FPS"
            : (
               ArcWorld.terrain() && ENTITIES
                  ? "Aetheris D3D11 frame (M3 step 4, dev): terrain + ARC entities + HUD only - the FPS counter shows D3D11 frames, not game FPS"
                  : (
                     ArcWorld.terrain()
                        ? "Aetheris D3D11 frame (M3 step 3, dev): terrain + HUD only - the FPS counter shows D3D11 frames, not game FPS"
                        : (
                           ENTITIES
                              ? "Aetheris D3D11 frame (M3 step 4, dev): entities only, no terrain - the FPS counter shows D3D11 frames, not game FPS"
                              : "Aetheris D3D11 frame (M3 step 1, dev): no world drawn - the FPS counter shows D3D11 frames, not game FPS"
                        )
                  )
            )
      );
      if (ENTITIES) {
         long ef = s.entityPasses - o.entityPasses;
         long ent = s.entityInstances - o.entityInstances;
         long eskip = ArcEntityLoop.skipped - secEntitySkipped;
         long bskip = ArcEntityLoop.skippedBlockEntities - secBlockSkipped;
         if (log) {
            AetherisClient.LOGGER
               .info(
                  String.format(
                     Locale.ROOT,
                     "[d3d11frame] entities sec %.2f: %d passes, %.1f instances / %.1f draws per pass, %.1f entities skipped per pass (last: %s), %.1f block entities skipped per pass, entity GPU %.1f us/frame",
                     secs,
                     ef,
                     (double)ent / Math.max(1L, ef),
                     (double)(s.entityDraws - o.entityDraws) / Math.max(1L, ef),
                     (double)eskip / Math.max(1L, ef),
                     ArcEntityLoop.lastSkipped,
                     (double)bskip / Math.max(1L, ef),
                     s.gpuFrames > o.gpuFrames ? (s.entityGpuNs - o.entityGpuNs) / 1000.0 / (s.gpuFrames - o.gpuFrames) : -1.0
                  )
               );
         }

         lines.add(
            String.format(Locale.ROOT, "entity pass: %.0f instances, %.0f skipped per frame", (double)ent / Math.max(1L, ef), (double)eskip / Math.max(1L, ef))
         );
         secEntitySkipped = ArcEntityLoop.skipped;
         secBlockSkipped = ArcEntityLoop.skippedBlockEntities;
      }

      lines.add(
         String.format(
            Locale.ROOT,
            "loop %d/s  %s frames %d/s  presents %d/s  Present %.1f us",
            Math.round(loop / secs),
            countedBy(),
            Math.round(counted / secs),
            Math.round((presents - secPresents) / secs),
            presentUs
         )
      );
      lines.add(
         String.format(Locale.ROOT, "GL calls in owned loops %d/s  GL swaps %d/s", Math.round(gl / secs), Math.round((glSwapsDone - secSwapsDone) / secs))
      );
      if (TextureMirror.active) {
         TextureMirror.Stats t = TextureMirror.stats();
         TextureMirror.Stats p = secTex;
         long nativeNs = s.texCpuNs - o.texCpuNs;
         if (log) {
            AetherisClient.LOGGER
               .info(
                  "[texmirror] sec {}: {}, native texture calls {} us/frame",
                  String.format(Locale.ROOT, "%.2f", secs),
                  TextureMirror.describe(p, t, secs, loop),
                  String.format(Locale.ROOT, "%.2f", nativeNs / 1000.0 / Math.max(1L, loop))
               );
         }

         if (TEST || TEXVIEW) {
            lines.add(
               String.format(
                  Locale.ROOT,
                  "mirrored textures %d (%.1f MiB)  uploads %d/s, %d to D3D11 only  resyncs %d",
                  t.live,
                  t.liveBytes / 1048576.0,
                  Math.round((t.uploads - p.uploads) / secs),
                  t.glOffUploads - p.glOffUploads,
                  t.resyncs - p.resyncs
               )
            );
         }

         secTex = t;
      }

      glCallersSecond.clear();
      glSamplesThisSecond = 0;
      secStats = s;
      secStart = now;
      secLoop = loopFrames;
      secOwned = ownedLoops;
      secRendered = framesRendered;
      secCounted = framesCounted;
      secPresents = presents;
      secGlCalls = glCalls;
      secSwapsSkipped = glSwapsSkipped;
      secSwapsDone = glSwapsDone;
   }

   private static void logWorkerSecond(double secs) {
      long[] w = arc.workerStats();
      if (w != null) {
         int cyclesAt = 4 + 3 * WORKER_OPS.length;
         if (workerCyclesPerNs < 0.0) {
            boolean on = w.length > cyclesAt && arc.tune(60, 1L);
            workerCyclesPerNs = on ? ThreadCycles.perNanosecond(5) : 0.0;
            AetherisClient.LOGGER
               .info(String.format(Locale.ROOT, "[d3d11frame] worker cycles %s (%.3f per ns)", on ? "counted" : "not available", workerCyclesPerNs));
         }

         boolean ran = workerCyclesPerNs > 0.0 && secWorker != null && secWorker.length > cyclesAt && w.length > cyclesAt;
         long[] p = secWorker != null && secWorker[1] <= w[1] && secWorker[3] <= w[3] ? secWorker : new long[w.length];
         secWorker = w;
         StringBuilder b = new StringBuilder();
         long busy = 0L;
         long longest = 0L;
         String longestOp = "";

         for (int op = 1; op <= WORKER_OPS.length; op++) {
            int i = 4 + 3 * (op - 1);
            long n = w[i] - p[i];
            long ns = w[i + 1] - p[i + 1];
            busy += ns;
            if (w[i + 2] > longest) {
               longest = w[i + 2];
               longestOp = WORKER_OPS[op - 1];
            }

            if (n > 0L && ns >= 100000L) {
               b.append(String.format(Locale.ROOT, ", %s %d %.1f ms (max %.1f)", WORKER_OPS[op - 1], n, ns / 1000000.0, w[i + 2] / 1000000.0));
               if (ran) {
                  int y = cyclesAt + 2 * (op - 1);
                  b.append(
                     String.format(
                        Locale.ROOT, " ran %.1f (max ran %.1f)", (w[y] - p[y]) / workerCyclesPerNs / 1000000.0, w[y + 1] / workerCyclesPerNs / 1000000.0
                     )
                  );
               }
            }
         }

         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[d3d11frame] worker sec %.2f: busy %.1f ms, longest task %s %.1f ms; ring full waits %d (%.1f ms), frame lead waits %d (%.1f ms)%s",
                  secs,
                  busy / 1000000.0,
                  longestOp,
                  longest / 1000000.0,
                  w[0] - p[0],
                  (w[1] - p[1]) / 1000000.0,
                  w[2] - p[2],
                  (w[3] - p[3]) / 1000000.0,
                  b
               )
            );
      }
   }

   private static void logCompatSecond(double secs, long[] cs, boolean log) {
      if (cs != null) {
         long[] p = secCompat != null && secCompat[0] <= cs[0] ? secCompat : new long[cs.length];
         long dropped = CompatRecorder.droppedTotal();
         long approx = CompatRecorder.approximatedTotal();
         long clears = CompatRecorder.clearsTotal();
         long copies = CompatRecorder.copiesTotal();
         String reasons = log ? CompatRecorder.takeReasons() : "";
         long[] replays = CompatRecorder.lateSkyReplays();
         String late = log && cs.length > 10 && cs[9] > p[9]
            ? String.format(
               Locale.ROOT,
               "; late sky kept %d, lost %d, replays %d late %d early (%d depth fills)",
               cs[9] - p[9],
               cs[10] - p[10],
               replays[0] - secReplays[0],
               replays[1] - secReplays[1],
               cs.length > 14 ? cs[14] - p[14] : 0L
            )
            : "";
         if (log) {
            AetherisClient.LOGGER
               .info(
                  String.format(
                     Locale.ROOT,
                     "[compat] sec %.2f: %d passes, %d draws (%d mesh), %d API draws, %d vertices; dropped %d, approximated %d, clears %d, copies %d; loading-screen frames %d; native %.1f us/s%s%s",
                     secs,
                     cs[0] - p[0],
                     cs[1] - p[1],
                     cs[2] - p[2],
                     cs[4] - p[4],
                     cs[3] - p[3],
                     dropped - secDropped,
                     approx - secApprox,
                     clears - secClears,
                     copies - secCopies,
                     loadingFrames - secLoading,
                     (cs[7] - p[7]) / 1000.0 / Math.max(secs, 0.001),
                     late,
                     reasons.isEmpty() ? "" : " | " + reasons
                  )
               );
         }

         secReplays = replays;
         secCompat = cs;
         secDropped = dropped;
         secApprox = approx;
         secClears = clears;
         secCopies = copies;
         secLoading = loadingFrames;
      }
   }

   private static String top(Map<String, Integer> m, int n) {
      return m.entrySet()
         .stream()
         .sorted((a, b) -> b.getValue() - a.getValue())
         .limit(n)
         .map(e -> e.getValue() + "x " + e.getKey())
         .collect(Collectors.joining("; "));
   }

   public static ArcStats traceStats() {
      ArcRenderer a = arc;
      return a == null ? null : a.stats();
   }

   public static boolean terrainByPage(boolean on) {
      ArcRenderer a = arc;
      return a != null && a.tune(59, on ? 1L : 0L);
   }

   public static int groups() {
      return InstanceGroups.count();
   }

   public static void resetStats() {
      if (arc != null) {
         arc.resetStats();
         ArcTerrainBridge.resetStats();
         ArcEntityBridge.resetStats();
         secStats = arc.stats();
         presentsAtReset = presents;
         countedAtReset = framesCounted;
         glCallsAtReset = glCalls;
         texAtReset = TextureMirror.stats();
         loopsAtReset = loopFrames;
         resetNanos = System.nanoTime();
      }
   }

   public static void fillTexMirrorReport(BenchReport report) {
      if (TextureMirror.active && texAtReset != null) {
         TextureMirror.Stats a = texAtReset;
         TextureMirror.Stats b = TextureMirror.stats();
         ArcStats s = arc.stats();
         long loops = Math.max(1L, loopFrames - loopsAtReset);
         double secs = Math.max(1.0E-9, (System.nanoTime() - resetNanos) / 1.0E9);
         report.texMirror = (
               OWN
                  ? "owned loops (GL off) where D3D11 owns the frame, transition otherwise"
                  : "transition (own=false): GL draws, every upload also goes to ARC"
            )
            + " | "
            + TextureMirror.describe(a, b, secs, loops);
         report.texMirrorUploadsPerSec = (b.uploads - a.uploads) / secs;
         report.texMirrorUploadKiBPerSec = (b.uploadBytes - a.uploadBytes) / 1024.0 / secs;
         report.texMirrorJavaUsPerFrame = (b.uploadNs - a.uploadNs + (b.samplerNs - a.samplerNs)) / 1000.0 / loops;
         report.texMirrorNativeUsPerFrame = s.texCpuNs / 1000.0 / loops;
         report.texMirrorJavaUsPerSec = (b.uploadNs - a.uploadNs + (b.samplerNs - a.samplerNs)) / 1000.0 / secs;
         report.texMirrorGlOffUploads = b.glOffUploads - a.glOffUploads;
         report.texMirrorResyncMs = (b.resyncNs - a.resyncNs) / 1000000.0;
         report.texMirrorTextures = b.live;
         report.texMirrorMiB = b.liveBytes / 1048576.0;
      }
   }

   public static void fillReport(BenchReport report) {
      ArcRenderer a = arc;
      ArcStats s = a.stats();
      long frames = Math.max(1L, s.frames);
      report.framesCountedBy = VULKAN
         ? "vk-timeline (M3 step V2 vk-frame: "
            + (ArcWorld.terrain() ? "terrain + " : "no terrain, ")
            + (ENTITIES ? "ARC entities + " : "")
            + "HUD only, not game frames)"
         : (
            ArcWorld.terrain()
               ? "d3d11-query (M3 step 3 d3d11-frame: terrain + HUD only, not game frames)"
               : "d3d11-query (M3 step 1 d3d11-frame: no world drawn, not game frames)"
         );
      ArcTerrainBridge.fillReport(report, s, frames);
      report.presents = presents - presentsAtReset;
      report.presentDefer = policy;
      report.swapUsPerPresent = s.presents > 0L ? s.presentNs / 1000.0 / s.presents : 0.0;
      report.arcBackend = a.failed() ? a.backendId() + " (failed)" : a.backendId();
      report.arcDescription = a.describe()
         + String.format(
            Locale.ROOT,
            " | owned loops: GL calls %d, Present max %.1f us, latency wait %.1f us/present, frames skipped %d, confirmed %d, dropped (lost) %d",
            glCalls - glCallsAtReset,
            s.presentMaxNs / 1000.0,
            s.presents > 0L ? s.presentWaitNs / 1000.0 / s.presents : 0.0,
            s.skippedFrames,
            framesCounted - countedAtReset,
            framesDropped
         )
         + (RELEASE_GL ? " | releasegl: GL context released in owned frames, re-acquired " + glReacquires + " times" : "");
      report.arcFrames = s.frames;
      report.arcNativeCpuUsPerFrame = s.nativeCpuNs / 1000.0 / frames;
      report.arcRingWaits = s.ringWaits;
      report.arcDraws = s.draws;
      report.arcQuads = s.quads;
      report.arcDroppedQuads = s.droppedQuads;
      report.arcHudFallbacks = hud != null ? hud.fallbacks() : 0L;
      report.arcNativeBreakdownUs = new double[]{
         s.cpuAcquireNs / 1000.0 / frames,
         s.cpuCollectNs / 1000.0 / frames,
         s.cpuBeginNs / 1000.0 / frames,
         s.cpuSubmitNs / 1000.0 / frames,
         s.cpuEndNs / 1000.0 / frames
      };
      if (ENTITIES) {
         report.framesCountedBy = VULKAN
            ? report.framesCountedBy
            : (
               ArcWorld.terrain()
                  ? "d3d11-query (M3 step 4 d3d11-frame: terrain + ARC entities + HUD only, not game frames)"
                  : "d3d11-query (M3 step 4 d3d11-frame: entities only, no terrain, not game frames)"
            );
         ArcEntityBridge.fillReport(report, s, frames);
      }

      if (full) {
         report.framesCountedBy = VULKAN
            ? "vk-timeline (M3 step V2b vulkan renderer: game frames, each confirmed by the Vulkan timeline semaphore)"
            : "d3d11-query (M3 step 6 d3d11 renderer: game frames, each confirmed by a D3D11 event query)";
      }

      AetherisClient.LOGGER
         .info(
            "[d3d11frame] record: {} GL calls in owned loop iterations{}",
            glCalls - glCallsAtReset,
            glCallers.isEmpty() ? "" : "; callers since start: " + top(glCallers, 8)
         );
   }

   public static void tick() {
      if (test != null && arc != null) {
         test.tick();
      }

      if (rendererTest != null && arc != null) {
         rendererTest.tick();
      }
   }

   public static void shutdown() {
      ArcRenderer a = arc;
      if (full) {
         CompatRecorder.stop();
      }

      ArcEntityBridge.stop();
      TextureMirror.shutdown();
      arc = null;
      owned = false;
      replaced = false;
      claimed = false;
      inFrame = false;
      if (glReleased) {
         glContext(true);
      }

      glCounting = false;
      if (a != null) {
         ArcStats s = a.stats();
         AetherisClient.LOGGER
            .info(
               "[d3d11frame] closing: {} loops ({} owned), {} frames rendered, {} skipped, {} confirmed, {} dropped, {} presents, GL calls in owned loops {}, GL swaps skipped {} / done {}{}",
               loopFrames,
               ownedLoops,
               framesRendered,
               framesSkipped,
               framesCounted,
               framesDropped,
               presents,
               glCalls,
               glSwapsSkipped,
               glSwapsDone,
               glCallers.isEmpty() ? "" : "; GL callers: " + top(glCallers, 8)
            );
         a.shutdown();
      }
   }

   public interface FrameSink {
      void frame(byte[] var1, int var2, int var3);

      default ByteBuffer room() {
         return null;
      }

      default void frame(int width, int height) {
      }

      default int texture() {
         return -1;
      }

      default void textured(long ready) {
      }

      default void texturesLost() {
      }

      default ObjIntConsumer<byte[]> also() {
         return null;
      }

      default void between(ArcRenderer a) {
      }

      void notRendered();

      default void taken() {
      }
   }

   interface Out {
      void check(String var1, boolean var2, String var3);

      void note(String var1);
   }

   public interface Pixels {
      void take(byte[] var1, int var2, int var3);
   }

   static final class SelfTest implements ArcFrame.Out {
      private final File out;
      private final List<String> report = new ArrayList<>();
      private int passed;
      private int failed;
      private int readyTicks;
      private int step;
      private int wait;
      private boolean done;
      private long snapCounted;
      private long snapPresents;
      private long snapGl;
      private long snapLoops;
      private long snapOwned;
      private long snapSwapsDone;
      private long snapSkippedSwaps;
      private long snapNanos;
      private long snapHwnd;
      private File shot;
      private final long startNanos = System.nanoTime();
      private TextureMirror.Stats snapTex;
      private TextureMirrorCheck.Anim anim;
      private int animTicks;
      private int lightFails;
      private String lightFirst;
      private ArcStats snapArc;
      private ArcStats markArc;
      private int marked;
      private long snapWorld;
      private long snapWorldSkipped;
      private static final int TEST_ENTITY_ID = -424242;
      private boolean entityHideGui;
      private ArcStats snapStats;
      private long snapEntityFrames;
      private long snapEntitySkipped;
      private long snapEntityInView;
      private long spawnEntityAborts;
      private long snapBlockSkipped;
      private File shotBefore;
      private C_32594356 chestPos;
      private C_15815210 chestOld;
      private long snapTileFrames;
      private long snapTileModels;
      private double tileModelsBefore;
      private boolean chestOpened;

      SelfTest() {
         String o = PerfConfig.string("aetheris.arcframe.out");
         this.out = o != null && !o.isEmpty() ? new File(o) : new File(ArcFrame.mc.f_25803373, "aetheris/d3d11frame");
         this.out.mkdirs();
      }

      @Override
      public void check(String name, boolean ok, String detail) {
         if (ok) {
            this.passed++;
         } else {
            this.failed++;
         }

         String line = (ok ? "PASS " : "FAIL ") + name + (detail != null && !detail.isEmpty() ? " [" + detail + "]" : "");
         this.report.add(line);
         AetherisClient.LOGGER.info("[d3d11frame-test] {}", line);
      }

      @Override
      public void note(String text) {
         this.report.add("NOTE " + text);
         AetherisClient.LOGGER.info("[d3d11frame-test] NOTE {}", text);
      }

      private void snap() {
         this.snapCounted = ArcFrame.framesCounted;
         this.snapPresents = ArcFrame.presents;
         this.snapGl = ArcFrame.glCalls;
         this.snapLoops = ArcFrame.loopFrames;
         this.snapOwned = ArcFrame.ownedLoops;
         this.snapSwapsDone = ArcFrame.glSwapsDone;
         this.snapSkippedSwaps = ArcFrame.glSwapsSkipped;
         this.snapNanos = System.nanoTime();
         this.snapArc = ArcFrame.arc.stats();
         this.snapWorld = ArcWorld.frames();
         this.snapWorldSkipped = ArcWorld.skippedNoMatrices();
      }

      private void next(int ticks) {
         this.step++;
         this.wait = ticks;
      }

      void tick() {
         if (!this.done) {
            if (this.step == 0) {
               if (ArcFrame.mc.f_26407825 == null || ArcFrame.mc.f_28396371 == null || ArcFrame.mc.f_70816363 != null) {
                  this.readyTicks = 0;
                  return;
               }

               if (++this.readyTicks < 100) {
                  return;
               }
            }

            if (this.wait > 0) {
               this.wait--;
            } else {
               try {
                  this.run();
               } catch (RuntimeException var2) {
                  this.check("step " + this.step + " ran without an exception", false, var2.toString());
                  this.finish();
               }
            }
         }
      }

      private void run() {
         switch (this.step) {
            case 0:
               this.note(ArcFrame.arc.describe());
               this.note(ArcFrame.policy);
               this.snap();
               this.next(40);
               return;
            case 1: {
               long loops = ArcFrame.loopFrames - this.snapLoops;
               long own = ArcFrame.ownedLoops - this.snapOwned;
               long counted = ArcFrame.framesCounted - this.snapCounted;
               long pres = ArcFrame.presents - this.snapPresents;
               long gl = ArcFrame.glCalls - this.snapGl;
               double secs = (System.nanoTime() - this.snapNanos) / 1.0E9;
               this.check("every loop iteration is owned (world, no screen)", own == loops && loops > 20L, own + " of " + loops);
               this.check(
                  ArcFrame.VULKAN
                     ? "Vulkan frames rendered and confirmed by the timeline semaphore"
                     : ArcFrame.apiName() + " frames rendered and confirmed by " + (ArcFrame.twelve ? "the queue's fence" : "event queries"),
                  counted > own / 2L && counted <= own + 300L,
                  counted + " confirmed of " + own + " owned"
               );
               if (ArcFrame.presentIntervalNs > 0L) {
                  long max = Math.round(secs * 1.0E9 / ArcFrame.presentIntervalNs) + 2L;
                  this.check(
                     "presents follow the interval, rendered frames in between are not presented",
                     pres > max / 2L && pres <= max && own > pres,
                     String.format(Locale.ROOT, "%d presents in %.2f s (grid allows %d), %d owned frames", pres, secs, max, own)
                  );
               } else {
                  this.check("every owned frame presented", pres > 0L && pres >= own - 2L, pres + " presents, " + own + " owned");
               }

               this.check(
                  "no GL call in owned loop iterations",
                  gl == 0L,
                  gl + " calls" + (ArcFrame.glCallers.isEmpty() ? "" : "; callers since start: " + ArcFrame.top(ArcFrame.glCallers, 8))
               );
               this.check(
                  "no GL buffer swap in owned loop iterations",
                  ArcFrame.glSwapsDone == this.snapSwapsDone && ArcFrame.glSwapsSkipped - this.snapSkippedSwaps > 0L,
                  "skipped " + (ArcFrame.glSwapsSkipped - this.snapSkippedSwaps) + ", done " + (ArcFrame.glSwapsDone - this.snapSwapsDone)
               );
               if (ArcWorld.terrain()) {
                  this.terrainChecks(own);
               }

               C_95231345 msg = C_51413985.m_97441971(ArcFrame.mc.f_25803373, ArcFrame.mc.f_31800787, ArcFrame.mc.f_74192110, ArcFrame.mc.m_17688331());
               this.shot = ArcFrame.shotFile;
               this.note("F2 path returned: " + msg.m_30058393());
               this.next(20);
               return;
            }
            case 2:
               File f = ArcFrame.lastShotWritten;
               boolean ok = f != null && f.equals(this.shot) && f.isFile();
               this.check(
                  "F2: screenshot written from the " + ArcFrame.apiName() + " readback",
                  ok,
                  f + (ArcFrame.lastShotError != null ? ", error " + ArcFrame.lastShotError : "")
               );
               if (ok) {
                  try {
                     BufferedImage img = ImageIO.read(f);
                     this.check(
                        "F2: screenshot has the window's client size",
                        img.getWidth() == Display.getWidth() && img.getHeight() == Display.getHeight(),
                        img.getWidth()
                           + "x"
                           + img.getHeight()
                           + ", client "
                           + Display.getWidth()
                           + "x"
                           + Display.getHeight()
                           + ", display size "
                           + ArcFrame.mc.f_31800787
                           + "x"
                           + ArcFrame.mc.f_74192110
                     );
                     int c = img.getRGB(img.getWidth() / 2, img.getHeight() * 3 / 4);
                     int er = Math.round(ArcFrame.fogR * 255.0F);
                     int eg = Math.round(ArcFrame.fogG * 255.0F);
                     int eb = Math.round(ArcFrame.fogB * 255.0F);
                     int dr = Math.abs((c >> 16 & 0xFF) - er);
                     int dg = Math.abs((c >> 8 & 0xFF) - eg);
                     int db = Math.abs((c & 0xFF) - eb);
                     if (ArcWorld.terrain()) {
                        int samples = 0;
                        int terrainPx = 0;

                        for (int y = img.getHeight() / 2; y < img.getHeight(); y += 4) {
                           for (int x = 0; x < img.getWidth(); x += 4) {
                              int p = img.getRGB(x, y);
                              samples++;
                              if (Math.abs((p >> 16 & 0xFF) - er) > 8 || Math.abs((p >> 8 & 0xFF) - eg) > 8 || Math.abs((p & 0xFF) - eb) > 8) {
                                 terrainPx++;
                              }
                           }
                        }

                        this.check(
                           "F2: terrain drawn (the lower half differs from the fog colour)",
                           terrainPx * 4 > samples,
                           String.format(
                              Locale.ROOT,
                              "%.1f%% of %d samples, fog #%02X%02X%02X, pitch %.1f",
                              100.0 * terrainPx / Math.max(1, samples),
                              samples,
                              er,
                              eg,
                              eb,
                              ArcFrame.mc.f_28396371.f_03549461
                           )
                        );
                        c = er << 16 | eg << 8 | eb;
                     } else {
                        this.check(
                           "F2: screenshot shows the clear (fog) colour in the middle",
                           dr <= 8 && dg <= 8 && db <= 8,
                           String.format(Locale.ROOT, "pixel #%06X, fog #%02X%02X%02X", c & 16777215, er, eg, eb)
                        );
                     }

                     int differing = 0;

                     for (int y = 0; y < img.getHeight() / 3; y += 2) {
                        for (int xx = 0; xx < img.getWidth() / 3; xx += 2) {
                           if ((img.getRGB(xx, y) & 16777215) != (c & 16777215)) {
                              differing++;
                           }
                        }
                     }

                     this.check("F2: HUD pixels present in the screenshot (top-left third)", differing > 50, differing + " pixels");
                  } catch (IOException var16) {
                     this.check("F2: screenshot readable", false, var16.toString());
                  }
               }

               if (ArcWorld.terrain()) {
                  ArcStats s = ArcFrame.arc.stats();
                  this.check(
                     "terrain: chunk updates in owned frames rebuilt the marked sections into ARC meshes",
                     s.meshCommits - this.markArc.meshCommits > 0L,
                     String.format(
                        Locale.ROOT,
                        "%d sections marked; since then %d mesh builds, %d commits, %.1f KiB uploaded, %d meshes live",
                        this.marked,
                        s.meshBuilds - this.markArc.meshBuilds,
                        s.meshCommits - this.markArc.meshCommits,
                        (s.meshUploadBytes - this.markArc.meshUploadBytes) / 1024.0,
                        s.meshesLive
                     )
                  );
               }

               this.snap();
               ArcFrame.mc.m_52715402(new C_55401126());
               this.next(20);
               return;
            case 3: {
               long loops = ArcFrame.loopFrames - this.snapLoops;
               long own = ArcFrame.ownedLoops - this.snapOwned;
               this.check(
                  "screen open: loops not owned, GL swaps back",
                  own <= 1L && ArcFrame.glSwapsDone - this.snapSwapsDone >= loops - 2L,
                  "owned " + own + " of " + loops + ", GL swaps " + (ArcFrame.glSwapsDone - this.snapSwapsDone)
               );
               ArcFrame.mc.m_52715402(null);
               ArcFrame.mc.m_57091929();
               this.snap();
               this.next(20);
               return;
            }
            case 4:
               long loops = ArcFrame.loopFrames - this.snapLoops;
               long own = ArcFrame.ownedLoops - this.snapOwned;
               this.check(
                  "screen closed: owned again, presents resume",
                  own >= loops - 2L && ArcFrame.presents - this.snapPresents > 0L,
                  "owned " + own + " of " + loops + ", presents " + (ArcFrame.presents - this.snapPresents)
               );
               if (!PerfConfig.bool("aetheris.arcframe.test.fullscreen", true)) {
                  this.step = TextureMirror.active ? 20 : 10;
                  return;
               }

               this.snapHwnd = ArcFrame.parentHwnd;
               this.snap();
               ArcFrame.mc.m_87006267();
               this.next(60);
               return;
            case 5:
               this.check(
                  "LWJGL fullscreen: the child moved to the recreated window, presents continue",
                  ArcFrame.parentHwnd != this.snapHwnd && ArcFrame.presents - this.snapPresents > 0L,
                  "window "
                     + Long.toHexString(this.snapHwnd)
                     + " -> "
                     + Long.toHexString(ArcFrame.parentHwnd)
                     + ", presents "
                     + (ArcFrame.presents - this.snapPresents)
                     + ", fullscreen "
                     + ArcFrame.mc.m_57789599()
               );
               this.snapHwnd = ArcFrame.parentHwnd;
               this.snap();
               ArcFrame.mc.m_87006267();
               this.next(60);
               return;
            case 6:
               this.check(
                  "LWJGL fullscreen off: moved again, presents continue",
                  ArcFrame.parentHwnd != this.snapHwnd && ArcFrame.presents - this.snapPresents > 0L,
                  "presents " + (ArcFrame.presents - this.snapPresents)
               );
               this.step = TextureMirror.active ? 20 : 10;
               return;
            case 7:
            case 8:
            case 9:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
            case 25:
            case 26:
            case 27:
            case 28:
            case 29:
            default:
               this.finish();
               return;
            case 10:
               if (ArcFrame.ENTITIES && ArcEntityBridge.active()) {
                  this.step = 30;
                  return;
               }

               this.finish();
               return;
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
               this.textureStep();
               return;
            case 30:
            case 31:
            case 32:
            case 33:
            case 34:
               this.entityStep();
         }
      }

      private void terrainChecks(long own) {
         ArcStats s = ArcFrame.arc.stats();
         long world = ArcWorld.frames() - this.snapWorld;
         long skipped = ArcWorld.skippedNoMatrices() - this.snapWorldSkipped;
         long passes = s.terrainPasses - this.snapArc.terrainPasses;
         long calls = s.terrainCalls - this.snapArc.terrainCalls;
         long quads = s.terrainQuads - this.snapArc.terrainQuads;
         long frames = Math.max(1L, s.frames - this.snapArc.frames);
         this.check(
            "terrain: every owned frame drew the world through ARC's " + ArcFrame.apiName() + " terrain pass (camera without GL)",
            world >= own - 2L && skipped == 0L && passes >= world && quads > 0L && calls > 0L,
            String.format(
               Locale.ROOT,
               "%d of %d owned frames, %d skipped (camera not recorded), %d passes, %.0f records, %.0f API calls, %.0f quads per frame; %s",
               world,
               own,
               skipped,
               passes,
               (double)(s.terrainCmds - this.snapArc.terrainCmds) / frames,
               (double)calls / frames,
               (double)quads / frames,
               ArcFrame.arc.describe().substring(Math.max(0, ArcFrame.arc.describe().indexOf("terrain: ")))
            )
         );
         this.check(
            "terrain: chunk meshes live in ARC",
            s.meshesLive > 0L && s.meshCommits > 0L,
            String.format(
               Locale.ROOT,
               "%d meshes live, %d commits since start, arena %.1f of %.1f MiB",
               s.meshesLive,
               s.meshCommits,
               s.arenaUsedBytes / 1048576.0,
               s.arenaCapacityBytes / 1048576.0
            )
         );
         if (s.gpuFrames > this.snapArc.gpuFrames) {
            this.note(
               String.format(
                  Locale.ROOT,
                  "terrain GPU time %.1f us per frame (" + ArcFrame.apiName() + " timestamps, %d timed frames)",
                  (s.terrainGpuNs - this.snapArc.terrainGpuNs) / 1000.0 / (s.gpuFrames - this.snapArc.gpuFrames),
                  s.gpuFrames - this.snapArc.gpuFrames
               )
            );
         }

         C_32594356 p = new C_32594356(ArcFrame.mc.f_28396371);
         ArcFrame.mc
            .f_48619021
            .m_83721126(p.m_32364273() - 24, p.m_62825721() - 24, p.m_23514936() - 24, p.m_32364273() + 24, p.m_62825721() + 24, p.m_23514936() + 24);
         this.marked = 64;
         this.markArc = ArcFrame.arc.stats();
      }

      private void entityStep() {
         switch (this.step) {
            case 30:
               this.entityHideGui = ArcFrame.mc.f_58088711.f_06955029;
               ArcFrame.mc.f_58088711.f_06955029 = true;
               ArcFrame.lastShotWritten = null;
               C_51413985.m_97441971(ArcFrame.mc.f_25803373, ArcFrame.mc.f_31800787, ArcFrame.mc.f_74192110, ArcFrame.mc.m_17688331());
               this.shot = ArcFrame.shotFile;
               this.snap();
               this.snapTileFrames = TileBake.drawnFrames;
               this.snapTileModels = TileBake.drawnModels;
               this.next(20);
               return;
            case 31:
               File fx = ArcFrame.lastShotWritten;
               this.shotBefore = fx != null && fx.equals(this.shot) && fx.isFile() ? fx : null;
               long tileFrames = TileBake.drawnFrames - this.snapTileFrames;
               this.tileModelsBefore = (double)(TileBake.drawnModels - this.snapTileModels) / Math.max(1L, ArcFrame.ownedLoops - this.snapOwned);
               C_34399650 w = ArcFrame.mc.f_26407825;
               C_94584382 look = ArcFrame.mc.f_28396371.m_95361306(1.0F);
               double ex = ArcFrame.mc.f_28396371.f_78826675 + look.f_96140729 * 3.0;
               double ey = ArcFrame.mc.f_28396371.f_31030949 + ArcFrame.mc.f_28396371.m_75246573() + look.f_95060918 * 3.0 - 1.2;
               double ez = ArcFrame.mc.f_28396371.f_97691941 + look.f_88390642 * 3.0;
               C_95265987 z = new C_95265987(w);
               z.m_12877971(ex, ey, ez, ArcFrame.mc.f_28396371.f_80130373 + 180.0F, 0.0F);
               z.f_50412996 = z.f_80130373;
               z.f_21972499 = z.f_80130373;
               z.f_14416847 = z.f_80130373;
               z.f_28781883 = z.f_80130373;
               w.m_34714727(-424242, z);
               this.spawnEntityAborts = ArcEntityBridge.aborts();
               this.note(
                  String.format(
                     Locale.ROOT,
                     "test zombie at %.2f %.2f %.2f (camera yaw %.1f pitch %.1f)",
                     ex,
                     ey,
                     ez,
                     ArcFrame.mc.f_28396371.f_80130373,
                     ArcFrame.mc.f_28396371.f_03549461
                  )
               );
               this.chestPos = null;
               if (ArcWorld.terrain() && TileBake.active()) {
                  double yaw = Math.toRadians(ArcFrame.mc.f_28396371.f_80130373);
                  double fxx = -Math.sin(yaw);
                  double fz = Math.cos(yaw);
                  this.chestPos = new C_32594356(
                     ArcFrame.mc.f_28396371.f_78826675 + fxx * 4.0 - fz * 2.0,
                     ArcFrame.mc.f_28396371.f_31030949,
                     ArcFrame.mc.f_28396371.f_97691941 + fz * 4.0 + fxx * 2.0
                  );
                  this.chestOld = w.m_77852500(this.chestPos);
                  w.m_38188749(this.chestPos, C_53524147.f_00206270.m_52891069(), 3);
                  this.note(
                     String.format(
                        Locale.ROOT,
                        "test chest at %d %d %d (was %s); %.2f baked block entity models per owned frame before it (%d terrain passes with them)",
                        this.chestPos.m_32364273(),
                        this.chestPos.m_62825721(),
                        this.chestPos.m_23514936(),
                        this.chestOld,
                        this.tileModelsBefore,
                        tileFrames
                     )
                  );
               }

               this.next(20);
               return;
            case 32:
               this.snap();
               this.snapStats = ArcFrame.arc.stats();
               this.snapEntityFrames = ArcEntityLoop.frames;
               this.snapEntitySkipped = ArcEntityLoop.skipped;
               this.snapEntityInView = ArcEntityLoop.inView;
               this.snapBlockSkipped = ArcEntityLoop.skippedBlockEntities;
               this.snapTileFrames = TileBake.drawnFrames;
               this.snapTileModels = TileBake.drawnModels;
               ArcFrame.lastShotWritten = null;
               C_51413985.m_97441971(ArcFrame.mc.f_25803373, ArcFrame.mc.f_31800787, ArcFrame.mc.f_74192110, ArcFrame.mc.m_17688331());
               this.shot = ArcFrame.shotFile;
               this.next(20);
               return;
            case 33:
               ArcStats s = ArcFrame.arc.stats();
               long own = ArcFrame.ownedLoops - this.snapOwned;
               long passes = ArcEntityLoop.frames - this.snapEntityFrames;
               long epasses = s.entityPasses - this.snapStats.entityPasses;
               long inst = s.entityInstances - this.snapStats.entityInstances;
               long gl = ArcFrame.glCalls - this.snapGl;
               boolean world = ArcWorld.terrain();
               this.check(
                  world
                     ? "entity pass: every owned frame runs one inside the world pass (after the opaque layers, before TRANSLUCENT), in ARC's D3D11 entity pass"
                     : "entity pass: every owned frame runs one, in ARC's D3D11 entity pass",
                  passes > 20L && passes >= own - 2L && epasses >= passes - 2L && epasses <= passes && (!world || ArcWorld.frames() - this.snapWorld >= passes),
                  String.format(
                     Locale.ROOT,
                     "%d owned frames, %d world passes, %d loop passes, %d ARC entity passes",
                     own,
                     ArcWorld.frames() - this.snapWorld,
                     passes,
                     epasses
                  )
               );
               this.check(
                  "entity pass: instances drawn (the test zombie at least), no GL call",
                  inst >= passes * 6L && gl == 0L && !ArcFrame.arc.failed(),
                  String.format(
                     Locale.ROOT,
                     "%.1f instances / %.1f draws per pass, %.1f in view, %.1f entities and %.1f block entities skipped per pass, GL calls %d%s",
                     (double)inst / Math.max(1L, epasses),
                     (double)(s.entityDraws - this.snapStats.entityDraws) / Math.max(1L, epasses),
                     (double)(ArcEntityLoop.inView - this.snapEntityInView) / Math.max(1L, passes),
                     (double)(ArcEntityLoop.skipped - this.snapEntitySkipped) / Math.max(1L, passes),
                     (double)(ArcEntityLoop.skippedBlockEntities - this.snapBlockSkipped) / Math.max(1L, passes),
                     gl,
                     ArcFrame.glCallers.isEmpty() ? "" : "; callers since start: " + ArcFrame.top(ArcFrame.glCallers, 8)
                  )
               );
               if (s.gpuFrames > this.snapStats.gpuFrames) {
                  this.note(
                     String.format(
                        Locale.ROOT,
                        "entity pass GPU time %.1f us/frame (%d timed frames)",
                        (s.entityGpuNs - this.snapStats.entityGpuNs) / 1000.0 / (s.gpuFrames - this.snapStats.gpuFrames),
                        s.gpuFrames - this.snapStats.gpuFrames
                     )
                  );
               }

               File f = ArcFrame.lastShotWritten;
               boolean ok = this.shotBefore != null && f != null && f.equals(this.shot) && f.isFile();
               String detail = "before " + this.shotBefore + ", after " + f;
               if (ok) {
                  try {
                     BufferedImage a = ImageIO.read(this.shotBefore);
                     BufferedImage b = ImageIO.read(f);
                     int cw = b.getWidth() / 2;
                     int ch = b.getHeight() / 2;
                     int body = 0;
                     int total = 0;

                     for (int y = ch - 20; y <= ch + 20; y += 4) {
                        for (int x = cw - 20; x <= cw + 20; x += 4) {
                           int p = a.getRGB(x, y);
                           int q = b.getRGB(x, y);
                           total++;
                           if (Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) > 24
                              || Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) > 24
                              || Math.abs((p & 0xFF) - (q & 0xFF)) > 24) {
                              body++;
                           }
                        }
                     }

                     ok = a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight() && body > total / 2;
                     detail = String.format(
                        Locale.ROOT,
                        "%s vs %s: %d of %d samples around the centre changed (centre #%06X -> #%06X)",
                        this.shotBefore.getName(),
                        f.getName(),
                        body,
                        total,
                        a.getRGB(cw, ch) & 16777215,
                        b.getRGB(cw, ch) & 16777215
                     );
                  } catch (IOException var26) {
                     ok = false;
                     detail = var26.toString();
                  }
               }

               this.check("entity pass: F2 shows the test zombie in front of the camera (compared with the shot before it)", ok, detail);
               this.check(
                  "entity pass: no recording aborted since the zombie appeared (its texture loaded in an owned frame)",
                  ArcEntityBridge.aborts() == this.spawnEntityAborts,
                  ArcEntityBridge.aborts() - this.spawnEntityAborts + " aborts"
               );
               if (this.chestPos != null) {
                  long tileFrames_2704 = TileBake.drawnFrames - this.snapTileFrames;
                  double after = (double)(TileBake.drawnModels - this.snapTileModels) / Math.max(1L, own);
                  this.check(
                     "tebake: the test chest is drawn as a baked block entity in the "
                        + ArcFrame.apiName()
                        + " terrain pass (SOLID pass's TILE layer, ARC_OP_TEXTURE with the block-entity atlas)",
                     tileFrames_2704 >= own - 2L && after >= this.tileModelsBefore + 0.9 && !ArcFrame.arc.failed(),
                     String.format(
                        Locale.ROOT,
                        "%d of %d owned frames drew baked block entities; %.2f models per frame (%.2f before the chest)",
                        tileFrames_2704,
                        own,
                        after,
                        this.tileModelsBefore
                     )
                  );
               }

               ArcFrame.mc.f_58088711.f_06955029 = false;
               this.chestOpened = false;
               if (this.chestPos != null && ArcFrame.mc.f_26407825.m_40611090(this.chestPos) instanceof C_51369719) {
                  ArcFrame.mc.f_26407825.m_40611090(this.chestPos).m_76734513(1, 1);
                  this.chestOpened = true;
               }

               this.snap();
               this.snapStats = ArcFrame.arc.stats();
               this.snapEntityFrames = ArcEntityLoop.frames;
               this.snapBlockSkipped = ArcEntityLoop.skippedBlockEntities;
               this.next(20);
               return;
            default:
               ArcStats sx = ArcFrame.arc.stats();
               long ownx = ArcFrame.ownedLoops - this.snapOwned;
               long passesx = ArcEntityLoop.frames - this.snapEntityFrames;
               long epassesx = sx.entityPasses - this.snapStats.entityPasses;
               long quads = sx.quads - this.snapStats.quads;
               this.check(
                  "entity pass + HUD in the same " + ArcFrame.apiName() + " frame: both drawn, ARC up",
                  !ArcFrame.arc.failed() && passesx > 20L && epassesx >= passesx - 2L && quads >= passesx && ArcFrame.glCalls == this.snapGl,
                  String.format(
                     Locale.ROOT,
                     "%d owned frames, %d entity passes, %.1f instances and %.1f HUD quads per frame, ARC failed %b, GL calls %d",
                     ownx,
                     epassesx,
                     (double)(sx.entityInstances - this.snapStats.entityInstances) / Math.max(1L, epassesx),
                     (double)quads / Math.max(1L, passesx),
                     ArcFrame.arc.failed(),
                     ArcFrame.glCalls - this.snapGl
                  )
               );
               if (this.chestOpened) {
                  long skippedBlocks = ArcEntityLoop.skippedBlockEntities - this.snapBlockSkipped;
                  this.check(
                     "block entities: the test chest with its lid opening (not static: not baked) is skipped and counted, not drawn",
                     skippedBlocks >= passesx / 2L,
                     String.format(Locale.ROOT, "%d block entities skipped in %d entity passes", skippedBlocks, passesx)
                  );
               }

               ArcFrame.mc.f_26407825.m_89704395(-424242);
               if (this.chestPos != null) {
                  ArcFrame.mc.f_26407825.m_38188749(this.chestPos, this.chestOld, 3);
                  this.chestPos = null;
               }

               ArcFrame.mc.f_58088711.f_06955029 = this.entityHideGui;
               this.finish();
         }
      }

      private void textureStep() {
         switch (this.step) {
            case 20:
               boolean off = TextureMirror.glOff;
               long gl0 = ArcFrame.glCalls;
               TextureMirror.Stats t0 = TextureMirror.stats();

               List<String> made;
               try {
                  made = TextureMirrorCheck.loadTestTextures(ArcFrame.mc, this.out, "owned", 0);
               } catch (IOException var8) {
                  this.check("owned: test textures created", false, var8.toString());
                  made = new ArrayList<>();
               }

               TextureMirror.Stats t1 = TextureMirror.stats();
               this.check(
                  "owned tick: new textures (skin, layered, dynamic, font page) go to " + ArcFrame.apiName() + " only, no GL call",
                  off && ArcFrame.glCalls == gl0 && t1.glOffAllocs - t0.glOffAllocs >= 4L && t1.glFallbacks == t0.glFallbacks,
                  String.format(
                     Locale.ROOT,
                     "GL off %b, GL calls %d, allocations in ARC only %d, uploads %d, pool names %d, deferred GL deletes %d, GL fallbacks %d: %s",
                     off,
                     ArcFrame.glCalls - gl0,
                     t1.glOffAllocs - t0.glOffAllocs,
                     t1.glOffUploads - t0.glOffUploads,
                     t1.poolTaken - t0.poolTaken,
                     t1.glOffDeletes - t0.glOffDeletes,
                     t1.glFallbacks - t0.glFallbacks,
                     String.join(", ", made)
                  )
               );
               this.anim = new TextureMirrorCheck.Anim();
               this.animTicks = 0;
               this.lightFails = 0;
               this.lightFirst = null;
               this.snap();
               this.snapTex = TextureMirror.stats();
               this.step = 21;
               return;
            case 21:
               TextureMirrorCheck.checkAnimations(ArcFrame.mc, ArcFrame.arc, false, this.anim);
               String lf = TextureMirrorCheck.checkLightmap(ArcFrame.mc, ArcFrame.arc, false);
               if (lf != null) {
                  this.lightFails++;
                  this.lightFirst = this.lightFirst == null ? lf : this.lightFirst;
               }

               if (++this.animTicks < 40) {
                  return;
               }

               TextureMirror.Stats t = TextureMirror.stats();
               long own = ArcFrame.ownedLoops - this.snapOwned;
               long loops = ArcFrame.loopFrames - this.snapLoops;
               this.check(
                  "owned: each animated sprite in the " + ArcFrame.apiName() + " atlas holds vanilla's current frame, every level, every tick",
                  this.anim.arcMismatch == 0L && this.anim.frameChanges > 0L && this.anim.regions > 0L,
                  String.format(
                     Locale.ROOT,
                     "%d ticks, %d sprite checks, %d regions, %d frame changes seen, %d mismatches%s",
                     this.anim.ticks,
                     this.anim.sprites,
                     this.anim.regions,
                     this.anim.frameChanges,
                     this.anim.arcMismatch,
                     this.anim.first == null ? "" : ", first: " + this.anim.first
                  )
               );
               this.check(
                  "owned: the " + ArcFrame.apiName() + " lightmap holds EntityRenderer's colours every tick",
                  this.lightFails == 0,
                  this.lightFails + " failures" + (this.lightFirst == null ? "" : ", first: " + this.lightFirst)
               );
               this.check(
                  "owned: texture updates went to " + ArcFrame.apiName() + " only, no GL call in owned loops",
                  ArcFrame.glCalls == this.snapGl
                     && own >= loops - 2L
                     && t.glOffUploads - this.snapTex.glOffUploads > 0L
                     && t.glFallbacks == this.snapTex.glFallbacks,
                  String.format(
                     Locale.ROOT,
                     "%d of %d loops owned, GL calls %d; to D3D11 only: uploads %d (%.1f KiB), params %d, binds %d; GL fallbacks %d",
                     own,
                     loops,
                     ArcFrame.glCalls - this.snapGl,
                     t.glOffUploads - this.snapTex.glOffUploads,
                     (t.uploadBytes - this.snapTex.uploadBytes) / 1024.0,
                     t.glOffParams - this.snapTex.glOffParams,
                     t.glOffBinds - this.snapTex.glOffBinds,
                     t.glFallbacks - this.snapTex.glFallbacks
                  )
               );
               if (ArcFrame.TEXVIEW) {
                  TextureMirrorCheck.captureNext = true;
                  TextureMirrorCheck.captured = null;
                  ArcFrame.lastShotWritten = null;
                  C_51413985.m_97441971(ArcFrame.mc.f_25803373, ArcFrame.mc.f_31800787, ArcFrame.mc.f_74192110, ArcFrame.mc.m_17688331());
                  this.shot = ArcFrame.shotFile;
               }

               this.next(20);
               return;
            case 22:
               if (ArcFrame.TEXVIEW) {
                  File f = ArcFrame.lastShotWritten;
                  TextureMirrorCheck.ViewShot v = TextureMirrorCheck.captured;
                  boolean ok = f != null && f.equals(this.shot) && v != null;
                  String detail = "screenshot " + f + ", view captured " + (v != null);
                  if (ok) {
                     try {
                        long[] c = new long[6];
                        String first = TextureMirrorCheck.verifyView(ImageIO.read(f), v, c);
                        ok = c[0] > 0L && c[2] > 0L && c[4] > 0L && c[1] == 0L && c[3] == 0L && c[5] == 0L;
                        detail = String.format(
                           Locale.ROOT,
                           "%s: atlas crop %d texels (%d differ), %s x%d %d (%d differ), lightmap x%d %d (%d differ)%s",
                           f.getName(),
                           c[0],
                           c[1],
                           v.spriteName,
                           8,
                           c[2],
                           c[3],
                           8,
                           c[4],
                           c[5],
                           first == null ? "" : ", first: " + first
                        );
                     } catch (IOException var9) {
                        ok = false;
                        detail = var9.toString();
                     }
                  }

                  this.check(ArcFrame.apiName() + " frame shows mirrored textures texel-exact (atlas 1:1, animated sprite and lightmap 8x; F2)", ok, detail);
               }

               this.snapTex = TextureMirror.stats();
               ArcFrame.mc.m_52715402(new C_63704535());
               this.next(3);
               return;
            case 23:
               TextureMirror.Stats t_2918 = TextureMirror.stats();
               this.check(
                  "screen open: GL on, GL caught up with what " + ArcFrame.apiName() + " got while it owned the frames",
                  !TextureMirror.glOff && t_2918.resyncs > this.snapTex.resyncs && t_2918.resyncTextures > this.snapTex.resyncTextures,
                  String.format(
                     Locale.ROOT,
                     "resyncs %d, textures %d, %.1f KiB, %.2f ms",
                     t_2918.resyncs - this.snapTex.resyncs,
                     t_2918.resyncTextures - this.snapTex.resyncTextures,
                     (t_2918.resyncBytes - this.snapTex.resyncBytes) / 1024.0,
                     (t_2918.resyncNs - this.snapTex.resyncNs) / 1000000.0
                  )
               );
               TextureMirrorCheck.compareAll(ArcFrame.mc, ArcFrame.arc, "after owned ticks, GL caught up", this);

               try {
                  this.note("transition: created " + String.join(", ", TextureMirrorCheck.loadTestTextures(ArcFrame.mc, this.out, "gl", 1)));
               } catch (IOException var7) {
                  this.check("transition: test textures created", false, var7.toString());
               }

               this.anim = new TextureMirrorCheck.Anim();
               this.animTicks = 0;
               this.lightFails = 0;
               this.lightFirst = null;
               this.step = 24;
               return;
            default:
               TextureMirrorCheck.checkAnimations(ArcFrame.mc, ArcFrame.arc, true, this.anim);
               String lfx = TextureMirrorCheck.checkLightmap(ArcFrame.mc, ArcFrame.arc, true);
               if (lfx != null) {
                  this.lightFails++;
                  this.lightFirst = this.lightFirst == null ? lfx : this.lightFirst;
               }

               if (++this.animTicks >= 40) {
                  this.check(
                     "transition: each animated sprite identical in GL, " + ArcFrame.apiName() + " and vanilla's state, every level, every tick",
                     this.anim.arcMismatch == 0L && this.anim.glMismatch == 0L && this.anim.frameChanges > 0L && this.anim.regions > 0L,
                     String.format(
                        Locale.ROOT,
                        "%d ticks, %d sprite checks, %d regions, %d frame changes seen, mismatches D3D11 %d / GL %d%s",
                        this.anim.ticks,
                        this.anim.sprites,
                        this.anim.regions,
                        this.anim.frameChanges,
                        this.anim.arcMismatch,
                        this.anim.glMismatch,
                        this.anim.first == null ? "" : ", first: " + this.anim.first
                     )
                  );
                  this.check(
                     "transition: lightmap identical in GL, " + ArcFrame.apiName() + " and EntityRenderer every tick",
                     this.lightFails == 0,
                     this.lightFails + " failures" + (this.lightFirst == null ? "" : ", first: " + this.lightFirst)
                  );
                  TextureMirrorCheck.compareAll(ArcFrame.mc, ArcFrame.arc, "transition (GL draws, uploads go to both)", this);
                  this.note(
                     "texture mirror since start: "
                        + TextureMirror.describe(
                           new TextureMirror.Stats(),
                           TextureMirror.stats(),
                           Math.max(1.0E-9, (System.nanoTime() - this.startNanos) / 1.0E9),
                           ArcFrame.loopFrames
                        )
                  );
                  ArcFrame.mc.m_52715402(null);
                  ArcFrame.mc.m_57091929();
                  this.step = 10;
               }
         }
      }

      private void finish() {
         this.done = true;
         this.report.add(0, String.format(Locale.ROOT, "d3d11frame test: %d passed, %d failed (%s)", this.passed, this.failed, ArcFrame.policy));
         this.report
            .add(
               String.format(
                  Locale.ROOT,
                  "totals: %d loops (%d owned), %d frames rendered, %d skipped, %d confirmed, %d dropped, %d presents, GL calls in owned loops %d, GL swaps skipped %d / done %d",
                  ArcFrame.loopFrames,
                  ArcFrame.ownedLoops,
                  ArcFrame.framesRendered,
                  ArcFrame.framesSkipped,
                  ArcFrame.framesCounted,
                  ArcFrame.framesDropped,
                  ArcFrame.presents,
                  ArcFrame.glCalls,
                  ArcFrame.glSwapsSkipped,
                  ArcFrame.glSwapsDone
               )
            );
         if (!ArcFrame.glCallers.isEmpty()) {
            this.report.add("GL callers in owned loops: " + ArcFrame.top(ArcFrame.glCallers, 12));
         }

         AetherisClient.LOGGER.info("[d3d11frame-test] {}", this.report.get(0));

         try {
            Files.write(new File(this.out, "d3d11frame-test.txt").toPath(), this.report, StandardCharsets.UTF_8);
         } catch (IOException var2) {
            AetherisClient.LOGGER.warn("[d3d11frame-test] could not write the report: {}", var2.toString());
         }

         if (System.getProperty("aetheris.bench") == null) {
            ArcFrame.mc.m_12353564();
         }
      }
   }
}
