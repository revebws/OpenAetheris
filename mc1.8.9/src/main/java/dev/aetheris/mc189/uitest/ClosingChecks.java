package dev.aetheris.mc189.uitest;

import com.google.gson.JsonObject;
import dev.aetheris.mc189.gui.ClosingScreen;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_95462098;

final class ClosingChecks {
   static final boolean ON = Boolean.getBoolean("aetheris.uitest.close");
   private final UiTestController t;
   private final File report;
   private final Minecraft mc = Minecraft.m_20213497();
   private final File marker = new File(this.mc.f_25803373, "aetheris/uitest-close.json");
   private final CountDownLatch written = new CountDownLatch(1);
   private long deadline;
   private String openError;
   private ExportJob job;

   ClosingChecks(UiTestController t, File report) {
      this.t = t;
      this.report = report;
   }

   void build() {
      this.t.steps.add(() -> {
         this.marker.delete();
         List<Recording> list = RecordingStore.list();
         this.openError = list.isEmpty() ? "no recording to export" : null;
         if (this.openError == null) {
            Replay.openAsync(list.get(0), p -> {}, err -> {
               this.openError = err;
               if (err == null) {
                  this.mc.m_52715402(new ReplayScreen(new C_95462098()));
               }
            });
         }

         this.wait(30);
      });
      this.t.steps.add(() -> {
         ReplaySession s = Replay.session();
         if ((s == null || s.catchingUp()) && this.openError == null && System.nanoTime() < this.deadline) {
            this.poll();
         } else {
            String error = s == null ? "not open: " + this.openError : s.startExport(0L, Math.min(2000000000L, s.duration()));
            this.job = s != null && error == null ? s.export() : null;
            this.t.check("Closing the game: a video starts", this.job != null, String.valueOf(error));
            if (this.job != null) {
               ExportJob.testEnd = () -> {
                  try {
                     this.written.await(60L, TimeUnit.SECONDS);
                  } catch (InterruptedException var2x) {
                     Thread.currentThread().interrupt();
                  }
               };
            }

            this.wait(60);
         }
      });
      this.t
         .steps
         .add(
            () -> {
               if (this.job != null && this.job.active() && System.nanoTime() < this.deadline) {
                  this.poll();
               } else if (this.job != null && this.job.state() == ExportJob.State.FINISHING) {
                  try {
                     this.ready();
                  } catch (IOException var2) {
                     this.t.check("Closing the game: the program outside is told", false, var2.toString());
                  }

                  this.wait(30);
               } else {
                  this.t
                     .check(
                        "Closing the game: all frames of the video are rendered",
                        false,
                        this.job == null ? "no video" : this.job.state() + ", " + this.job.error()
                     );
                  this.job = null;
               }
            }
         );
      this.t
         .steps
         .add(
            () -> {
               if (this.job != null) {
                  if (!(this.mc.f_70816363 instanceof ClosingScreen) && System.nanoTime() < this.deadline) {
                     this.poll();
                  } else {
                     this.t
                        .check(
                           "Closing the game: it goes on and says that a video is being finished",
                           this.mc.f_70816363 instanceof ClosingScreen && !Replay.active() && this.job.state() == ExportJob.State.FINISHING,
                           "screen " + this.mc.f_70816363 + ", replay " + Replay.active() + ", video " + this.job.state()
                        );
                     this.t.shotAfter("uitest-closing.png", 3);
                  }
               }
            }
         );
      this.t.steps.add(() -> this.t.waitMillis(2000L));
   }

   private void ready() throws IOException {
      Files.deleteIfExists(this.report.toPath());
      JsonObject o = new JsonObject();
      o.addProperty("pid", ProcessHandle.current().pid());
      o.addProperty("video", this.job.out.getAbsolutePath());
      o.addProperty("report", this.report.getAbsolutePath());
      o.addProperty("log", new File(this.mc.f_25803373, "logs/latest.log").getAbsolutePath());
      File tmp = new File(this.marker.getPath() + ".tmp");
      Files.write(tmp.toPath(), o.toString().getBytes(StandardCharsets.UTF_8));
      Files.move(tmp.toPath(), this.marker.toPath(), StandardCopyOption.REPLACE_EXISTING);
   }

   boolean ends() {
      this.written.countDown();
      return this.mc.f_70816363 instanceof ClosingScreen;
   }

   private void wait(int seconds) {
      this.deadline = System.nanoTime() + seconds * 1000000000L;
      this.t.waitMillis(100L);
   }

   private void poll() {
      this.t.again();
      this.t.waitMillis(100L);
   }
}
