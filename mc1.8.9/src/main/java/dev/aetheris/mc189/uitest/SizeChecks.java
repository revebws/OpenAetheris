package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.gui.ScaledScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.ExportSize;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;

final class SizeChecks {
   private static final long SECOND = 1000000000L;
   private static final int WIDTH = 854;
   private static final int HEIGHT = 480;
   private static final String SHOT = "uitest-size-shot.png";
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private long deadline;
   private int windowW;
   private int windowH;
   private ExportJob job;
   private int before;
   private File named;

   SizeChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.step(() -> {
         new File(this.mc.f_25803373, "screenshots/uitest-size-shot.png").delete();
         this.windowW = this.mc.f_31800787;
         this.windowH = this.mc.f_74192110;
         this.resized(854, 480);
         this.t.waitMillis(400L);
      });

      for (RecordingSettings.VideoSize size : RecordingSettings.VideoSize.values()) {
         this.step(() -> {
            this.rs.videoSize.set(size);
            this.press(18);
            this.t.waitMillis(300L);
         });
         this.step(() -> this.t.shotAfter("uitest-size-" + size.name().toLowerCase(Locale.ROOT) + ".png", 3));
         this.step(() -> {
            this.press(1);
            this.t.waitMillis(100L);
         });
      }

      this.start(RecordingSettings.VideoSize.P1080, RecordingSettings.FrameRate.FPS1920, 2000000000L);
      this.until(30);
      this.step(
         () -> {
            this.t
               .check(
                  "Replay: the game draws at the video's size, not the window's",
                  this.mc.f_31800787 == 1920 && this.mc.f_74192110 == 1080 && ExportSize.applied(),
                  this.mc.f_31800787 + "x" + this.mc.f_74192110
               );
            this.t.shot("uitest-size-shot.png");
         }
      );
      this.until(200);
      this.step(() -> {
         this.t.check("Replay: the small window can be minimised during an export", this.job.active() && ArcFrame.minimise(true), this.said());
         this.t.waitMillis(500L);
      });
      this.step(() -> {
         this.before = this.job.frames();
         this.t.waitMillis(1000L);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Replay: an export goes on while the window is minimised",
                  this.job.frames() > this.before + 5 || this.job.frames() == this.job.total(),
                  this.before + " frames, a second later " + this.said()
               );
            ArcFrame.minimise(false);
            this.t.waitMillis(400L);
         }
      );
      this.step(() -> {
         this.t.check("Replay: the export can still be paused", this.job.active(), this.said());
         if (this.job.active()) {
            this.press(1);
         }

         this.t.waitMillis(400L);
      });
      this.step(
         () -> {
            this.before = this.job.frames();
            this.t
               .check(
                  "Replay: a paused export has its question in the window's size",
                  this.job.state() == ExportJob.State.PAUSED && this.mc.f_31800787 == 854 && this.mc.f_74192110 == 480,
                  this.said() + ", " + this.mc.f_31800787 + "x" + this.mc.f_74192110
               );
         }
      );
      this.step(() -> this.t.shotAfter("uitest-size-paused.png", 3));
      this.step(() -> {
         this.t.check("Replay: a paused export stands", this.job.frames() == this.before, this.before + " frames, then " + this.said());
         if (this.job.active()) {
            this.press(1);
         }

         this.t.waitMillis(100L);
      });
      this.done("Replay: the 1080p export of a window that was minimised and paused has all of its frames", 3840, 1920, 1080);
      this.step(
         () -> {
            File f = new File(this.mc.f_25803373, "screenshots/uitest-size-shot.png");
            BufferedImage image = null;

            try {
               image = f.isFile() ? ImageIO.read(f) : null;
            } catch (IOException var4x) {
            }

            this.t
               .check(
                  "Replay: a screenshot during an export is saved, at the video's size",
                  image != null && image.getWidth() == 1920 && image.getHeight() == 1080,
                  image == null ? "no picture" : image.getWidth() + "x" + image.getHeight()
               );
            this.t
               .check(
                  "Replay: after an export the game has the window's size again",
                  this.mc.f_31800787 == 854 && this.mc.f_74192110 == 480 && !ExportSize.applied(),
                  this.mc.f_31800787 + "x" + this.mc.f_74192110
               );
         }
      );
      this.start(RecordingSettings.VideoSize.SCREEN, RecordingSettings.FrameRate.FPS60, 500000000L);
      this.step(() -> this.hold(this.running()));
      this.step(
         () -> {
            int[] sizex = ExportSize.of(this.rs);
            this.t
               .check(
                  "Replay: a video of the screen's size is larger than the window",
                  this.ok(30, sizex[0], sizex[1]) && sizex[0] > 854 && sizex[1] > 480,
                  this.said() + ", wanted " + sizex[0] + "x" + sizex[1]
               );
            this.delete();
         }
      );
      this.start(RecordingSettings.VideoSize.P2160, RecordingSettings.FrameRate.FPS60, 250000000L);
      this.done("Replay: a video in 4K has all of its frames", 15, 3840, 2160);
      this.start(RecordingSettings.VideoSize.P4320, RecordingSettings.FrameRate.FPS60, 250000000L);
      this.done("Replay: a video in 8K has all of its frames", 15, 7680, 4320);
      this.named = new File(this.mc.f_25803373, "uitest クリップ/named.mp4");
      this.start(RecordingSettings.VideoSize.P720, RecordingSettings.FrameRate.FPS60, 250000000L);
      this.done("Replay: a video goes into the file that the player chose", 15, 1280, 720);
      this.step(() -> {
         this.t.check("Replay: and is called what the player chose", this.job.out.equals(this.named), this.job.out.getPath());
         if (this.named.getParentFile().isDirectory() && !this.named.getParentFile().delete()) {
            this.t.check("Replay: the test's folder can be deleted", Boolean.getBoolean("aetheris.uitest.replay.keep"), this.named.getParent());
         }

         this.rs.videoSize.reset();
         this.rs.frameRate.reset();
         this.resized(this.windowW, this.windowH);
         this.t.waitMillis(400L);
      });
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(() -> {
         if (Replay.session() != null) {
            s.run();
         }
      });
   }

   private void hold(boolean still) {
      if (still && System.nanoTime() < this.deadline) {
         this.t.again();
         this.t.waitMillis(5L);
      }
   }

   private boolean running() {
      return this.job != null && (this.job.active() || this.job.state() == ExportJob.State.FINISHING);
   }

   private void start(RecordingSettings.VideoSize size, RecordingSettings.FrameRate rate, long nanos) {
      this.step(() -> {
         this.rs.videoSize.set(size);
         this.rs.frameRate.set(rate);
         ReplaySession s = Replay.session();
         String err = s.startExport(1000000000L, 1000000000L + nanos, size == RecordingSettings.VideoSize.P720 ? this.named : null);
         this.job = s.export();
         this.t.check("Replay: an export of the size " + size + " starts from a small window", err == null, String.valueOf(err));
         this.deadline = System.nanoTime() + 180000000000L;
      });
   }

   private void until(int frames) {
      this.step(() -> this.hold(this.job.active() && this.job.frames() < frames));
   }

   private void done(String name, int frames, int width, int height) {
      this.step(() -> this.hold(this.running()));
      this.step(() -> {
         this.t.check(name, this.ok(frames, width, height), this.said());
         if (!Boolean.getBoolean("aetheris.uitest.replay.keep")) {
            this.delete();
         }
      });
   }

   private void delete() {
      if (this.job.out.isFile() && !this.job.out.delete()) {
         this.t.check("Replay: the test's video can be deleted", false, this.job.out.getName());
      }
   }

   private boolean ok(int frames, int width, int height) {
      return this.job.state() == ExportJob.State.DONE
         && this.job.frames() == frames
         && this.job.videoWidth() == width
         && this.job.videoHeight() == height
         && this.job.out.length() > 1000L;
   }

   private String said() {
      return this.job.state()
         + ", "
         + this.job.frames()
         + "/"
         + this.job.total()
         + " frames, "
         + this.job.videoWidth()
         + "x"
         + this.job.videoHeight()
         + ", error "
         + this.job.error();
   }

   private void press(int key) {
      if (this.mc.f_70816363 instanceof ReplayScreen) {
         ((ReplayScreen)this.mc.f_70816363).testKey(key);
      }
   }

   private void resized(int w, int h) {
      this.t.changeResolution(w, h);
      ScaledScreen.sizeChanged();
   }
}
