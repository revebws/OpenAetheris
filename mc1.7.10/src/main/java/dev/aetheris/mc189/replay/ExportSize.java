package dev.aetheris.mc189.replay;

import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.perf.fbo.FboBlit;
import dev.aetheris.mc189.video.BorderlessWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.opengl.Display;

public final class ExportSize {
   private static final int MAX_H264 = 4096;
   private static final int MAX_HEVC = 8192;
   private static final int MAX_H264_PIXELS = 9437184;
   private static final int MAX_HEVC_PIXELS = 35651584;
   private static ExportJob job;
   private static boolean applied;
   private static boolean refused;
   private static int windowWidth;
   private static int windowHeight;
   private static int[] monitor;
   private static long monitorAt;
   public static boolean testFills;

   private ExportSize() {
   }

   public static boolean applied() {
      return applied;
   }

   static boolean ready(ExportJob j) {
      return job == j && (applied || refused);
   }

   public static boolean check(Minecraft mc) {
      ReplaySession s = Replay.session();
      ExportJob now = s == null ? null : s.export;
      if (now != null && !now.drawing()) {
         now = null;
      }

      if (now != job) {
         if (applied && now == null) {
            restore(mc);
         }

         job = now;
         refused = false;
      }

      if (job != null && !applied && !refused) {
         apply(mc, job);
      }

      return applied;
   }

   private static void apply(Minecraft mc, ExportJob job) {
      int[] size = job.videoWidth() > 0 ? new int[]{job.videoWidth(), job.videoHeight()} : of(mc, job.size, job.hevc());
      boolean possible = ArcFrame.full() ? ArcFrame.fixedSize(size[0], size[1]) : C_16155876.m_16091954();
      if (!possible) {
         refused = true;
         AetherisClient.LOGGER.warn("Export: the renderer cannot draw at {}x{}, the video has the window's size", size[0], size[1]);
      } else {
         windowWidth = mc.f_31800787;
         windowHeight = mc.f_74192110;
         applied = true;
         AetherisClient.LOGGER.info("Export draws at {}x{} (window {}x{})", size[0], size[1], windowWidth, windowHeight);
         ((MinecraftAccessor)mc).aetheris$resize(size[0], size[1]);
      }
   }

   private static void restore(Minecraft mc) {
      applied = false;
      if (ArcFrame.full()) {
         ArcFrame.fixedSize(0, 0);
      }

      int w = Display.getWidth();
      int h = Display.getHeight();
      if (mc.m_57789599() || w <= 0 || h <= 0) {
         w = windowWidth;
         h = windowHeight;
      }

      ((MinecraftAccessor)mc).aetheris$resize(w, h);
   }

   public static int[] of(RecordingSettings s) {
      Minecraft mc = Minecraft.m_20213497();
      return of(mc, s.videoSize.get(), s.exportCodec() == RecordingSettings.Codec.HEVC);
   }

   private static int[] of(Minecraft mc, RecordingSettings.VideoSize size, boolean hevc) {
      long now = System.nanoTime();
      if (monitor == null || now - monitorAt > 1000000000L) {
         monitor = BorderlessWindow.monitor();
         monitorAt = now;
      }

      return fit(size, monitor[2], monitor[3], mc.f_31800787, mc.f_74192110, hevc);
   }

   static int[] fit(RecordingSettings.VideoSize size, int screenW, int screenH, int windowW, int windowH, boolean hevc) {
      int w = windowW;
      int h = windowH;
      int named = lines(size);
      if (named > 0) {
         w = named * 16 / 9;
         h = named;
      } else if (size == RecordingSettings.VideoSize.SCREEN && screenW >= 16 && screenH >= 16 && (windowW < screenW || windowH < screenH)) {
         w = screenW;
         h = screenH;
      }

      double k = Math.min(1.0, (double)(hevc ? 8192 : 4096) / Math.max(w, h));
      k = Math.min(k, Math.sqrt((hevc ? 35651584 : 9437184) / ((double)w * h)));
      return new int[]{Math.max(16, even(w * k)), Math.max(16, even(h * k))};
   }

   private static int lines(RecordingSettings.VideoSize size) {
      return switch (size) {
         case P720 -> 720;
         case P1080 -> 1080;
         case P1440 -> 1440;
         case P2160 -> 2160;
         case P4320 -> 4320;
         case SCREEN, WINDOW -> 0;
      };
   }

   private static int even(double size) {
      return (int)(size + 1.0E-6) & -2;
   }

   public static boolean show(C_06196994 frame) {
      if (applied && !testFills && !ArcFrame.full()) {
         int w = Display.getWidth();
         int h = Display.getHeight();
         int[] place = place(frame.f_18064323, frame.f_76989541, w, h);
         return place != null && FboBlit.fit(frame, place, w, h);
      } else {
         return false;
      }
   }

   static int[] place(int width, int height, int windowWidth, int windowHeight) {
      if (width >= 1 && height >= 1 && windowWidth >= 1 && windowHeight >= 1) {
         double k = Math.min((double)windowWidth / width, (double)windowHeight / height);
         int w = Math.max(1, (int)Math.round(width * k));
         int h = Math.max(1, (int)Math.round(height * k));
         if (w == windowWidth && h == windowHeight) {
            return null;
         } else {
            int above = (windowHeight - h) / 2;
            return new int[]{(windowWidth - w) / 2, windowHeight - h - above, w, h};
         }
      } else {
         return null;
      }
   }

   public static int shownWidth(int width) {
      return applied && Display.getWidth() > 0 ? Display.getWidth() : width;
   }

   public static int shownHeight(int height) {
      return applied && Display.getHeight() > 0 ? Display.getHeight() : height;
   }
}
