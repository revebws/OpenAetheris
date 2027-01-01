package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.LookScreen;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.render.blur.BlurTime;
import dev.aetheris.replay.Playtime;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.ReplayIndex;
import dev.aetheris.replay.ViewChoice;
import java.io.IOException;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_53396390;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_93187338;

public final class Replay {
   static final String NO_MEMORY = "This recording is too long for the game's memory. Give the game more memory in the launcher.";
   private static ReplaySession session;
   public static final int KEY_FORWARD = 1;
   public static final int KEY_LEFT = 2;
   public static final int KEY_BACK = 4;
   public static final int KEY_RIGHT = 8;
   public static final int KEY_ATTACK = 16;
   public static final int KEY_USE = 32;
   public static final int KEY_JUMP = 64;
   public static final int KEY_SPRINT = 128;
   public static final int KEY_SNEAK = 256;
   public static final int KEY_SPRINT_HELD = 1024;
   public static final int KEY_SNEAK_HELD = 2048;
   public static final int KEY_FLYING = 4096;

   private Replay() {
   }

   public static boolean active() {
      return session != null;
   }

   public static ReplaySession session() {
      return session;
   }

   public static Recording recording() {
      ReplaySession s = session;
      return s == null ? null : s.rec;
   }

   public static boolean singleplayer(boolean now) {
      ReplaySession s = session;
      return s == null ? now : s.rec.singleplayer;
   }

   public static Playtime playtime(boolean session) {
      ReplaySession s = Replay.session;
      return s == null ? null : s.playtime(session);
   }

   public static boolean attacksUnknown() {
      ReplaySession s = session;
      return s != null && !s.rec.attacks;
   }

   public static boolean oldMessage() {
      ReplaySession s = session;
      return s != null && s.describing();
   }

   static String refusal(boolean open, boolean joining, boolean inWorld) {
      return open ? "A recording is already open." : (joining ? "You are joining a server." : (inWorld ? "Leave the world first." : null));
   }

   public static String start(Recording rec, ReplayIndex index) {
      Minecraft mc = Minecraft.m_20213497();
      String refused = refusal(session != null, mc.f_70816363 instanceof C_43496149, mc.f_26407825 != null);
      if (refused != null) {
         return refused;
      } else {
         Throwable failed = begun(() -> {
            session = new ReplaySession(mc, rec, index);
            Recorder.refresh();
            session.begin();
         }, Replay::close);
         if (failed == null) {
            return null;
         } else {
            AetherisClient.LOGGER.warn("Replay could not start", failed);
            return failed instanceof OutOfMemoryError
               ? "This recording is too long for the game's memory. Give the game more memory in the launcher."
               : "The recording could not be opened: " + failed.getMessage();
         }
      }
   }

   static Throwable begun(Replay.Begin begin, Runnable close) {
      try {
         begin.run();
         return null;
      } catch (Throwable var5) {
         try {
            close.run();
         } catch (Throwable var4) {
            var5.addSuppressed(var4);
         }

         return var5;
      }
   }

   public static void openAsync(Recording rec, DoubleConsumer progress, Consumer<String> done) {
      openAsync(rec, progress, () -> true, done);
   }

   public static void openAsync(Recording rec, DoubleConsumer progress, BooleanSupplier wanted, Consumer<String> done) {
      Minecraft mc = Minecraft.m_20213497();
      Thread t = new Thread(
         () -> {
            ReplayIndex index;
            try {
               index = ReplayIndex.build(rec.stream(), progress);
            } catch (RuntimeException | IOException var7) {
               AetherisClient.LOGGER.warn("Could not read recording {}", rec.dir, var7);
               mc.m_78135006(() -> done.accept("Could not read the recording: " + var7.getMessage()));
               return;
            } catch (Throwable var8) {
               AetherisClient.LOGGER.warn("Could not read recording {}", rec.dir, var8);
               mc.m_78135006(
                  () -> done.accept(
                     var8 instanceof OutOfMemoryError
                        ? "This recording is too long for the game's memory. Give the game more memory in the launcher."
                        : "Could not read the recording: " + var8
                  )
               );
               return;
            }

            mc.m_78135006(() -> done.accept(opened(index.count, wanted, () -> start(rec, index))));
         },
         "Aetheris recording index"
      );
      t.setDaemon(true);
      t.start();
   }

   static String opened(int frames, BooleanSupplier wanted, Supplier<String> start) {
      return frames == 0 ? "The recording is empty." : (!wanted.getAsBoolean() ? "You went on to something else while the recording was read." : start.get());
   }

   public static void close() {
      close(true);
   }

   static void close(boolean goesOn) {
      ReplaySession s = session;
      if (s != null) {
         try {
            s.end();
         } finally {
            session = null;
            Recorder.refresh();
            if (goesOn) {
               s.leaveLook();
            }
         }
      }
   }

   public static void afterTimer(Minecraft mc, C_82837181 timer) {
      ReplaySession s = session;
      if (s != null) {
         int before = s.ticksApplied();
         timer.f_09102819 = s.prepareFrame();
         timer.f_92994442 = 0;
         if (session != null && s.ticksApplied() == before && mc.f_70816363 != null) {
            mc.f_70816363.m_28042391();
         }
      }
   }

   public static void beforeDisplayUpdate() {
      ReplaySession s = session;
      if (s != null && s.export != null) {
         s.export.endGl();
      } else if (s != null && s.preview != null) {
         s.preview.endGl();
      }
   }

   public static void savingOptions(boolean begin) {
      ReplaySession s = session;
      if (s != null) {
         if (begin) {
            s.own.beforeSave();
         } else {
            s.own.afterSave();
         }
      }
   }

   public static boolean exporting() {
      ReplaySession s = session;
      return s != null && (s.export != null || s.preview != null && s.preview.working());
   }

   public static boolean capturing() {
      ReplaySession s = session;
      return s != null && (s.export != null && s.export.capturing() || s.preview != null && s.preview.capturing());
   }

   public static BlurTime blurTime() {
      ReplaySession s = session;
      if (s == null) {
         return null;
      } else {
         return s.export != null ? s.export.blurTime() : (s.preview != null && s.preview.working() ? s.preview.blurTime() : null);
      }
   }

   public static void beforeRenderWorld() {
      ReplaySession s = session;
      if (s != null) {
         s.beforeRenderWorld();
      }
   }

   public static void beforeTerrain(C_93187338 camera, float partialTicks) {
      ReplaySession s = session;
      if (s != null && s.export != null) {
         s.export.beforeTerrain(camera, partialTicks);
      } else if (s != null && s.preview != null) {
         s.preview.beforeTerrain(camera, partialTicks);
      }
   }

   public static float fov(float vanilla) {
      ReplaySession s = session;
      return s != null ? s.fov() : vanilla;
   }

   public static boolean interceptScreen(Minecraft mc, C_85740840 screen) {
      ReplaySession s = session;
      if (s == null || screen instanceof ReplayScreen || screen instanceof AetherisScreen || LookScreen.partOf(screen)) {
         return false;
      } else if (screen != null) {
         if (screen instanceof C_87711245 && !(screen instanceof C_85589673)) {
            ScaledResolution res = new ScaledResolution(mc);
            screen.m_55923303(mc, res.m_39119333(), res.m_16103615());
            s.packetScreen = screen;
         }

         return true;
      } else {
         s.packetScreen = null;
         return mc.f_70816363 instanceof ReplayScreen || LookScreen.partOf(mc.f_70816363);
      }
   }

   public static boolean muteSound(C_53396390 sound) {
      return session != null && !(sound instanceof ReplaySounds.Sound) && !"gui.button.press".equals(sound.m_45862396().m_88974028());
   }

   public static Boolean chatOpen() {
      ReplaySession s = session;
      return s == null ? null : s.recordedChatOpen();
   }

   public static boolean keyDown(int key) {
      ReplaySession s = session;
      return s != null && (s.recordedKeys() & key) != 0;
   }

   public static boolean playerListDown() {
      return keyDown(512);
   }

   public static boolean inGame() {
      ReplaySession s = session;
      return s != null && s.tickScreen() == 0;
   }

   public static boolean drawsScreen() {
      ReplaySession s = session;
      if (s != null && s.menusShown()) {
         int kind = s.recordedScreen();
         return kind == 2 || kind == 3 || kind == 4;
      } else {
         return false;
      }
   }

   public static long screenOpenFor(long cap) {
      ReplaySession s = session;
      return s == null ? cap : s.screenOpenFor(cap);
   }

   public static C_57778754 createPlayer(Minecraft mc, C_64041439 world, C_88014908 handler, C_00535600 stats) {
      return new ReplayPlayer(mc, world, handler, stats);
   }

   public static RecordedWindow window() {
      ReplaySession s = session;
      return s == null ? null : s.window();
   }

   public static boolean hideHud() {
      ReplaySession s = session;
      return s != null && s.hudHidden();
   }

   public static C_40996800 watched() {
      ReplaySession s = session;
      return s == null ? null : s.camera.now();
   }

   public static C_57778754 hand() {
      ReplaySession s = session;
      return s == null ? null : s.camera.hand();
   }

   public static C_57778754 handTick() {
      ReplaySession s = session;
      if (s == null) {
         return null;
      } else {
         s.camera.handTick();
         return s.camera.hand();
      }
   }

   public static boolean noHand() {
      ReplaySession s = session;
      return s != null && !s.view().hand.get();
   }

   public static boolean noNames() {
      ReplaySession s = session;
      return s != null && !s.view().names.get();
   }

   public static long timeOfDay() {
      ReplaySession s = session;
      return s == null ? -1L : s.view().timeOfDay();
   }

   public static ViewChoice.Weather weather() {
      ReplaySession s = session;
      return s == null ? ViewChoice.Weather.RECORDED : s.view().weather.get();
   }

   interface Begin {
      void run() throws IOException;
   }
}
