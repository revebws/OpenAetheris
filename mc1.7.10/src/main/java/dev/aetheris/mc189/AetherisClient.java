package dev.aetheris.mc189;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.StoredFile;
import dev.aetheris.core.setting.Rainbow;
import dev.aetheris.mc1710.SelfTest;
import dev.aetheris.mc1710.bench.FpsLog;
import dev.aetheris.mc1710.perf.Opt;
import dev.aetheris.mc1710.perf.present.PresentDefer;
import dev.aetheris.mc189.account.AccountManager;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.FramePriority;
import dev.aetheris.mc189.arc.RendererStatus;
import dev.aetheris.mc189.discord.DiscordStatus;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.fixes.SkinsInUse;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.MenuSwap;
import dev.aetheris.mc189.gui.Panorama;
import dev.aetheris.mc189.gui.ScaledScreen;
import dev.aetheris.mc189.gui.ShotPreview;
import dev.aetheris.mc189.gui.WorldsScreen;
import dev.aetheris.mc189.hud.HudPlacement;
import dev.aetheris.mc189.hud.HudRenderer;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.hud.PingSource;
import dev.aetheris.mc189.input.GameKeyBinds;
import dev.aetheris.mc189.input.MenuKey;
import dev.aetheris.mc189.input.ModuleKeys;
import dev.aetheris.mc189.input.RawMouse;
import dev.aetheris.mc189.input.SneakToggle;
import dev.aetheris.mc189.input.SprintToggle;
import dev.aetheris.mc189.modules.PvpModules;
import dev.aetheris.mc189.render.Fullbright;
import dev.aetheris.mc189.replay.Closing;
import dev.aetheris.mc189.replay.Host189;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.RecordingIndicator;
import dev.aetheris.mc189.replay.ReplayClock;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.mc189.settings.ClientLimits;
import dev.aetheris.mc189.start.Baked;
import dev.aetheris.mc189.video.VideoTick;
import dev.aetheris.mc189.worldhud.WorldModules;
import dev.aetheris.replay.ReplayHost;
import java.io.File;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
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
   private static FpsLog fpsLog;
   private static SelfTest selfTest;
   private static boolean renderedThisLoop;
   private static boolean rendererReported;
   private static boolean hudUnderTabList;
   public static boolean suppressFog;
   public static int fogSkipped;
   public static int menuKeyOpens;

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
         File file = new File(mc.f_25803373, "aetheris/config.json");
         core = AetherisCore.init(file.toPath(), client -> {
            client.modules.leaveOut(client.animations);
            client.modules.client.rawInput.visibleWhen(() -> RawMouse.raw() != null);
            client.modules.client.hypixelKey.visibleWhen(() -> false);
            PvpModules.register(client);
            WorldModules.register(client);
            Features.register(client);
            client.modules.overlay = Overlay.LAYOUT;
         });
         C_67935091 resources = (C_67935091)mc.m_11332062();
         resources.m_53526000(Features.SKY);
         resources.m_53526000(Features.CHAT);
         resources.m_53526000(manager -> Panorama.look());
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
         LOGGER.info("Aetheris Client {} initialized for Minecraft 1.7.10 (config: {})", VERSION, file);
         if (!Opt.applied().isEmpty() || !Opt.perfEnabled()) {
            LOGGER.info("[perf] {} applied: {}", Opt.perfEnabled() ? "optimizations" : "none, -Daetheris.perf=false;", Opt.applied());
         }

         DiscordStatus.start();
         fpsLog = FpsLog.createIfRequested();
         selfTest = SelfTest.ifAsked();
         MenuSwap.afterStart(mc);
      }
   }

   public static void onLoopStart() {
      boolean rendered = renderedThisLoop;
      renderedThisLoop = false;
      if (core != null) {
         long now = System.nanoTime();
         if (!rendererReported) {
            rendererReported = true;
            RendererStatus.report(Minecraft.m_20213497());
         }

         FramePriority.game(Minecraft.m_20213497());
         if (ArcFrame.REQUESTED) {
            ArcFrame.loopStart(now);
         }

         if (fpsLog != null) {
            fpsLog.onLoop(now, rendered);
         }

         core.config.tick();
         if (selfTest != null) {
            selfTest.onLoopStart();
         }
      }
   }

   public static void onFrame() {
      renderedThisLoop = true;
      if (core != null && !gpuCounts()) {
         core.fpsCounter.onFrame(System.nanoTime());
      }
   }

   public static boolean gpuCounts() {
      return ArcFrame.full() || PresentDefer.countsGpuFrames();
   }

   public static boolean renderedThisLoop() {
      return renderedThisLoop;
   }

   public static void onRenderedFrame(long cpuEndNanos) {
      if (core != null) {
         core.fpsCounter.onFrame(cpuEndNanos);
         if (fpsLog != null) {
            fpsLog.onRenderedFrame(cpuEndNanos);
         }
      }
   }

   public static void onRenderedFrame(long cpuEndNanos, long gpuNanos) {
      onRenderedFrame(cpuEndNanos);
   }

   public static void onTickEnd(Minecraft mc) {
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
         DiscordStatus.tick(mc);
         ClientLimits.onTickEnd(mc, core);
         VideoTick.onTickEnd(mc, core);
         Features.tick(mc);
         SprintToggle.onTickEnd(mc, core.toggleSprint);
         SneakToggle.update(mc, Features.TOGGLE_SNEAK);
         Fullbright.onTickEnd(mc, core.fullbright);
         PingSource.onTickEnd(mc, core.pingCounter);
         SkinsInUse.onTickEnd(mc);
         PvpModules.tick(mc);
         WorldModules.tick(mc);
         HudPlacement.tick(mc, core);
         Recorder.tickEnd(mc);
         Closing.tick(mc);
         if (selfTest != null) {
            selfTest.onTickEnd();
         }
      }
   }

   public static void onShutdown() {
      onExit("recordings", Recorder::shutdown);
      saveAll();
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
      if (core != null) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableLighting();
         GlStateManager.enableAlpha();
         hud.render(mc, core, mc.f_70816363);
         GlStateManager.disableDepth();
         hudUnderTabList = true;
      }
   }

   public static void renderHud(Minecraft mc) {
      if (core != null) {
         if (!hudUnderTabList) {
            hud.render(mc, core, mc.f_70816363);
         }

         hudUnderTabList = false;
         RecordingIndicator.draw(mc, core);
         ShotPreview.draw(mc);
         AetherisScreen.drawExit(mc);
         GlStateManager.enableDepth();
      }
   }
}
