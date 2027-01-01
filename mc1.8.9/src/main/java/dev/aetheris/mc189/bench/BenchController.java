package dev.aetheris.mc189.bench;

import dev.aetheris.bench.BenchReport;
import dev.aetheris.bench.FrameStats;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcBridge;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.EntityAbShot;
import dev.aetheris.mc189.diag.FrameTrace;
import dev.aetheris.mc189.diag.GpuProf;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.ShaderOptionsScreen;
import dev.aetheris.mc189.gui.ShadersScreen;
import dev.aetheris.mc189.mixin.RenderGlobalAccessor;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfMixinPlugin;
import dev.aetheris.mc189.perf.gui.VignetteSkip;
import dev.aetheris.mc189.perf.present.PresentDefer;
import dev.aetheris.mc189.shaders.Shaders;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88528069;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public final class BenchController {
   private static final int SETTLE_QUIET_TICKS = 60;
   private static final int SETTLE_TIMEOUT_TICKS = 1800;
   private static final int VERIFY_TIMEOUT_TICKS = 600;
   private final Minecraft mc;
   private final BenchConfig config;
   private final BenchScenes scenes;
   private final BenchScenes.Scene scene;
   private BenchController.State state = BenchController.State.WAIT_TITLE;
   private long startNanos = System.nanoTime();
   private int ticksInState;
   private int quietTicks;
   private boolean sceneVerified;
   private final ArrayDeque<String> queue = new ArrayDeque<>();
   private int waitTicks;
   private FrameStats stats;
   private FrameStats gpuStats;
   private long phaseEndNanos;
   private long recordStartNanos;
   private long lastFrameNanos;
   private long lastGpuNanos;
   private int framesSinceGpu;
   private long presentsAtStart;
   private long swapNanosAtStart;
   private long waitNanosAtStart;
   private long markerFramesAtStart;
   private long blitSkippedAtStart;
   private long postponedAtStart;
   private long vignetteSkippedAtStart;
   private long loopFrames;
   private UiShot uiShot;
   private BenchCrowd crowd;
   private int dynTicks;
   private int dynIndex;
   private double walkOffsetX;
   private double walkOffsetZ;
   private static final boolean SWAY = Boolean.getBoolean("aetheris.bench.sway");
   private static final boolean SCENE_SHOT = Boolean.getBoolean("aetheris.bench.shot");
   private static final String SHOT_SCREEN = System.getProperty("aetheris.bench.screen");
   private boolean shotScreenOpened;
   private boolean replayed;

   private BenchController(Minecraft mc, BenchConfig config, BenchScenes scenes, BenchScenes.Scene scene) {
      this.mc = mc;
      if (UiShot.requested()) {
         this.uiShot = new UiShot(mc);
      }

      this.config = config;
      this.scenes = scenes;
      this.scene = scene;
   }

   public static BenchController createIfRequested(Minecraft mc) {
      BenchConfig config = BenchConfig.fromSystemProperties(mc.f_25803373);
      if (config == null) {
         return null;
      } else {
         try {
            BenchScenes scenes = BenchScenes.load();
            BenchScenes.Scene scene = scenes.get(config.scene);
            if (scene == null) {
               AetherisClient.LOGGER.error("[bench] unknown scene '{}' (expected S1..S4)", config.scene);
               mc.m_12353564();
               return null;
            } else {
               AetherisClient.LOGGER
                  .info(
                     "[bench] scene {} ({}), warmup {}s, record {}s, render distance {}",
                     scene.id,
                     scene.description,
                     config.warmupSeconds,
                     config.durationSeconds,
                     config.renderDistance
                  );
               return new BenchController(mc, config, scenes, scene);
            }
         } catch (Exception var4) {
            AetherisClient.LOGGER.error("[bench] could not start", var4);
            mc.m_12353564();
            return null;
         }
      }
   }

   public void onTick() {
      if (this.state != BenchController.State.FINISHED) {
         this.ticksInState++;
         if (this.ticksInState % 20 == 0 && this.mc.f_62768796 != null) {
            this.mc.f_62768796.m_82000274();
         }

         long limitSeconds = 360L + this.config.warmupSeconds + this.config.durationSeconds;
         if (this.state != BenchController.State.RECORD
            && this.state != BenchController.State.WARMUP
            && (System.nanoTime() - this.startNanos) / 1000000000L > limitSeconds) {
            this.abort("timed out in state " + this.state);
         } else {
            switch (this.state) {
               case WAIT_TITLE:
                  if (this.mc.f_70816363 instanceof C_95462098 && this.ticksInState >= 20) {
                     this.startWorld();
                  }
                  break;
               case WORLD_LOADING:
                  if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null && this.ticksInState >= 40) {
                     this.beginBuild();
                  }
                  break;
               case BUILD:
                  this.runQueue();
                  break;
               case VERIFY:
                  this.tickCrowd();
                  this.verify();
                  break;
               case SETTLE:
                  this.tickCrowd();
                  this.settle();
                  break;
               case WARMUP:
               case RECORD:
                  this.tickCrowd();
                  this.runDynamic();
                  if (CrowdMore.ON && this.crowd != null && !EntityAbShot.holdTasks) {
                     CrowdMore.client(this.mc, this.crowd);
                  }
            }
         }
      }
   }

   private void tickCrowd() {
      if (this.crowd != null) {
         this.crowd.tick(this.mc.m_37046522());
         this.crowd.clientTick(this.mc);
      }
   }

   private void runDynamic() {
      if (this.scene.isDynamic()) {
         this.dynTicks++;
         if (this.dynTicks % 20 == 0) {
            this.forceFlying();
         }

         if (this.scene.dynamicEvery > 0 && !this.scene.dynamicCycle.isEmpty() && this.dynTicks % this.scene.dynamicEvery == 0) {
            this.runServerCommand(this.scene.dynamicCycle.get(this.dynIndex++ % this.scene.dynamicCycle.size()));
         }

         if (this.scene.walkX != 0.0 || this.scene.walkZ != 0.0) {
            this.walkOffsetX = this.walkOffsetX + this.scene.walkX;
            this.walkOffsetZ = this.walkOffsetZ + this.scene.walkZ;
            this.runServerCommand(
               String.format(
                  Locale.ROOT,
                  "tp @p %s %s %s %s %s",
                  this.scene.x + this.walkOffsetX,
                  this.scene.y,
                  this.scene.z + this.walkOffsetZ,
                  this.scene.yaw,
                  this.scene.pitch
               )
            );
         }
      }
   }

   private void enter(BenchController.State next) {
      AetherisClient.LOGGER.info("[bench] {} -> {}", this.state, next);
      this.state = next;
      this.ticksInState = 0;
   }

   private void applyBenchSettings() {
      C_76792751 gs = this.mc.f_58088711;
      gs.f_97289845 = this.config.renderDistance;
      gs.f_35709851 = 260;
      gs.f_70387569 = false;
      Display.setVSyncEnabled(false);
      gs.f_30564865 = false;
      gs.f_76039125 = true;
      gs.f_27112824 = 2;
      gs.f_02308280 = 0;
      gs.f_63869242 = false;
      gs.f_06955029 = Boolean.getBoolean("aetheris.bench.nogui");
      gs.f_33865429 = 0;
      gs.f_24379561 = 70.0F;
      String clouds = System.getProperty("aetheris.bench.clouds", "");
      if (!clouds.isEmpty()) {
         gs.f_03019041 = "off".equals(clouds) ? 0 : ("fast".equals(clouds) ? 1 : 2);
      }
   }

   private void startWorld() {
      if (ReplayRun.ON) {
         ReplayRun.begin();
      }

      this.applyBenchSettings();
      if (!this.config.keepWorld) {
         this.mc.m_98129977().m_45678673(this.scenes.worldName);
      }

      String world = this.scene.flat() ? this.scenes.worldName + "-flat" : this.scenes.worldName;
      if (!this.config.keepWorld && this.scene.flat()) {
         this.mc.m_98129977().m_45678673(world);
      }

      C_06007608 ws = new C_06007608(
            this.scenes.worldSeed, C_36868821.f_11202516, true, false, this.scene.flat() ? C_61837504.f_74160535 : C_61837504.f_99408143
         )
         .m_53339308();
      if (this.scene.flat() && this.scene.worldGenerator != null) {
         ws.m_28886047(this.scene.worldGenerator);
      }

      this.enter(BenchController.State.WORLD_LOADING);
      AetherisClient.LOGGER.info("[bench] creating world '{}' with seed {}{}", world, this.scenes.worldSeed, this.scene.flat() ? " (flat)" : "");
      this.mc.m_16362034(world, world, ws);
   }

   private void beginBuild() {
      this.applyBenchSettings();
      this.queue.clear();
      this.queue.addAll(this.scenes.common);
      String time = System.getProperty("aetheris.bench.time", "").trim();
      if (!time.isEmpty()) {
         this.queue.add("time set " + time);
      }

      this.queue.addAll(this.scene.commands);
      this.queue.add("@wait 20");
      String extra = System.getProperty("aetheris.bench.command");
      if (extra != null && !extra.isEmpty()) {
         this.queue.add(extra);
      }

      this.queue.add(this.scene.teleportCommand());
      this.waitTicks = 0;
      this.crowd = BenchCrowd.fromJson(this.scene.crowd);
      this.enter(BenchController.State.BUILD);
   }

   private void runQueue() {
      if (this.waitTicks > 0) {
         this.waitTicks--;
      } else {
         for (int i = 0; i < 4; i++) {
            String cmd = this.queue.poll();
            if (cmd == null) {
               this.forceFlying();
               this.enter(BenchController.State.VERIFY);
               return;
            }

            if (cmd.startsWith("@wait ")) {
               this.waitTicks = Integer.parseInt(cmd.substring(6).trim());
               return;
            }

            this.runServerCommand(cmd);
         }
      }
   }

   private void runServerCommand(String cmd) {
      final C_29144146 server = this.mc.m_37046522();
      if (server != null) {
         server.m_78135006(new Runnable() {
            @Override
            public void run() {
               List<C_49202226> players = server.m_49852985().m_90939046();
               if (!players.isEmpty()) {
                  server.m_27636421().m_64252524(players.get(0), cmd);
               }
            }
         });
      }
   }

   private void forceFlying() {
      final C_29144146 server = this.mc.m_37046522();
      if (server != null) {
         server.m_78135006(new Runnable() {
            @Override
            public void run() {
               List<C_49202226> players = server.m_49852985().m_90939046();
               if (!players.isEmpty()) {
                  C_49202226 p = players.get(0);
                  p.f_77844715.f_77637162 = true;
                  p.f_77844715.f_86452611 = true;
                  p.m_11118191();
               }
            }
         });
      }
   }

   private void verify() {
      if (this.ticksInState % 20 == 0) {
         this.forceFlying();
      }

      int stands = 0;
      List<C_42232651> entities = this.mc.f_26407825.f_97717459;

      for (int i = 0; i < entities.size(); i++) {
         if (entities.get(i) instanceof C_32974152) {
            stands++;
         }
      }

      int tiles = this.mc.f_26407825.f_26916838.size();
      int others = 0;

      for (int ix = 0; ix < entities.size(); ix++) {
         if (entities.get(ix) instanceof C_54810664) {
            others++;
         }
      }

      boolean ok = stands >= this.scene.expectArmorStands
         && tiles >= this.scene.expectTileEntities
         && others >= this.scene.expectPlayers
         && (this.crowd == null || this.crowd.skinned());
      if (ok && this.ticksInState >= 20) {
         this.sceneVerified = true;
         AetherisClient.LOGGER.info("[bench] scene built: {} armor stands, {} tile entities, {} other players", stands, tiles, others);
         this.mc.f_28235293.m_20387035().m_41669221();
         this.quietTicks = 0;
         this.enter(BenchController.State.SETTLE);
      } else if (this.ticksInState > 600) {
         this.sceneVerified = false;
         AetherisClient.LOGGER
            .warn(
               "[bench] scene NOT verified: {} armor stands (want {}), {} tile entities (want {}), {} other players (want {})",
               stands,
               this.scene.expectArmorStands,
               tiles,
               this.scene.expectTileEntities,
               others,
               this.scene.expectPlayers
            );
         this.mc.f_28235293.m_20387035().m_41669221();
         this.quietTicks = 0;
         this.enter(BenchController.State.SETTLE);
      }
   }

   private void settle() {
      if (this.ticksInState % 20 == 0) {
         this.forceFlying();
      }

      boolean idle = ((RenderGlobalAccessor)this.mc.f_48619021).aetheris$getChunksToUpdate().isEmpty();
      this.quietTicks = idle ? this.quietTicks + 1 : 0;
      if (this.quietTicks >= 60 || this.ticksInState > 1800) {
         if (this.quietTicks < 60) {
            AetherisClient.LOGGER.warn("[bench] chunk updates did not settle within {} ticks", 1800);
         }

         int height = this.mc.f_26407825.m_97500331(new C_32594356((int)this.scene.x, 0, (int)this.scene.z)).m_62825721();
         AetherisClient.LOGGER
            .info(
               "[bench] settled; player at {} {} {} (flying={}), terrain height below player {}",
               this.mc.f_28396371.f_78826675,
               this.mc.f_28396371.f_31030949,
               this.mc.f_28396371.f_97691941,
               this.mc.f_28396371.f_77844715.f_86452611,
               height
            );
         long perSecond = ArcFrame.REQUESTED ? 300000L : 40000L;
         int capacity = (int)Math.min(8000000L, Math.max(100000L, this.config.durationSeconds * perSecond));
         this.stats = new FrameStats(capacity);
         this.gpuStats = new FrameStats(capacity);
         this.phaseEndNanos = System.nanoTime() + this.config.warmupSeconds * 1000000000L;
         this.lastFrameNanos = 0L;
         this.enter(BenchController.State.WARMUP);
      }
   }

   public void afterRender() {
      if (this.uiShot != null && this.state == BenchController.State.WARMUP) {
         this.uiShot.afterRender();
      }
   }

   public void onRenderedFrame(long endNanos, long gpuNanos) {
      if (this.state == BenchController.State.RECORD && endNanos >= this.recordStartNanos && endNanos < this.phaseEndNanos) {
         this.stats.record(endNanos - this.lastFrameNanos);
         this.lastFrameNanos = endNanos;
         this.framesSinceGpu++;
         if (gpuNanos > 0L) {
            if (this.lastGpuNanos > 0L) {
               long per = (gpuNanos - this.lastGpuNanos) / this.framesSinceGpu;

               for (int i = 0; i < this.framesSinceGpu; i++) {
                  this.gpuStats.record(per);
               }
            }

            this.lastGpuNanos = gpuNanos;
            this.framesSinceGpu = 0;
         }
      }
   }

   public void onFrame(long now) {
      BenchController.State s = this.state;
      if (ReplayRun.ON && s == BenchController.State.FINISHED && !this.replayed) {
         if (!ReplayRun.step(this.mc, now)) {
            this.replayed = true;
            this.mc.m_12353564();
         }
      } else {
         if (TurnPairs.CAMERA && (s == BenchController.State.WARMUP || s == BenchController.State.RECORD) && !EntityAbShot.holdTasks) {
            TurnPairs.turn(this.mc, now);
         }

         if (this.crowd != null && (s == BenchController.State.WARMUP || s == BenchController.State.RECORD) && !EntityAbShot.holdTasks) {
            CrowdOver.slide(now);
         }

         if (s == BenchController.State.RECORD) {
            if (now >= this.phaseEndNanos) {
               PresentDefer.drain();
               ArcFrame.drain();
               this.finish();
            }
         } else if (s == BenchController.State.WARMUP && now >= this.phaseEndNanos) {
            if (SCENE_SHOT && SHOT_SCREEN != null && !this.shotScreenOpened) {
               this.shotScreenOpened = true;
               C_85740840 video = new C_42672517(null, this.mc.f_58088711);
               C_85740840 shaders = new ShadersScreen(video);
               C_85740840 shot = "shaders".equals(SHOT_SCREEN) ? shaders : video;
               if (SHOT_SCREEN.startsWith("options")) {
                  ShaderOptionsScreen o = new ShaderOptionsScreen(shaders, Shaders.selected());
                  shot = SHOT_SCREEN.startsWith("options:") ? o.testScreen(SHOT_SCREEN.substring(8)) : o;
               }

               String var10 = SHOT_SCREEN;
               switch (var10) {
                  case "pause":
                     shot = new C_55401126();
                     break;
                  case "gameoptions":
                     shot = new C_88528069(null, this.mc.f_58088711);
                     break;
                  case "client":
                     shot = new AetherisScreen(null);
                     break;
                  case "inventory":
                     shot = new C_85589673(this.mc.f_28396371);
                     break;
                  case "chest":
                     shot = new C_80147496(this.mc.f_28396371.f_29439708, new C_22967193("Chest", false, 27));
               }

               this.mc.m_52715402(shot);
               this.phaseEndNanos = now + 2500000000L;
               return;
            }

            if (TurnPhases.ON) {
               if (TurnPhases.step(this.mc, now)) {
                  return;
               }

               now = System.nanoTime();
            } else if (TurnPairs.PAIRS > 0) {
               if (TurnPairs.step(this.mc, this.scene.id, now)) {
                  return;
               }

               now = System.nanoTime();
            } else if (SCENE_SHOT) {
               int ab = EntityAbShot.ON
                  ? EntityAbShot.step(this.mc, "bench-" + this.scene.id + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")))
                  : -1;
               if (ab > 0) {
                  return;
               }

               if (ab < 0) {
                  this.saveSceneShot();
               }

               now = System.nanoTime();
            }

            AetherisClient.LOGGER.info("[bench] recording for {}s", this.config.durationSeconds);
            ArcBridge.resetStats();
            ArcFrame.resetStats();
            if (GpuProf.ON) {
               GpuProf.reset();
            }

            PresentDefer.restartSweep();
            this.state = BenchController.State.RECORD;
            this.ticksInState = 0;
            this.phaseEndNanos = now + this.config.durationSeconds * 1000000000L;
            this.recordStartNanos = now;
            this.lastFrameNanos = now;
            this.lastGpuNanos = 0L;
            this.framesSinceGpu = 0;
            this.presentsAtStart = PresentDefer.presents();
            this.swapNanosAtStart = PresentDefer.swapNanos();
            this.waitNanosAtStart = PresentDefer.fenceWaitNanos();
            this.markerFramesAtStart = PresentDefer.markerConfirmedFrames();
            this.blitSkippedAtStart = PresentDefer.blitSkipped();
            this.postponedAtStart = PresentDefer.postponedPresents();
            this.vignetteSkippedAtStart = VignetteSkip.skipped();
            this.loopFrames = 0L;
         }

         if (this.state == BenchController.State.RECORD) {
            this.loopFrames++;
            if (SWAY) {
               this.sway((now - this.recordStartNanos) / 1.0E9);
            }
         }
      }
   }

   private void sway(double t) {
      C_57778754 p = this.mc.f_28396371;
      if (p != null) {
         double x = this.scene.x + 1.2 * Math.sin(t * 0.9);
         double z = this.scene.z + 1.2 * Math.sin(t * 0.55);
         p.m_03000503(
            x,
            this.scene.y + 0.4 * (1.0 + Math.sin(t * 0.7)),
            z,
            this.scene.yaw + (float)(70.0 * Math.sin(t * 0.8)),
            this.scene.pitch + (float)(35.0 * Math.sin(t * 1.3))
         );
         p.f_59999765 = p.f_09368719 = p.f_78826675;
         p.f_90348373 = p.f_93723721 = p.f_31030949;
         p.f_88346412 = p.f_84066837 = p.f_97691941;
         p.f_74900774 = p.f_80130373;
         p.f_45219594 = p.f_03549461;
         this.mc.f_58088711.f_33865429 = t % 20.0 >= 15.0 ? 1 : 0;
      }
   }

   private void saveSceneShot() {
      String name = "bench-" + this.scene.id + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".png";
      C_51413985.m_82944719(this.mc.f_25803373, name, this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
      AetherisClient.LOGGER.info("[bench] scene screenshot: screenshots/{}", name);
   }

   private void finish() {
      this.state = BenchController.State.FINISHED;
      CrowdOver.end();
      CrowdTags.restore(this.mc);
      if (FrameTrace.ON) {
         FrameTrace.dump(this.recordStartNanos, this.phaseEndNanos);
      }

      BenchReport report = new BenchReport();
      report.stats = this.stats.summarize();
      report.droppedFrames = this.stats.getDropped();
      report.presentSeconds = (this.phaseEndNanos - this.recordStartNanos) / 1.0E9;
      if (ArcFrame.countsFrames()) {
         ArcFrame.fillReport(report);
      } else if (PresentDefer.countsGpuFrames()) {
         long markerFrames = PresentDefer.markerConfirmedFrames() - this.markerFramesAtStart;
         report.framesCountedBy = markerFrames <= 0L ? "gpu-fence" : (markerFrames >= report.stats.frames ? "gpu-marker" : "gpu-marker+fence");
         report.presents = PresentDefer.presents() - this.presentsAtStart;
         report.presentDefer = PresentDefer.policy();
         report.swapUsPerPresent = report.presents > 0L ? (PresentDefer.swapNanos() - this.swapNanosAtStart) / 1000.0 / report.presents : 0.0;
         report.fenceWaitUsPerFrame = report.stats.frames > 0 ? (PresentDefer.fenceWaitNanos() - this.waitNanosAtStart) / 1000.0 / report.stats.frames : 0.0;
         report.postponedPresents = PresentDefer.postponedPresents() - this.postponedAtStart;
         if (Opt.blitSkipRequested()) {
            report.blitSkippedFrames = PresentDefer.blitSkipped() - this.blitSkippedAtStart;
         }

         if (Opt.applied().contains("vignetteskip")) {
            report.vignetteSkippedFrames = VignetteSkip.skipped() - this.vignetteSkippedAtStart;
         }

         if (this.gpuStats.getCount() > 0) {
            report.gpuTimestampStats = this.gpuStats.summarize();
         }
      } else {
         report.framesCountedBy = "game-loop";
         report.presents = this.loopFrames;
      }

      report.scene = this.scene.id;
      report.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
      report.warmupSeconds = this.config.warmupSeconds;
      report.durationSeconds = this.config.durationSeconds;
      report.renderDistance = this.mc.f_58088711.f_97289845;
      report.resolution = this.mc.f_31800787 + "x" + this.mc.f_74192110;
      report.glRenderer = GL11.glGetString(7937);
      report.glVersion = GL11.glGetString(7938);
      report.javaVersion = System.getProperty("java.version") + " (" + System.getProperty("java.vm.name") + ")";
      report.jvmArgs = ManagementFactory.getRuntimeMXBean().getInputArguments();
      report.perfMixinsEnabled = PerfMixinPlugin.perfEnabled();
      report.activeOpts = Opt.applied();
      report.clientVersion = AetherisClient.VERSION;
      report.minecraftVersion = "1.8.9";
      report.sceneVerified = this.sceneVerified;
      if (!ArcFrame.active()) {
         ArcBridge.fillReport(report);
      }

      ArcFrame.fillTexMirrorReport(report);
      File file = new File(this.config.outDir, this.scene.id + "-" + report.timestamp + ".json");

      try {
         report.write(file.toPath());
         AetherisClient.LOGGER.info("[bench] RESULT {}", report.summaryLine());
         AetherisClient.LOGGER.info("[bench] report written to {}", file);
      } catch (Exception var4) {
         AetherisClient.LOGGER.error("[bench] could not write report", var4);
      }

      if (GpuProf.ON) {
         GpuProf.write(new File(this.config.outDir, this.scene.id + "-" + report.timestamp + ".gpuprof.csv"));
      }

      if (!ReplayRun.ON) {
         this.mc.m_12353564();
      }
   }

   private void abort(String reason) {
      this.state = BenchController.State.FINISHED;
      CrowdOver.end();
      CrowdTags.restore(this.mc);
      AetherisClient.LOGGER.error("[bench] aborted: {}", reason);
      this.mc.m_12353564();
      new Thread(() -> {
         try {
            Thread.sleep(15000L);
         } catch (InterruptedException var1) {
         }

         Runtime.getRuntime().halt(2);
      }, "aetheris-bench-abort").start();
   }

   private static enum State {
      WAIT_TITLE,
      WORLD_LOADING,
      BUILD,
      VERIFY,
      SETTLE,
      WARMUP,
      RECORD,
      FINISHED;
   }
}
