package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_95462098;

final class ExportMinimisedChecks {
   static final String OUTSIDE = "aetheris.uitest.outside";
   private static final String SHOT = "uitest-exportmin.png";
   private static final long SECOND = 1000000000L;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private final Set<File> before = new HashSet<>();
   private long deadline;
   private Recording rec;
   private boolean opened;
   private String openError;
   private ExportJob job;
   private boolean draws;
   private int framesBefore;
   private int framesDown;

   ExportMinimisedChecks(UiTestController t) {
      this.t = t;
   }

   private void hold(boolean still, long millis) {
      if (still && System.nanoTime() < this.deadline) {
         this.t.again();
         this.t.waitMillis(millis);
      }
   }

   void build() {
      this.t.steps.add(() -> {
         this.rs.resetSettings();
         this.rs.mode.set(RecordingSettings.Mode.MANUAL);

         for (Recording r : RecordingStore.list()) {
            this.before.add(r.dir);
         }

         Recorder.requestToggle();
         this.t.waitMillis(1500L);
      });
      this.t.steps.add(() -> {
         this.t.check("Minimised export: a recording runs", Recorder.isRecording(), "error " + Recorder.lastError());
         this.mc.f_28396371.f_80130373 += 60.0F;
         this.t.waitMillis(3000L);
      });
      this.t.steps.add(() -> {
         Recorder.requestToggle();
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitMillis(500L);
      });
      this.t.steps.add(() -> this.hold(Recorder.isRecording() || Recorder.finishing(), 100L));
      this.t
         .steps
         .add(
            () -> {
               for (Recording r : RecordingStore.list()) {
                  if (!this.before.contains(r.dir)) {
                     this.rec = r;
                  }
               }

               this.t
                  .check(
                     "Minimised export: the recording is there",
                     this.rec != null && this.rec.durationMs > 3000L,
                     this.rec == null ? "none" : this.rec.durationMs + " ms"
                  );
               this.t.tickAction = () -> {
                  this.mc.f_26407825.m_99760164();
                  this.mc.m_85741928(null);
                  this.mc.m_52715402(new C_95462098());
               };
               this.t.waitTicks(20);
            }
         );
      this.t.steps.add(() -> {
         Replay.openAsync(this.rec, p -> {}, err -> {
            this.openError = err;
            this.opened = true;
            if (err == null) {
               this.mc.m_52715402(new ReplayScreen(new C_95462098()));
            }
         });
         this.deadline = System.nanoTime() + 30000000000L;
         this.t.waitMillis(250L);
      });
      this.t.steps.add(() -> {
         ReplaySession s = Replay.session();
         this.hold(this.openError == null && (!this.opened || s == null || this.mc.f_26407825 == null || s.catchingUp()), 100L);
      });
      if (!Boolean.getBoolean("aetheris.uitest.outsideonly")) {
         this.minimised();
      }

      this.t.steps.add(() -> {
         System.setProperty("aetheris.uitest.outside", "true");
         this.t.waitMillis(1000L);
      });
      this.export("Program outside: an export starts", RecordingSettings.FrameRate.FPS960, 2000000000L);
      this.complete("Program outside: the export has all of its frames", 1920);
      this.t.steps.add(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.waitMillis(500L);
      });
   }

   private void minimised() {
      this.export("Minimised export: an export starts", RecordingSettings.FrameRate.FPS960, 1000000000L);
      this.t.steps.add(() -> this.hold(this.job != null && this.job.active() && this.job.frames() < 20, 5L));
      this.t
         .steps
         .add(
            () -> {
               this.draws = ArcFrame.drawsHidden();
               this.framesBefore = this.job == null ? 0 : this.job.frames();
               this.t
                  .check(
                     "Minimised export: the window can be minimised during it",
                     this.job != null && this.job.active() && ArcFrame.minimise(true),
                     this.said() + ", " + ArcFrame.rendererName()
                  );
               this.t.waitMillis(400L);
            }
         );
      this.t.steps.add(() -> {
         this.framesDown = this.job.frames();
         this.t.waitMillis(1500L);
      });
      this.t
         .steps
         .add(
            () -> {
               if (this.draws) {
                  this.t
                     .check(
                        "Minimised export: it goes on while the window is minimised",
                        this.job.frames() > this.framesBefore + 5,
                        this.framesBefore + " frames, 1.9 s later " + this.said()
                     );
               } else {
                  this.t
                     .check(
                        "Minimised export: it waits while the window is minimised",
                        this.job.active() && this.job.frames() == this.framesDown,
                        this.framesDown + " frames, 1.5 s later " + this.said()
                     );
               }

               ArcFrame.minimise(false);
               this.deadline = System.nanoTime() + 120000000000L;
               this.t.waitMillis(300L);
            }
         );
      this.complete("Minimised export: it goes on after that and has all of its frames", 960);
      this.export("Minimised export: a second export starts", RecordingSettings.FrameRate.FPS240, 500000000L);
      this.complete("Minimised export: the second export has all of its frames", 120);
      this.t.steps.add(() -> {
         new File(this.mc.f_25803373, "screenshots/uitest-exportmin.png").delete();
         this.t.shot("uitest-exportmin.png");
         this.deadline = System.nanoTime() + 10000000000L;
         this.t.waitMillis(200L);
      });
      this.t.steps.add(() -> this.hold(ArcFrame.screenshotBusy() || !new File(this.mc.f_25803373, "screenshots/uitest-exportmin.png").isFile(), 100L));
      this.t.steps.add(() -> this.t.waitMillis(500L));
      this.t
         .steps
         .add(
            () -> {
               File f = new File(this.mc.f_25803373, "screenshots/uitest-exportmin.png");
               BufferedImage img = f.isFile() ? ImageIO.read(f) : null;
               this.t
                  .check(
                     "Minimised export: a screenshot after it is saved",
                     img != null && img.getWidth() == this.mc.f_31800787 && img.getHeight() == this.mc.f_74192110,
                     img == null ? "no picture" : img.getWidth() + "x" + img.getHeight()
                  );
            }
         );
   }

   private void export(String name, RecordingSettings.FrameRate rate, long nanos) {
      this.t.steps.add(() -> {
         this.rs.frameRate.set(rate);
         ReplaySession s = Replay.session();
         String err = s == null ? "no replay: " + this.openError : s.startExport(1000000000L, 1000000000L + nanos);
         this.job = s == null ? null : s.export();
         this.t.check(name, err == null, String.valueOf(err));
         this.deadline = System.nanoTime() + 120000000000L;
         this.t.waitMillis(50L);
      });
   }

   private void complete(String name, int frames) {
      this.t.steps.add(() -> this.hold(this.job != null && (this.job.active() || this.job.state() == ExportJob.State.FINISHING), 100L));
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  name,
                  this.job != null && this.job.state() == ExportJob.State.DONE && this.job.frames() == frames && this.job.out.length() > 1000L,
                  this.said()
               )
         );
   }

   private String said() {
      return this.job == null ? "no export" : this.job.state() + ", " + this.job.frames() + "/" + this.job.total() + " frames, error " + this.job.error();
   }
}
