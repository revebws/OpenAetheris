package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.shaders.Shaders;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.LongSupplier;
import net.minecraft.client.Minecraft;

final class PauseChecks {
   private static final long SECOND = 1000000000L;
   private static final int FRAMES = 30;
   private static final int BEFORE = 10;
   private static final int AFTER = 10;
   private static final int BLOCK = 4;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private long deadline;
   private String packBefore;
   private int clouds;
   private int particles;

   PauseChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   void build(LongSupplier at, String pack) {
      if (!pack.isEmpty()) {
         this.step(() -> {
            this.clouds = this.mc.f_58088711.f_03019041;
            this.particles = this.mc.f_58088711.f_02308280;
            this.mc.f_58088711.f_03019041 = 0;
            this.mc.f_58088711.f_02308280 = 2;
            AetherisCore.get().modules.video.vignette.set(false);
            this.rs.advanced.set(true);
            this.rs.customFps.set(60.0);
            this.rs.videoSize.set(RecordingSettings.VideoSize.P1080);
            this.rs.speed.set(1.0);
            this.rs.blurMode.set(RecordingSettings.BlurMode.OFF);
            this.rs.hud.set(RecordingSettings.Hud.HIDDEN);
            this.packBefore = Shaders.selected();
            if (Shaders.supported()) {
               Shaders.select(pack);
            }
         });
         PauseChecks.Video paused = new PauseChecks.Video();
         PauseChecks.Video plain = new PauseChecks.Video();
         PauseChecks.Video again = new PauseChecks.Video();
         PauseChecks.Video unsettled = new PauseChecks.Video();
         this.export(paused, at, true, false);
         this.export(plain, at, false, false);
         this.export(again, at, false, false);
         this.export(unsettled, at, true, true);
         this.step(() -> {
            if (Replay.session() != null && Shaders.supported()) {
               this.judge(paused, plain, again, unsettled);
            }

            Shaders.select(this.packBefore);
            this.mc.f_58088711.f_03019041 = this.clouds;
            this.mc.f_58088711.f_02308280 = this.particles;
            AetherisCore.get().modules.video.vignette.reset();
            this.rs.advanced.reset();
            this.rs.customFps.reset();
            this.rs.videoSize.reset();
            this.rs.speed.reset();
            this.rs.blurMode.reset();
            this.rs.hud.reset();
            this.t.waitMillis(300L);
         });
      }
   }

   private void export(PauseChecks.Video to, LongSupplier at, boolean pause, boolean unsettled) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null && Shaders.supported()) {
            ExportJob.testUnsettled = unsettled;
            ExportJob.testPixels = (rgba, bytes) -> to.renders.add(blocks(rgba, this.mc.f_31800787, this.mc.f_74192110));
            long middle = at.getAsLong() * 1000000L;
            long half = 250000000L;
            String err = s.startExport(middle - half, middle + half);
            to.job = s.export();
            to.state = String.valueOf(err);
            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      if (pause) {
         this.step(() -> {
            if (to.job != null) {
               if (to.job.frames() < 10 && to.job.active() && System.nanoTime() < this.deadline) {
                  this.t.stepIndex--;
                  this.t.waitMillis(1L);
               } else {
                  this.escape();
                  this.t.waitMillis(400L);
               }
            }
         });
         this.step(() -> {
            if (to.job != null && to.job.state() == ExportJob.State.PAUSED) {
               to.pausedAt = to.job.frames();
               this.escape();
            }
         });
      }

      this.step(() -> {
         if (to.job != null) {
            if ((to.job.active() || to.job.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
               this.t.stepIndex--;
               this.t.waitMillis(20L);
            } else {
               ExportJob.testPixels = null;
               ExportJob.testUnsettled = false;
               to.state = to.job.state() + (to.job.error() == null ? "" : " " + to.job.error());
               to.settles = to.job.settles();
               if (!Boolean.getBoolean("aetheris.uitest.replay.keep")) {
                  to.job.out.delete();
               }
            }
         }
      });
   }

   private void escape() {
      if (this.mc.f_70816363 instanceof ReplayScreen) {
         ((ReplayScreen)this.mc.f_70816363).testKey(1);
      }
   }

   private void judge(PauseChecks.Video paused, PauseChecks.Video plain, PauseChecks.Video again, PauseChecks.Video unsettled) {
      boolean whole = true;
      StringBuilder about = new StringBuilder();
      PauseChecks.Video[] all = new PauseChecks.Video[]{paused, plain, again, unsettled};
      String[] names = new String[]{"paused", "not paused", "not paused, again", "paused, unsettled"};

      for (int i = 0; i < all.length; i++) {
         whole &= all[i].renders.size() == 30 && all[i].state.equals("DONE");
         about.append(i == 0 ? "" : "; ")
            .append(names[i])
            .append(": ")
            .append(all[i].state)
            .append(", ")
            .append(all[i].renders.size())
            .append(" frames, ")
            .append(all[i].settles)
            .append(" renders to settle");
         if (all[i].pausedAt >= 0) {
            about.append(", paused at ").append(all[i].pausedAt);
         }

         if (all[i].job != null) {
            about.append(" (").append(all[i].job.out.getName()).append(')');
         }
      }

      for (PauseChecks.Video v : new PauseChecks.Video[]{paused, unsettled}) {
         whole &= v.pausedAt >= 10 && v.pausedAt < 20;
      }

      this.t.check("Replay: half a second with a shader pack is exported with and without a pause", whole, about.toString());
      if (whole) {
         double noise = 0.0;

         for (int i = 0; i < 30; i++) {
            noise = Math.max(noise, apart(again, plain, i));
         }

         double most = 0.0;

         for (int i = paused.pausedAt; i < Math.min(30, paused.pausedAt + 10); i++) {
            most = Math.max(most, apart(paused, plain, i));
         }

         this.t
            .check(
               "Replay: after a pause a video with a shader pack goes on as without one",
               paused.settles > plain.settles && most <= 2.0 * noise + 0.5,
               String.format(Locale.ROOT, "of 255 levels: at most %.2f in the %d frames after it, two exports without a pause at most %.2f. ", most, 10, noise)
                  + "Paused"
                  + around(paused, plain, paused.pausedAt)
                  + ". Not paused"
                  + around(again, plain, paused.pausedAt)
                  + ". Note, paused and not settled"
                  + around(unsettled, plain, unsettled.pausedAt)
            );
      }
   }

   private static String around(PauseChecks.Video v, PauseChecks.Video plain, int pausedAt) {
      StringBuilder s = new StringBuilder();

      for (int i = Math.max(0, pausedAt - 2); i < Math.min(30, pausedAt + 10); i++) {
         s.append(i == pausedAt ? " | " : " ")
            .append(String.format(Locale.ROOT, "%.2f(%+.2f)", apart(v, plain, i), light(v.renders.get(i)) - light(plain.renders.get(i))));
      }

      return s.toString();
   }

   private static double apart(PauseChecks.Video a, PauseChecks.Video b, int frame) {
      byte[] x = a.renders.get(frame);
      byte[] y = b.renders.get(frame);
      if (x.length != y.length) {
         return 255.0;
      } else {
         long sum = 0L;

         for (int i = 0; i < x.length; i++) {
            sum += Math.abs((x[i] & 255) - (y[i] & 255));
         }

         return (double)sum / x.length;
      }
   }

   private static double light(byte[] blocks) {
      long sum = 0L;

      for (byte b : blocks) {
         sum += b & 255;
      }

      return (double)sum / blocks.length;
   }

   private static byte[] blocks(byte[] rgba, int w, int h) {
      int across = w / 4;
      int down = h / 4;
      byte[] means = new byte[across * down * 3];
      int[] row = new int[across * 3];

      for (int y = 0; y < down; y++) {
         Arrays.fill(row, 0);

         for (int line = 0; line < 4; line++) {
            int i = (y * 4 + line) * w * 4;

            for (int x = 0; x < across * 4; i += 4) {
               int to = x / 4 * 3;
               row[to] += rgba[i] & 255;
               row[to + 1] = row[to + 1] + (rgba[i + 1] & 255);
               row[to + 2] = row[to + 2] + (rgba[i + 2] & 255);
               x++;
            }
         }

         for (int x = 0; x < row.length; x++) {
            means[y * row.length + x] = (byte)(row[x] / 16);
         }
      }

      return means;
   }

   static BufferedImage image(byte[] rgba, int w, int h) {
      BufferedImage image = new BufferedImage(w, h, 1);
      int[] line = new int[w];
      int y = 0;

      for (int i = 0; y < h; y++) {
         for (int x = 0; x < w; i += 4) {
            line[x] = (rgba[i] & 255) << 16 | (rgba[i + 1] & 255) << 8 | rgba[i + 2] & 255;
            x++;
         }

         image.setRGB(0, ArcFrame.full() ? y : h - 1 - y, w, 1, line, 0, w);
      }

      return image;
   }

   private static final class Video {
      final List<byte[]> renders = new ArrayList<>();
      ExportJob job;
      String state = "not started";
      int settles;
      int pausedAt = -1;
   }
}
