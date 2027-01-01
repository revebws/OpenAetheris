package dev.aetheris.mc189;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.StoredFile;
import dev.aetheris.core.setting.Rainbow;
import dev.aetheris.mc189.account.AccountManager;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.EntityCode;
import dev.aetheris.mc189.arc.FramePriority;
import dev.aetheris.mc189.arc.RendererStatus;
import dev.aetheris.mc189.arc.SceneEcho;
import dev.aetheris.mc189.arc.ScenePairs;
import dev.aetheris.mc189.arc.TileKeep;
import dev.aetheris.mc189.bench.BenchController;
import dev.aetheris.mc189.bench.BiomeStress;
import dev.aetheris.mc189.bench.ChunkLoadBench;
import dev.aetheris.mc189.bench.ChunkLoadProbe;
import dev.aetheris.mc189.bench.FpsLog;
import dev.aetheris.mc189.bench.SoakRun;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.CompatCat;
import dev.aetheris.mc189.diag.FrameProf;
import dev.aetheris.mc189.diag.FrameTrace;
import dev.aetheris.mc189.diag.GlSyncCount;
import dev.aetheris.mc189.diag.SlowFrames;
import dev.aetheris.mc189.diag.SoundLoad;
import dev.aetheris.mc189.diag.SoundPlays;
import dev.aetheris.mc189.diag.SoundReloadStress;
import dev.aetheris.mc189.discord.DiscordStatus;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.fixes.SkinsInUse;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.MenuSwap;
import dev.aetheris.mc189.gui.Panorama;
import dev.aetheris.mc189.gui.ScaledScreen;
import dev.aetheris.mc189.gui.ShaderNotice;
import dev.aetheris.mc189.gui.ShotPreview;
import dev.aetheris.mc189.gui.WorldsScreen;
import dev.aetheris.mc189.hud.HudPlacement;
import dev.aetheris.mc189.hud.HudRenderer;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.hud.PingSource;
import dev.aetheris.mc189.input.GameKeyBinds;
import dev.aetheris.mc189.input.MenuKey;
import dev.aetheris.mc189.input.ModuleKeys;
import dev.aetheris.mc189.input.SneakToggle;
import dev.aetheris.mc189.input.SprintToggle;
import dev.aetheris.mc189.modules.PvpModules;
import dev.aetheris.mc189.perf.light.LightMemo;
import dev.aetheris.mc189.perf.present.PresentDefer;
import dev.aetheris.mc189.render.Fullbright;
import dev.aetheris.mc189.replay.Closing;
import dev.aetheris.mc189.replay.Host189;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.RecordingIndicator;
import dev.aetheris.mc189.replay.ReplayClock;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.mc189.settings.ClientLimits;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.mc189.start.Baked;
import dev.aetheris.mc189.uitest.AloneChecks;
import dev.aetheris.mc189.uitest.CompatShots;
import dev.aetheris.mc189.uitest.GuiBatchShots;
import dev.aetheris.mc189.uitest.HurtShots;
import dev.aetheris.mc189.uitest.UiTestController;
import dev.aetheris.mc189.video.VideoTick;
import dev.aetheris.mc189.worldhud.WorldModules;
import dev.aetheris.replay.ReplayHost;
import java.io.File;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_67935091;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class AetherisClient {
   public static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final String VERSION = Baked.on()
      ? Baked.version()
      : FabricLoader.getInstance().getModContainer("aetheris").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
   private static AetherisCore core;
   private static HudRenderer hud;
   private static BenchController bench;
   private static UiTestController uiTest;
   private static GuiBatchShots guiShots;
   private static CompatShots compatShots;
   private static HurtShots hurtShots;
   private static FpsLog fpsLog;
   private static ChunkLoadBench chunkBench;
   private static SoakRun soak;
   public static boolean suppressFog;
   public static int fogSkipped;
   public static int menuKeyOpens;
   private static boolean rendererReported;
   private static boolean hudUnderTabList;
   public static boolean hudOverTabList;

   private AetherisClient() {
   }

   public static AetherisCore core() {
      return core;
   }

   public static HudRenderer hud() {
      return hud;
   }

   public static void init(Minecraft mc) {
      if (core == null) {
         ReplayHost.set(new Host189());
         EntityCode.prepare();
         File file = new File(mc.f_25803373, "aetheris/config.json");
         core = AetherisCore.init(file.toPath(), client -> {
            PvpModules.register(client);
            WorldModules.register(client);
            Features.register(client);
            client.modules.overlay = Overlay.LAYOUT;
         });
         ((C_67935091)mc.m_11332062()).m_53526000(Features.SKY);
         ((C_67935091)mc.m_11332062()).m_53526000(Features.CHAT);
         ((C_67935091)mc.m_11332062()).m_53526000(manager -> Panorama.look());
         hud = new HudRenderer();
         Rainbow.clock(ReplayClock::nanos);
         MenuKey.bind(mc, core.modules.client.openGuiKey);
         core.profiles.setKeyBinds(new GameKeyBinds(mc.f_58088711));
         core.modules.client.menuSize.observe(ScaledScreen::sizeChanged);
         core.modules.client.menuView.observe(Panorama::look);
         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            saveAll();
            onExit("files", StoredFile::flushAll);
         }, "aetheris-config-save"));
         LOGGER.info("Aetheris Client {} initialised (config: {})", VERSION, file);
         FramePriority.clientThread();
         LightMemo.clientThread();
         DiscordStatus.start();
         Shaders.init();
         AloneChecks.refuse();
         bench = BenchController.createIfRequested(mc);
         uiTest = UiTestController.createIfRequested(mc);
         guiShots = GuiBatchShots.createIfRequested(mc);
         compatShots = CompatShots.createIfRequested(mc);
         hurtShots = HurtShots.createIfRequested(mc);
         fpsLog = FpsLog.createIfRequested();
         chunkBench = ChunkLoadBench.createIfRequested(mc);
         soak = SoakRun.createIfRequested(mc);
         MenuSwap.afterStart(mc);
      }
   }

   public static void onFrame() {
      if (core != null) {
         if (SlowFrames.ON) {
            SlowFrames.loop();
         }

         Recorder.frameStart();
         FramePriority.game(Minecraft.m_20213497());
         if (SoundReloadStress.COUNT > 0) {
            SoundReloadStress.frame(Minecraft.m_20213497());
         }

         if (SoundPlays.ON) {
            SoundPlays.frame(Minecraft.m_20213497());
         }

         if (SoundLoad.EACH > 0) {
            SoundLoad.frame(Minecraft.m_20213497());
         }

         if (FrameProf.ACTIVE) {
            FrameProf.frameStart(Minecraft.m_20213497().f_40149437);
            FrameProf.start("aetheris.onFrame");
         }

         if (GlSyncCount.ON) {
            GlSyncCount.frame();
         }

         long now = System.nanoTime();
         if (!rendererReported) {
            rendererReported = true;
            RendererStatus.report(Minecraft.m_20213497());
         }

         boolean d3d11Owned = ArcFrame.owned;
         if (ArcFrame.REQUESTED) {
            ArcFrame.loopStart(now);
         }

         if (!PresentDefer.countsGpuFrames() && !d3d11Owned && !ArcFrame.full()) {
            onRenderedFrame(now, -1L);
         }

         if (fpsLog != null) {
            fpsLog.onLoopFrame(now);
         }

         if (ChunkLoadProbe.ON) {
            ChunkLoadProbe.onFrame();
         }

         core.config.tick();
         if (bench != null) {
            bench.onFrame(now);
         } else if (ScenePairs.ON) {
            ScenePairs.frame(Minecraft.m_20213497(), now);
         }

         if (soak != null) {
            soak.onFrame(now);
         }

         if (FrameProf.ACTIVE) {
            FrameProf.end();
         }
      }
   }

   public static void onRenderedFrame(long cpuEndNanos, long gpuNanos) {
      if (core != null) {
         core.fpsCounter.onFrame(cpuEndNanos);
         if (bench != null) {
            bench.onRenderedFrame(cpuEndNanos, gpuNanos);
         }

         if (fpsLog != null) {
            fpsLog.onRenderedFrame(cpuEndNanos);
         }

         if (soak != null) {
            soak.onRenderedFrame(cpuEndNanos);
         }

         if (ChunkLoadProbe.ON) {
            ChunkLoadProbe.onRenderedFrame(cpuEndNanos);
         }
      }
   }

   public static void onFrameEnd() {
      if (bench != null) {
         bench.afterRender();
      }

      if (uiTest != null) {
         uiTest.afterRender();
      }

      if (guiShots != null) {
         guiShots.afterRender();
      }

      if (compatShots != null) {
         compatShots.afterRender();
      }

      if (hurtShots != null) {
         hurtShots.afterRender();
      }
   }

   public static void onTick(Minecraft mc) {
      if (FrameTrace.ON) {
         FrameTrace.tickStart();
      }

      if (SlowFrames.ON) {
         SlowFrames.tickStart();
      }

      if (core != null) {
         EntityCode.tick();
         if (bench != null) {
            bench.onTick();
         }

         if (ChunkLoadProbe.ON) {
            ChunkLoadProbe.onTick(mc);
         }

         if (BiomeStress.COUNT) {
            BiomeStress.tick(mc);
         }

         if (chunkBench != null) {
            chunkBench.onTick();
         }

         if (uiTest != null) {
            uiTest.onTick();
         }
      }
   }

   public static void onTickEnd(Minecraft mc) {
      TileKeep.tick();
      if (FrameTrace.ON) {
         FrameTrace.tickEnd();
      }

      if (SlowFrames.ON) {
         SlowFrames.tickEnd();
      }

      if (core != null) {
         Panorama.tickEnd(mc);
         MenuKey menuKey = MenuKey.get();
         if (menuKey != null) {
            while (menuKey.m_37810647()) {
               if (mc.f_70816363 == null && mc.f_26407825 != null) {
                  menuKeyOpens++;
                  mc.m_52715402(AetherisScreen.reopen(null));
               }
            }
         }

         ModuleKeys.onTickEnd(core);
         Recorder.tickEnd(mc);
         Closing.tick(mc);
         DiscordStatus.tick(mc);
         ClientLimits.onTickEnd(mc, core);
         VideoTick.onTickEnd(mc, core);
         Features.tick(mc);
         SprintToggle.onTickEnd(mc, core.toggleSprint);
         SneakToggle.update(mc, Features.TOGGLE_SNEAK);
         ShaderNotice.onTickEnd(mc);
         Fullbright.onTickEnd(mc, core.fullbright);
         PingSource.onTickEnd(mc, core.pingCounter);
         SkinsInUse.onTickEnd(mc);
         PvpModules.tick(mc);
         WorldModules.tick(mc);
         HudPlacement.tick(mc, core);
      }
   }

   public static void onShutdown() {
      saveAll();
      onExit("scene views", SceneEcho::report);
      onExit("recordings", Recorder::shutdown);
      onExit("files", StoredFile::flushAll);
      onExit("deleted world", WorldsScreen::finishDeleting);
      onExit("screenshots", Screenshots::drain);
      onExit("account", () -> AccountManager.get().shutdown());
   }

   private static void saveAll() {
      if (core != null) {
         onExit("config", core.config::saveNow);
      }

      onExit("waypoints", Features.WAYPOINTS.store::flush);
   }

   private static void onExit(String what, Runnable step) {
      try {
         step.run();
      } catch (Throwable var3) {
         LOGGER.warn("Shutdown: {} failed", what, var3);
      }
   }

   public static void beforeTabList(Minecraft mc) {
      if (core != null && !hudOverTabList) {
         profileHud();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_04437956();
         C_37925375.m_65692258();
         hud.render(mc, core, mc.f_70816363);
         C_37925375.m_34926523();
         C_37925375.m_21251773();
         hudUnderTabList = true;
         profiledHud();
      }
   }

   public static void renderHud(Minecraft mc) {
      if (core != null) {
         profileHud();
         if (!hudUnderTabList) {
            hud.render(mc, core, mc.f_70816363);
         }

         hudUnderTabList = false;
         RecordingIndicator.draw(mc, core);
         ShotPreview.draw(mc);
         AetherisScreen.drawExit(mc);
         C_37925375.m_62426402();
         profiledHud();
      }
   }

   private static void profileHud() {
      if (FrameProf.ON) {
         FrameProf.start("aetheris.hud");
      }

      if (CompatCat.ON) {
         CompatCat.push(19, CompatRecorder.scopeDepth());
      }
   }

   private static void profiledHud() {
      if (CompatCat.ON) {
         CompatCat.pop();
      }

      if (FrameProf.ON) {
         FrameProf.end();
      }
   }
}
