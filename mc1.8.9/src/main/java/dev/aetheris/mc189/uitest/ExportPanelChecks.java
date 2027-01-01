package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Ambience;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.ExportPanel;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.gui.ScaledScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.ExportSize;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.shaders.Shaders;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.zip.CRC32C;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

final class ExportPanelChecks {
   private static final long SECOND = 1000000000L;
   private static final long PART = 250000000L;
   private static final int ACROSS = 32;
   private static final int DOWN = 18;
   private static final boolean VIDEOS = Boolean.getBoolean("aetheris.uitest.replay.panelvideos");
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private final CRC32C crc = new CRC32C();
   private long deadline;
   private int clouds;
   private int particles;
   private int guiScale;
   private int width;
   private int height;
   private String packBefore;
   private CountDownLatch hold;
   private int compared;

   ExportPanelChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private void again(int millis) {
      this.t.stepIndex--;
      this.t.waitMillis(millis);
   }

   void build(LongSupplier chest, String shaderPack) {
      this.step(() -> {
         this.clouds = this.mc.f_58088711.f_03019041;
         this.mc.f_58088711.f_03019041 = 0;
         this.guiScale = this.mc.f_58088711.f_16434998;
         this.width = this.mc.f_31800787;
         this.height = this.mc.f_74192110;
         this.rs.advanced.set(true);
         this.rs.customFps.set(60.0);
         this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
         AetherisCore.get().modules.video.vignette.set(false);
      });
      if (Boolean.getBoolean("aetheris.uitest.replay.speed")) {
         this.speed();
      } else {
         this.compareAll(chest, shaderPack);
         this.pictures();
         this.escape();
      }

      this.step(() -> {
         this.mc.f_58088711.f_03019041 = this.clouds;
         AetherisCore.get().modules.video.vignette.reset();
         this.rs.advanced.reset();
         this.rs.customFps.reset();
         this.rs.videoSize.reset();
         this.rs.showProgress.reset();
      });
   }

   private void compareAll(LongSupplier chest, String shaderPack) {
      LongSupplier start = () -> 1000000000L;
      this.step(() -> {
         this.particles = this.mc.f_58088711.f_02308280;
         this.mc.f_58088711.f_02308280 = 2;
         this.mc.f_49464910.m_86295162(this.mc.f_26407825);
      });
      this.compare("", start, 1);
      this.fails("the graphics card fails", 250000000L, () -> ExportJob.testCardFails(5), () -> ExportJob.testCardFails(0));
      this.fails("the graphics card fails at the last frame", 250000000L, () -> ExportJob.testCardFails(15), () -> ExportJob.testCardFails(0));
      this.step(() -> {
         this.rs.blurMode.set(RecordingSettings.BlurMode.MOTION_BLUR);
         this.rs.blurSamples.set(4.0);
      });
      this.compare(", with motion blur", start, 4);

      for (String how : new String[]{"crash", "hang"}) {
         this.fails(
            "the second encoder " + (how.equals("hang") ? "hangs" : "crashes") + " half way, with motion blur,",
            3333333333L,
            () -> ExportJob.testSecondFails(how),
            () -> ExportJob.testSecondFails(null)
         );
      }

      this.step(() -> {
         this.rs.blurMode.reset();
         this.rs.blurSamples.reset();
         this.rs.hud.set(RecordingSettings.Hud.HIDDEN);
      });
      this.compare(", without the HUD beside an open chest", () -> chest.getAsLong() * 1000000L, 1);
      this.step(() -> {
         this.rs.hud.reset();
         this.mc.f_58088711.f_16434998 = 1;
         this.t.changeResolution(854, 480);
         this.t.waitMillis(200L);
      });
      this.compare(", in a window of 854x480 at the smallest GUI scale", start, 1);
      this.step(() -> {
         this.mc.f_58088711.f_16434998 = this.guiScale;
         this.t.changeResolution(this.width, this.height);
         AetherisCore.get().modules.video.fullscreenMode.set(VideoSettings.FullscreenMode.BORDERLESS);
         this.mc.m_87006267();
         this.t.waitMillis(500L);
      });
      this.compare(", in full screen", start, 1);
      this.step(() -> {
         this.mc.m_87006267();
         this.t.waitMillis(300L);
      });
      this.step(() -> {
         AetherisCore.get().modules.video.fullscreenMode.reset();
         if (this.mc.f_31800787 != this.width || this.mc.f_74192110 != this.height) {
            this.t.changeResolution(this.width, this.height);
         }

         this.t.waitMillis(200L);
      });
      this.inWindow(854, 480);
      this.inWindow(500, 700);
      this.step(() -> {
         this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
         this.t.changeResolution(this.width, this.height);
         this.t.waitMillis(200L);
      });
      if (!shaderPack.isEmpty()) {
         this.step(() -> {
            this.packBefore = Shaders.selected();
            if (Shaders.supported()) {
               Shaders.select(shaderPack);
            }
         });
         this.compare(", with a shader pack", start, 1);
         this.step(() -> Shaders.select(this.packBefore));
      }

      this.step(() -> this.mc.f_58088711.f_02308280 = this.particles);
   }

   private void fails(String what, long length, Runnable set, Runnable reset) {
      ExportJob[] jobs = new ExportJob[2];
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            jobs[1] = s.lastExport();
            set.run();
            String err = s.startExport(1000000000L, 1000000000L + length);
            jobs[0] = s.export();
            if (err != null) {
               this.t.check("Replay: when " + what + " an export starts", false, err);
            }

            this.deadline = System.nanoTime() + 90000000000L;
         }
      });
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            ExportJob j = s == null ? null : s.lastExport();
            if (j != null
               && jobs[0] != null
               && (
                  j == jobs[0]
                     ? j.state() != ExportJob.State.DONE && j.state() != ExportJob.State.FAILED
                     : j == jobs[1] || j.active() || j.state() == ExportJob.State.FINISHING
               )
               && System.nanoTime() < this.deadline) {
               this.again(20);
            }
         }
      );
      this.step(
         () -> {
            reset.run();
            ReplaySession s = Replay.session();
            if (s != null && jobs[0] != null) {
               jobs[1] = s.lastExport();
               if (jobs[1] == jobs[0] && jobs[0].state() == ExportJob.State.DONE && what.contains("second")) {
                  this.t.skipped("Replay: when " + what + " the export begins again", "this graphics card's encoder works alone");
               } else {
                  this.t
                     .check(
                        "Replay: when " + what + " the export begins again without the card's help and ends whole",
                        jobs[1] != jobs[0]
                           && jobs[1].state() == ExportJob.State.DONE
                           && jobs[1].frames() == jobs[1].total()
                           && jobs[1].textured() == 0
                           && jobs[1].out.equals(jobs[0].out)
                           && jobs[1].out.length() > 0L,
                        "first "
                           + jobs[0].state()
                           + " after "
                           + jobs[0].textured()
                           + " renders in textures, then "
                           + jobs[1].state()
                           + ", "
                           + jobs[1].frames()
                           + " of "
                           + jobs[1].total()
                           + " frames, "
                           + jobs[1].error()
                     );
               }
            }
         }
      );
   }

   private ExportPanelChecks.Pixels compare(String how, LongSupplier from, int samples) {
      ExportPanelChecks.Pixels off = new ExportPanelChecks.Pixels();
      ExportPanelChecks.Pixels off2 = new ExportPanelChecks.Pixels();
      ExportPanelChecks.Pixels on = new ExportPanelChecks.Pixels();
      ExportPanelChecks.Pixels early = new ExportPanelChecks.Pixels();
      this.export(off, from, false, false);
      this.export(off2, from, false, false);
      this.export(on, from, true, false);
      this.export(early, from, true, true);
      this.step(
         () -> {
            if (Replay.session() != null && off.job != null) {
               int n = 15 * samples;
               this.t
                  .check(
                     "Replay: the panel is in no frame of the video" + how,
                     on.sums.size() == n && on.own == n && on.drawn >= n,
                     on.width
                        + "x"
                        + on.height
                        + ", "
                        + on.own
                        + " of "
                        + on.sums.size()
                        + " renders are bit for bit the frame before the panel, which was drawn "
                        + on.drawn
                        + " times"
                  );
               this.t
                  .check(
                     "Replay: exports with and without the panel have the same frames in number and no panel without the setting" + how,
                     off.sums.size() == n && off2.sums.size() == n && off.own == n && off2.own == n && off.drawn + off2.drawn == 0,
                     off.sums.size()
                        + " and "
                        + off2.sums.size()
                        + " renders. Note: twice without the panel "
                        + off.same(off2)
                        + " have the same colours, different "
                        + off.differ(off2)
                        + "; with it "
                        + off.same(on)
                        + ", different "
                        + off.differ(on)
                        + "; middle apart by "
                        + off.apart(off2)
                        + " and "
                        + off.apart(on)
                  );
               this.t
                  .check(
                     "Replay: the comparison notices a panel that is drawn into the video" + how,
                     early.sums.size() == n && early.own == 0 && early.drawn >= n,
                     early.own + " of " + early.sums.size() + " renders are the frame before the panel; middle of one apart by " + off.apart(early)
                  );
               this.t
                  .check(
                     "Replay: the encoder reads each render bit for bit in the memory where the game wrote it" + how,
                     on.job != null
                        && early.job != null
                        && on.job.shares()
                        && on.sent.size() == n
                        && on.sent.equals(on.job.encoderSums())
                        && early.sent.equals(early.job.encoderSums()),
                     on.job == null
                        ? ""
                        : "shared "
                           + on.job.shares()
                           + ", "
                           + on.job.textured()
                           + " in textures, "
                           + on.sent.size()
                           + " renders sent, "
                           + on.job.encoderSums().size()
                           + " read"
                  );
               if (ArcFrame.full() || ExportJob.sharesTextures()) {
                  this.t
                     .check(
                        "Replay: the renders of an export stay on the graphics card" + how,
                        on.job != null && on.job.textured() > 0 && (!ArcFrame.full() || early.job.textured() == 0),
                        on.job == null ? "" : on.job.textured() + " of " + n + " renders in textures"
                     );
               }

               int most = Math.max(Math.max(off.particles, off2.particles), Math.max(on.particles, early.particles));
               this.t.check("Replay: no particles are in the exports that are compared" + how, most == 0, "at most " + most);
               this.keep(how, off, off2, on, early);
            }
         }
      );
      return off;
   }

   private void inWindow(int windowW, int windowH) {
      String size = windowW + "x" + windowH;
      String picture = "uitest-export-1080p-" + size + ".png";
      ExportJob[] job = new ExportJob[1];
      this.step(() -> {
         this.rs.videoSize.set(RecordingSettings.VideoSize.P1080);
         this.t.changeResolution(windowW, windowH);
         this.t.waitMillis(300L);
      });
      ExportPanelChecks.Pixels fits = this.compare(", at 1080p from a window of " + size, () -> 1000000000L, 1);
      if (!ArcFrame.full()) {
         ExportPanelChecks.Pixels fills = new ExportPanelChecks.Pixels();
         this.step(() -> ExportSize.testFills = true);
         this.export(fills, () -> 1000000000L, false, false);
         this.step(
            () -> {
               ExportSize.testFills = false;
               this.t
                  .check(
                     "Replay: how a window of " + size + " shows the frame changes nothing in the video",
                     fits.sent.size() > 1 && fits.sent.equals(fills.sent),
                     fits.sent.size() + " and " + fills.sent.size() + " renders"
                  );
               if (fills.job != null) {
                  fills.job.out.delete();
               }
            }
         );
      }

      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.showProgress.set(true);
            this.rs.customFps.set(480.0);
            this.file(picture).delete();
            String err = s.startExport(1000000000L, 2000000000L);
            job[0] = s.export();
            this.t.check("Replay: a 1080p export from a window of " + size + " starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.step(() -> {
         if (job[0] != null && job[0].active() && job[0].frames() < 120 && System.nanoTime() < this.deadline) {
            this.again(20);
         } else {
            this.shown(picture);
         }
      });
      this.waitFor(() -> job[0]);
      this.step(() -> this.t.waitMillis(400L));
      this.step(() -> {
         BufferedImage image = this.read(picture);
         if (image != null && job[0] != null) {
            this.placed(image, windowW, windowH, job[0]);
            if (!ArcFrame.full()) {
               this.bars(image);
            }

            job[0].out.delete();
         } else {
            this.t.check("Replay: there is a picture of the panel in a window of " + size, false, picture);
         }

         this.rs.customFps.set(60.0);
      });
   }

   private void placed(BufferedImage image, int windowW, int windowH, ExportJob job) {
      int w = image.getWidth();
      int h = image.getHeight();
      boolean size = ArcFrame.full() ? w == 1920 && h == 1080 : w == windowW && h == windowH;
      float shown = Math.min((float)windowW / w, (float)windowH / h);
      float unit = Math.min(ScaledScreen.scaleFor(Math.round(w * shown), Math.round(h * shown)), Math.min(w * shown / 304.0F, h * shown / 138.0F)) / shown;
      float left = w / 2.0F - 120.0F * unit;
      float middle = h / 2.0F + 12.0F * unit;
      int x0 = w;
      int y0 = h;
      int y1 = -1;

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            if (((image.getRGB(x, y) ^ -9667073) & 16777215) == 0) {
               x0 = Math.min(x0, x);
               y0 = Math.min(y0, y);
               y1 = Math.max(y1, y);
            }
         }
      }

      float high = y1 - y0 + 1;
      float at = (y0 + y1 + 1) / 2.0F;
      boolean there = y1 >= 0 && Math.abs(x0 - left) <= 3.0F && Math.abs(at - middle) <= 2.0F && Math.abs(high - 6.0F * unit) <= 3.0F;
      this.t
         .check(
            "Replay: the panel is in the middle of a window of " + windowW + "x" + windowH + " and as large as the menus in it, with a 1080p video",
            size && there && job.videoWidth() == 1920 && job.videoHeight() == 1080,
            "picture "
               + w
               + "x"
               + h
               + ", video "
               + job.videoWidth()
               + "x"
               + job.videoHeight()
               + ", bar from "
               + x0
               + ", middle "
               + at
               + ", "
               + high
               + " high; wanted "
               + left
               + ", "
               + middle
               + ", "
               + 6.0F * unit
         );
   }

   private void bars(BufferedImage image) {
      int w = image.getWidth();
      int h = image.getHeight();
      int high = Math.min(h, Math.round(w * 9 / 16.0F));
      int wide = Math.min(w, Math.round(h * 16 / 9.0F));
      int left = (w - wide) / 2;
      int top = (h - high) / 2;
      int light = 0;
      int dark = 0;

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            boolean black = (image.getRGB(x, y) & 16777215) == 0;
            boolean outside = x < left || x >= left + wide || y < top || y >= top + high;
            light += outside && !black ? 1 : 0;
            dark += y == top + 1 && x > left && x < left + wide - 1 && black ? 1 : 0;
         }
      }

      this.t
         .check(
            "Replay: a window of " + w + "x" + h + " shows a 1080p video in its shape, black around it",
            light == 0 && dark == 0,
            "the picture is "
               + wide
               + "x"
               + high
               + " at "
               + left
               + ", "
               + top
               + "; outside "
               + light
               + " points not black, "
               + dark
               + " black ones at its upper edge"
         );
   }

   private void keep(String how, ExportPanelChecks.Pixels off, ExportPanelChecks.Pixels again, ExportPanelChecks.Pixels on, ExportPanelChecks.Pixels early) {
      String[] names = new String[]{"off", "again", "on", "early"};
      ExportPanelChecks.Pixels[] all = new ExportPanelChecks.Pixels[]{off, again, on, early};
      File dir = new File(new File(this.mc.f_25803373, "aetheris/panel-videos"), String.valueOf(++this.compared));

      try {
         if (VIDEOS) {
            Files.createDirectories(dir.toPath());
            Files.writeString(new File(dir, "what.txt").toPath(), how.isEmpty() ? "plain" : how.substring(2));
         }

         for (int i = 0; i < all.length; i++) {
            File video = all[i].job == null ? null : all[i].job.out;
            if (video != null && video.isFile()) {
               if (VIDEOS) {
                  Files.move(video.toPath(), new File(dir, names[i] + ".mp4").toPath(), StandardCopyOption.REPLACE_EXISTING);
               } else {
                  Files.delete(video.toPath());
               }
            }
         }
      } catch (IOException var11) {
         this.t.check("Replay: the videos of the comparison can be put away", false, var11.toString());
      }
   }

   private void export(ExportPanelChecks.Pixels to, LongSupplier from, boolean panel, boolean early) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.showProgress.set(panel);
            ArcFrame.testTakenEarly = early;
            ExportPanel.testDrawn = () -> to.drawn++;
            ArcFrame.testBefore = (rgba, bytes) -> to.before = this.sum(rgba, bytes);
            ExportJob.testPixels = (rgba, bytes) -> {
               to.own = to.own + (this.sum(rgba, bytes) == to.before ? 1 : 0);
               to.before = -1L;
               to.sums.add(fields(rgba, this.mc.f_31800787, this.mc.f_74192110));
               to.sent.add(fnv(rgba, bytes));
               to.particles = Math.max(to.particles, Integer.parseInt(this.mc.f_49464910.m_34722691()));
               if (to.sums.size() == 8) {
                  to.one = Arrays.copyOf(rgba, bytes);
                  to.width = this.mc.f_31800787;
                  to.height = this.mc.f_74192110;
               }
            };
            String err = s.startExport(from.getAsLong(), from.getAsLong() + 250000000L);
            to.job = s.export();
            if (err != null) {
               this.t.check("Replay: an export for the comparison starts", false, err);
            }

            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.waitFor(() -> to.job);
      this.step(() -> {
         ExportJob.testPixels = null;
         ArcFrame.testBefore = null;
         ArcFrame.testTakenEarly = false;
         ExportPanel.testDrawn = null;
         if (to.job != null && to.job.state() != ExportJob.State.DONE) {
            this.t.check("Replay: an export for the comparison ends", false, to.job.state() + ", " + to.job.error());
         }
      });
   }

   private long sum(byte[] rgba, int bytes) {
      this.crc.reset();
      this.crc.update(rgba, 0, bytes);
      return this.crc.getValue();
   }

   private static long fnv(byte[] p, int bytes) {
      long sum = -3750763034362895579L;

      for (int i = 0; i < bytes; i++) {
         sum = (sum ^ p[i] & 255) * 1099511628211L;
      }

      return sum;
   }

   private static int[] fields(byte[] rgba, int w, int h) {
      int[] sums = new int[576];
      int y = 0;

      for (int i = 0; y < h; y++) {
         int row = y * 18 / h * 32;

         for (int x = 0; x < w; i += 4) {
            int f = row + x * 32 / w;
            sums[f] = sums[f] * 31 + ((rgba[i] & 255) << 16 | (rgba[i + 1] & 255) << 8 | rgba[i + 2] & 255);
            x++;
         }
      }

      return sums;
   }

   private void waitFor(Supplier<ExportJob> job) {
      this.step(() -> {
         ExportJob j = job.get();
         if (j != null && (j.active() || j.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
            this.again(20);
         }
      });
   }

   private void speed() {
      List<String> took = new ArrayList<>();

      for (int i = 0; i < 12; i++) {
         boolean panel = i % 4 == 1 || i % 4 == 2;
         if (i == 8) {
            this.step(() -> {
               this.t.changeResolution(1920, 1080);
               this.t.waitMillis(300L);
            });
         }

         ExportJob[] job = new ExportJob[1];
         this.step(() -> {
            ReplaySession s = Replay.session();
            if (s != null) {
               this.rs.customFps.set(480.0);
               this.rs.showProgress.set(panel);
               s.startExport(1000000000L, 3000000000L);
               job[0] = s.export();
               this.deadline = System.nanoTime() + 60000000000L;
            }
         });
         this.waitFor(() -> job[0]);
         this.step(() -> {
            if (job[0] != null) {
               took.add(this.mc.f_31800787 + (panel ? " with: " : " without: ") + job[0].result());
               job[0].out.delete();
            }
         });
      }

      this.step(() -> {
         this.t.check("Replay: exports of 960 frames with and without the panel", took.size() == 12, String.join("; ", took));
         this.rs.customFps.set(60.0);
         this.t.changeResolution(this.width, this.height);
         this.t.waitMillis(200L);
      });
   }

   private void pictures() {
      ExportPanelChecks.Pixels p = new ExportPanelChecks.Pixels();
      String[] line = new String[2];
      float[] progress = new float[1];
      boolean[] paused = new boolean[1];
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.showProgress.set(true);
            this.rs.customFps.set(1200.0);
            this.holdEnd();
            String err = s.startExport(0L, Math.min(s.duration(), 8000000000L));
            p.job = s.export();
            this.t.check("Replay: an export for the pictures starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 60000000000L;
            if (p.job != null) {
               this.shown("uitest-export-preparing.png");
            }
         }
      });
      this.step(() -> {
         if (p.job != null && p.job.active() && !p.job.line().contains("left") && p.job.progress() < 0.5F && System.nanoTime() < this.deadline) {
            this.again(20);
         } else {
            line[0] = p.job == null ? "" : p.job.line();
            progress[0] = p.job == null ? 0.0F : p.job.progress();
            this.shown("uitest-export-panel.png");
            this.t.waitMillis(600L);
         }
      });
      this.step(
         () -> {
            BufferedImage image = this.read("uitest-export-panel.png");
            int points = image == null ? 0 : points(image, -9667073);
            this.t
               .check(
                  "Replay: the window shows how far the video is, with its speed",
                  points > 100 && line[0].contains(" frames/s, "),
                  "'" + line[0] + "' at " + (int)(progress[0] * 100.0F) + "%, " + points + " points of the bar"
               );
         }
      );
      this.scenes(p);
      this.step(
         () -> {
            paused[0] = p.job != null && p.job.active();
            this.t
               .check(
                  "Replay: the export still runs when it is to be paused",
                  paused[0],
                  p.job == null ? "" : p.job.state() + ", " + p.job.frames() + "/" + p.job.total() + " frames"
               );
            if (paused[0] && this.mc.f_70816363 instanceof ReplayScreen) {
               ((ReplayScreen)this.mc.f_70816363).testKey(1);
            }

            line[1] = p.job == null ? "" : p.job.figures();
            this.t.shotAfter("uitest-export-paused.png", 3);
         }
      );
      this.step(() -> this.t.waitMillis(1500L));
      this.step(
         () -> {
            String later = p.job == null ? "" : p.job.figures();
            this.t
               .check(
                  "Replay: the figures stand while the export is paused",
                  p.job != null && !p.job.panel() && !later.isEmpty() && later.equals(line[1]),
                  "'" + line[1] + "', later '" + later + "'"
               );
            if (paused[0] && this.mc.f_70816363 instanceof ReplayScreen) {
               ((ReplayScreen)this.mc.f_70816363).testKey(1);
            }

            this.deadline = System.nanoTime() + 90000000000L;
         }
      );
      this.step(
         () -> {
            if (p.job != null && p.job.active() && System.nanoTime() < this.deadline) {
               this.again(20);
            } else {
               this.t
                  .check(
                     "Replay: the panel stays while the end of the video is written",
                     p.job != null && p.job.panel() && p.job.state() == ExportJob.State.FINISHING && p.job.progress() == 1.0F,
                     p.job == null ? "" : p.job.state() + ", " + p.job.line()
                  );
               this.t.shotAfter("uitest-export-finishing.png", 3);
            }
         }
      );
      this.step(() -> {
         this.t.waitMillis(300L);
         this.letEnd();
      });
      this.waitFor(() -> p.job);
      this.step(
         () -> {
            this.t
               .check(
                  "Replay: the notice says how long the export took and how fast it was",
                  p.job != null && p.job.state() == ExportJob.State.DONE && p.job.result().matches("in .*, .* frames/s on average"),
                  p.job == null ? "" : p.job.state() + " '" + p.job.result() + "'"
               );
            this.t.shotAfter("uitest-export-done.png", 3);
         }
      );
      this.step(() -> {
         this.t.waitMillis(300L);
         if (p.job != null) {
            p.job.out.delete();
         }
      });
   }

   private void holdEnd() {
      CountDownLatch end = new CountDownLatch(1);
      this.hold = end;
      ExportJob.testEnd = () -> {
         try {
            end.await(20L, TimeUnit.SECONDS);
         } catch (InterruptedException var2) {
            Thread.currentThread().interrupt();
         }
      };
   }

   private void letEnd() {
      ExportJob.testEnd = null;
      if (this.hold != null) {
         this.hold.countDown();
      }
   }

   private void escape() {
      ExportJob[] job = new ExportJob[2];
      boolean[] can = new boolean[1];
      this.step(() -> {
         can[0] = Replay.session() != null && this.mc.f_70816363 instanceof ReplayScreen && KeyInjector.available();
         if (!can[0]) {
            this.t.check("Replay: Esc can be pressed in a replay", false, this.mc.f_70816363 + " " + KeyInjector.error());
         } else {
            this.rs.customFps.set(60.0);
            ((ReplayScreen)this.mc.f_70816363).testKey(18);
            KeyInjector.down(1);
            this.t.waitMillis(200L);
         }
      });
      this.ends(job, 0, can, true);
      this.step(
         () -> {
            if (can[0]) {
               boolean down = Keyboard.isKeyDown(1);
               boolean panel = this.replayWithPanel();
               if (this.mc.f_70816363 instanceof ReplayScreen) {
                  ((ReplayScreen)this.mc.f_70816363).testKey(1);
               }

               this.t
                  .check(
                     "Replay: Esc that is down since before an export ended does nothing",
                     down && panel && this.replayWithPanel(),
                     "down " + down + ", panel before " + panel + ", after " + this.replayWithPanel() + ", " + state(job[0])
                  );
               KeyInjector.up(1);
               KeyInjector.tap(1);
               this.t.waitMillis(150L);
            }
         }
      );
      this.step(
         () -> {
            if (can[0]) {
               this.t
                  .check(
                     "Replay: Esc right after an export closes its panel and not the replay",
                     this.replayOpen() && !this.replayWithPanel() && job[0] != null && job[0].state() == ExportJob.State.FINISHING,
                     this.mc.f_70816363 + ", " + state(job[0])
                  );
               this.t.shotAfter("uitest-export-panel-closed.png", 3);
            }
         }
      );
      this.step(() -> {
         this.letEnd();
         this.deadline = System.nanoTime() + 60000000000L;
      });
      this.waitFor(() -> job[0]);
      this.ends(job, 1, can, false);
      this.step(() -> {
         if (can[0]) {
            KeyInjector.tap(1);
            this.t.waitMillis(300L);
         }
      });
      this.waitFor(() -> job[1]);
      this.step(
         () -> {
            if (can[0]) {
               this.t
                  .check(
                     "Replay: Esc right after an export without a panel leaves the replay open",
                     this.replayOpen() && job[1] != null,
                     this.mc.f_70816363 + ", " + state(job[1])
                  );

               for (int i = 0; i < 2; i++) {
                  ExportJob j = job[i];
                  this.t
                     .check(
                        "Replay: the video is finished although Esc was pressed" + (i == 0 ? " on its panel" : ""),
                        j != null && j.state() == ExportJob.State.DONE && j.frames() == j.total() && j.out.length() > 0L,
                        state(j)
                     );
                  if (j != null) {
                     j.out.delete();
                  }
               }
            }
         }
      );
   }

   private void ends(ExportJob[] job, int i, boolean[] can, boolean panel) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         can[0] &= s != null;
         if (can[0]) {
            this.rs.showProgress.set(panel);
            if (panel) {
               this.holdEnd();
            }

            String err = s.startExport(1000000000L, 1250000000L);
            job[i] = s.export();
            if (err != null) {
               this.t.check("Replay: an export for the Esc key starts", false, err);
            }

            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.step(() -> {
         if (job[i] != null && job[i].active() && System.nanoTime() < this.deadline) {
            this.again(5);
         }
      });
   }

   private boolean replayOpen() {
      return Replay.session() != null && this.mc.f_70816363 instanceof ReplayScreen;
   }

   private boolean replayWithPanel() {
      return this.replayOpen() && ((ReplayScreen)this.mc.f_70816363).testFinishing();
   }

   private static String state(ExportJob j) {
      return j == null ? "no export" : j.state() + ", " + j.frames() + "/" + j.total() + " frames";
   }

   private void scenes(ExportPanelChecks.Pixels p) {
      List<String> names = List.of("bright-gui2", "bright-gui3", "dark-gui2", "dark-gui3");
      boolean[] during = new boolean[1];
      this.step(() -> this.deadline = System.nanoTime() + 60000000000L);

      for (String name : names) {
         String picture = "uitest-export-" + name + ".png";
         int[] from = new int[1];
         this.step(() -> {
            Features.AMBIENCE.time.set(name.startsWith("dark") ? 18000.0 : 6000.0);
            Features.AMBIENCE.weather.set(Ambience.Weather.CLEAR);
            Features.AMBIENCE.setEnabled(true);
            this.mc.f_58088711.f_16434998 = name.endsWith("3") ? 3 : 2;
            from[0] = p.job == null ? 0 : p.job.frames();
         });
         this.step(() -> {
            if (p.job != null && p.job.active() && p.job.frames() < from[0] + 100 && System.nanoTime() < this.deadline) {
               this.again(20);
            } else {
               this.shown(picture);
            }
         });
         this.step(() -> {
            if (p.job != null && p.job.active() && !this.file(picture).isFile() && System.nanoTime() < this.deadline) {
               this.again(20);
            }
         });
      }

      this.step(() -> {
         Features.AMBIENCE.setEnabled(false);
         Features.AMBIENCE.time.reset();
         Features.AMBIENCE.weather.reset();
         this.mc.f_58088711.f_16434998 = this.guiScale;
         during[0] = p.job != null && p.job.active();
         this.t.waitMillis(400L);
      });
      this.step(
         () -> {
            List<String> seen = new ArrayList<>();
            boolean all = during[0];
            double[] light = new double[names.size()];

            for (int i = 0; i < names.size(); i++) {
               BufferedImage image = this.read("uitest-export-" + names.get(i) + ".png");
               int points = image == null ? 0 : points(image, -9667073);
               light[i] = image == null ? 0.0 : light(image);
               all &= points > 100;
               seen.add(names.get(i) + ": " + points + " points of the bar, light " + Math.round(light[i]));
            }

            this.t
               .check(
                  "Replay: the panel is there over a bright and a dark scene at GUI scale 2 and 3",
                  all && Math.min(light[0], light[1]) > Math.max(light[2], light[3]) + 20.0,
                  String.join("; ", seen)
               );
         }
      );
   }

   private void shown(String name) {
      File file = this.file(name);
      file.delete();
      if (ArcFrame.full()) {
         this.t.shot(name);
      } else {
         ExportPanel.testDrawn = () -> {
            ExportPanel.testDrawn = null;
            int w = ExportSize.shownWidth(this.mc.f_31800787);
            int h = ExportSize.shownHeight(this.mc.f_74192110);
            ByteBuffer b = BufferUtils.createByteBuffer(w * h * 4);
            GL11.glPixelStorei(3333, 1);
            GL11.glReadPixels(0, 0, w, h, 6408, 5121, b);
            BufferedImage image = new BufferedImage(w, h, 1);

            for (int y = 0; y < h; y++) {
               for (int x = 0; x < w; x++) {
                  int i = ((h - 1 - y) * w + x) * 4;
                  image.setRGB(x, y, (b.get(i) & 255) << 16 | (b.get(i + 1) & 255) << 8 | b.get(i + 2) & 255);
               }
            }

            try {
               ImageIO.write(image, "png", file);
            } catch (IOException var9) {
               this.t.check("Replay: a picture of the panel can be written", false, var9.toString());
            }
         };
      }
   }

   private File file(String name) {
      return new File(new File(this.mc.f_25803373, "screenshots"), name);
   }

   private BufferedImage read(String name) {
      try {
         return this.file(name).isFile() ? ImageIO.read(this.file(name)) : null;
      } catch (IOException var3) {
         return null;
      }
   }

   private static double light(BufferedImage image) {
      long sum = 0L;
      int rows = image.getHeight() / 5;

      for (int y = 0; y < rows; y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            int c = image.getRGB(x, y);
            sum += (c >> 16 & 0xFF) + (c >> 8 & 0xFF) + (c & 0xFF);
         }
      }

      return sum / (3.0 * rows * image.getWidth());
   }

   private static int points(BufferedImage image, int colour) {
      int n = 0;

      for (int y = 0; y < image.getHeight(); y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            n += ((image.getRGB(x, y) ^ colour) & 16777215) == 0 ? 1 : 0;
         }
      }

      return n;
   }

   private static final class Pixels {
      final List<int[]> sums = new ArrayList<>();
      byte[] one;
      int width;
      int height;
      ExportJob job;
      long before = -1L;
      int own;
      int drawn;
      final List<Long> sent = new ArrayList<>();
      int particles;

      int same(ExportPanelChecks.Pixels o) {
         int n = 0;

         for (int i = 0; i < Math.min(this.sums.size(), o.sums.size()); i++) {
            n += Arrays.equals(this.sums.get(i), o.sums.get(i)) ? 1 : 0;
         }

         return n;
      }

      String differ(ExportPanelChecks.Pixels o) {
         int left = 32;
         int right = -1;
         int top = 18;
         int bottom = -1;
         int fields = 0;

         for (int f = 0; f < 576; f++) {
            boolean same = true;

            for (int i = 0; i < Math.min(this.sums.size(), o.sums.size()); i++) {
               same &= ((int[])this.sums.get(i))[f] == ((int[])o.sums.get(i))[f];
            }

            if (!same) {
               fields++;
               left = Math.min(left, f % 32);
               right = Math.max(right, f % 32);
               top = Math.min(top, f / 32);
               bottom = Math.max(bottom, f / 32);
            }
         }

         if (fields == 0) {
            return "nowhere";
         } else {
            int most = 0;

            for (int i = 0; this.one != null && o.one != null && this.one.length == o.one.length && i < this.one.length; i++) {
               if (i % 4 != 3) {
                  most = Math.max(most, Math.abs((this.one[i] & 255) - (o.one[i] & 255)));
               }
            }

            return fields + " of 576 fields, columns " + left + "-" + right + ", rows " + top + "-" + bottom + ", by " + most + " at most in one";
         }
      }

      double apart(ExportPanelChecks.Pixels o) {
         if (this.one != null && o.one != null && this.one.length == o.one.length) {
            long sum = 0L;
            int n = 0;

            for (int y = this.height / 2 - 40; y < this.height / 2 + 40; y++) {
               for (int x = this.width / 2 - 100; x < this.width / 2 + 100; x++) {
                  for (int c = 0; c < 3; n++) {
                     int i = (y * this.width + x) * 4 + c;
                     sum += Math.abs((this.one[i] & 255) - (o.one[i] & 255));
                     c++;
                  }
               }
            }

            return (double)sum / n;
         } else {
            return 255.0;
         }
      }
   }
}
