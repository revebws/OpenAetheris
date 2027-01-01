package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.OtherSound;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_95462098;

final class OtherSoundChecks {
   private static final String ONLY = "aetheris.othersound.only";
   private static final long SECOND = 1000000000L;
   private static final int RATE = 48000;
   private static final double LOUD = 33.0;
   private static final double LONG = 1.5;
   private static final double LATE = 0.3;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private final Set<File> before = new HashSet<>();
   private final File buffers = new File(this.mc.f_25803373, "aetheris/sound-buffer");
   private float master;
   private RecordingSettings.ModuleBlur module;
   private int windowW;
   private int windowH;
   private long deadline;
   private Recording rec;
   private Recording clip;
   private long toneAt;
   private long savedAt;
   private double clipTone;
   private long kept;
   private volatile String toneError;
   private double heardAt;
   private boolean opened;
   private String openError;
   private ExportJob job;
   private ByteArrayOutputStream sound;

   OtherSoundChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   void build() {
      this.record();
      this.read();
      this.open();
      this.export("as it was", 1.0, 100.0);
      this.export("twice as fast and as loud", 2.0, 200.0);
      this.export("without them", 1.0, 0.0);
      this.end();
   }

   private void play(double seconds) {
      Thread thread = new Thread(() -> {
         AudioFormat format = new AudioFormat(48000.0F, 16, 2, true, false);

         try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            byte[] pcm = new byte[(int)(seconds * 48000.0) * 4];

            for (int i = 0; i < pcm.length / 4; i++) {
               short v = (short)Math.round(33.0 * Math.sin(6283.185307179586 * i / 48000.0));

               for (int c = 0; c < 2; c++) {
                  pcm[i * 4 + c * 2] = (byte)v;
                  pcm[i * 4 + c * 2 + 1] = (byte)(v >> 8);
               }
            }

            line.open(format, 19200);
            line.start();
            line.write(pcm, 0, pcm.length);
            line.drain();
         } catch (Exception var11) {
            this.toneError = var11.toString();
         }
      }, "Aetheris test tone");
      thread.setDaemon(true);
      thread.start();
   }

   private static double strength(float[] left, int from, double hz) {
      double a = 0.0;
      double b = 0.0;

      for (int i = 0; i < 480; i++) {
         double p = (Math.PI * 2) * hz * i / 48000.0;
         a += left[from + i] * Math.sin(p);
         b += left[from + i] * Math.cos(p);
      }

      return Math.hypot(a, b) / 240.0;
   }

   private static double[] tone(float[] left, double hz, double loud) {
      int first = -1;
      int last = 0;
      double sum = 0.0;
      int n = 0;

      for (int i = 0; i + 480 <= left.length; i += 480) {
         double s = strength(left, i, hz);
         if (s > loud / 2.0) {
            first = first < 0 ? i : first;
            last = i + 480;
            sum += s;
            n++;
         }
      }

      return first < 0 ? null : new double[]{first / 48000.0, last / 48000.0, sum / n};
   }

   private static String text(double[] tone) {
      return tone == null ? "no tone" : String.format(Locale.ROOT, "%.2f to %.2f s, %.1f loud", tone[0], tone[1], tone[2]);
   }

   private static boolean is(double[] tone, double from, double late, double seconds, double loud) {
      return tone != null
         && tone[0] >= from - 0.05
         && tone[0] <= from + late
         && Math.abs(tone[1] - tone[0] - seconds) < 0.1
         && Math.abs(tone[2] - loud) < loud * 0.15;
   }

   private static long bytes(File dir) {
      long n = 0L;
      File[] files = dir.listFiles((d, name) -> name.endsWith(".aac"));

      for (File f : files == null ? new File[0] : files) {
         n += f.length();
      }

      return n;
   }

   private void record() {
      this.step(() -> {
         this.mc.m_52715402(null);
         System.setProperty("aetheris.othersound.only", Long.toString(ProcessHandle.current().pid()));
         this.master = this.mc.f_58088711.m_19614245(C_28706180.f_07609830);
         this.mc.f_58088711.m_81604679(C_28706180.f_07609830, 0.0F);
         this.t.check("Other sound: it can be recorded here", OtherSound.possible(), "");
         this.t.check("Other sound: it is off until it is turned on", !this.rs.otherSound.get(), "");
         this.rs.mode.set(RecordingSettings.Mode.MANUAL);

         for (Recording r : RecordingStore.list()) {
            this.before.add(r.dir);
         }

         this.rs.otherSound.set(true);
         this.rs.bufferSeconds.set(5.0);
         this.rs.buffer.set(true);
         Recorder.requestToggle();
         this.t.waitMillis(2500L);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Other sound: a recording and the replay buffer run",
                  Recorder.isRecording() && Recorder.bufferMillis() >= 0L,
                  String.valueOf(Recorder.lastError())
               );
            String[] own = this.buffers.list();
            this.t.check("Other sound: the buffer's has a folder of its own", own != null && own.length >= 1, "");
            this.toneAt = Recorder.recordedMillis();
            this.play(1.5);
            this.t.waitMillis(2300L);
         }
      );
      this.step(() -> {
         this.savedAt = Recorder.recordedMillis();
         Recorder.requestSave();
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitMillis(2500L);
      });
      this.step(() -> {
         this.clip = RecordingStore.list().stream().filter(r -> !this.before.contains(r.dir) && !Recorder.isRecordingTo(r.dir)).findFirst().orElse(null);
         if ((this.clip == null || !this.clip.complete || this.clip.otherSound == null) && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(200L);
         } else {
            this.t.check("Other sound: the saved replay buffer has its part of it", this.clip != null && this.clip.complete && OtherSound.in(this.clip), "");
            this.rs.otherSound.set(false);
            this.t.waitMillis(1500L);
         }
      });
      this.step(
         () -> {
            String[] left = this.buffers.list((d, name) -> name.startsWith(ProcessHandle.current().pid() + "-"));
            this.t
               .check("Other sound: turned off, nothing is left of the buffer's", left == null || left.length == 0, left == null ? "" : String.join(", ", left));
            this.rec = RecordingStore.list().stream().filter(r -> Recorder.isRecordingTo(r.dir)).findFirst().orElse(null);
            this.kept = this.rec == null ? 0L : bytes(this.rec.dir);
            this.play(0.5);
            this.t.waitMillis(1500L);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Other sound: turned off, the recording goes on without it",
                  Recorder.isRecording() && this.kept > 0L && bytes(this.rec.dir) == this.kept,
                  this.kept + " bytes"
               );
            Recorder.requestToggle();
            this.deadline = System.nanoTime() + 20000000000L;
            this.t.waitTicks(5);
         }
      );
      this.step(
         () -> {
            if ((Recorder.isRecording() || Recorder.finishing()) && System.nanoTime() < this.deadline) {
               this.t.again();
               this.t.waitMillis(100L);
            } else {
               this.rec = this.rec == null ? null : Recording.load(this.rec.dir);
               this.t
                  .check(
                     "Other sound: the recording has it",
                     this.rec != null && this.rec.complete && OtherSound.in(this.rec) && this.rec.otherSound >= 0L && this.rec.otherSound < 2000000000L,
                     this.rec == null ? "none" : "begins at " + this.rec.otherSound + " ns"
                  );
               this.t.check("Other sound: the test's tone could be played", this.toneError == null, String.valueOf(this.toneError));
               this.rs.buffer.set(false);
               this.t.tickAction = () -> {
                  this.mc.f_26407825.m_99760164();
                  this.mc.m_85741928(null);
                  this.mc.m_52715402(new C_95462098());
               };
               this.t.waitTicks(20);
            }
         }
      );
   }

   private static float[] all(Recording r, double from, double seconds, double speed) {
      int frames = (int)(seconds / speed * 48000.0);
      float[] mix = new float[frames * 2];

      try (OtherSound.Reader in = new OtherSound.Reader(r, (long)(from * 1.0E9), (long)(seconds * 1.0E9), speed, 1.0F)) {
         in.add(mix, frames);
      }

      float[] var14 = new float[frames];

      for (int i = 0; i < frames; i++) {
         var14[i] = mix[i * 2] * 32768.0F;
      }

      return var14;
   }

   private void read() {
      this.step(
         () -> {
            if (this.rec != null && this.clip != null) {
               double from = this.toneAt / 1000.0;
               double[] tone = tone(all(this.rec, 0.0, this.rec.durationMs / 1000.0, 1.0), 1000.0, 33.0);
               this.heardAt = tone == null ? from : tone[0];
               this.t.check("Other sound: the tone is where it was played, and only there", is(tone, from, 0.3, 1.5, 33.0), text(tone) + ", played at " + from);
               double[] part = tone(all(this.rec, from - 0.5, 3.0, 1.0), 1000.0, 33.0);
               this.t.check("Other sound: also in a part of it", part != null && Math.abs(part[0] + from - 0.5 - this.heardAt) < 0.03, text(part));
               this.clipTone = this.clip.durationMs / 1000.0 - (this.savedAt / 1000.0 - this.heardAt);
               double[] tone2 = tone(all(this.clip, 0.0, this.clip.durationMs / 1000.0, 1.0), 1000.0, 33.0);
               this.t
                  .check(
                     "Other sound: and where it was in the saved replay buffer",
                     tone2 != null && Math.abs(tone2[0] - this.clipTone) < 0.12 && Math.abs(tone2[1] - tone2[0] - 1.5) < 0.1,
                     text(tone2) + ", expected at " + this.clipTone
                  );
            }
         }
      );
   }

   private void open() {
      this.step(() -> {
         if (this.rec != null) {
            Replay.openAsync(this.rec, p -> {}, err -> {
               this.openError = err;
               this.opened = true;
               if (err == null) {
                  this.mc.m_52715402(new ReplayScreen(new C_95462098()));
               }
            });
            this.deadline = System.nanoTime() + 30000000000L;
            this.t.waitMillis(200L);
         }
      });
      this.step(() -> {
         ReplaySession s = Replay.session();
         boolean ready = this.opened && s != null && this.mc.f_26407825 != null && this.mc.f_28396371 != null && !s.catchingUp();
         if (!ready && this.openError == null && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(100L);
         } else {
            this.t.check("Other sound: the recording opens", ready, "error " + this.openError);
            if (ready) {
               s.post(() -> s.setPlaying(false));
               ((ReplayScreen)this.mc.f_70816363).testExport();
               this.t.waitMillis(500L);
            }
         }
      });
      this.step(() -> {
         ReplayScreen screen = this.mc.f_70816363 instanceof ReplayScreen r ? r : null;
         boolean off = screen != null && screen.testChoice("Other apps' sound") && this.rs.otherVolume.get() == 0.0;
         boolean on = screen != null && screen.testChoice("Other apps' sound") && this.rs.otherVolume.get() == 100.0;
         this.t.check("Other sound: the export's window turns it off and on", off && on, String.valueOf(this.rs.otherVolume.get()));
         this.t.shotAfter("othersound-export", 3);
      });
      this.step(() -> {
         this.module = this.rs.moduleBlur.get();
         this.rs.moduleBlur.set(RecordingSettings.ModuleBlur.OWN);
         this.windowW = this.mc.f_31800787;
         this.windowH = this.mc.f_74192110;
         this.t.changeResolution(854, 480);
         if (this.mc.f_70816363 instanceof ReplayScreen r) {
            r.testExport();
         }

         this.t.waitMillis(600L);
      });
      this.step(() -> this.t.shotAfter("othersound-export-854x480", 3));
      this.step(
         () -> {
            this.t
               .check(
                  "Other sound: the export's window with each of its rows fits a window of 854x480",
                  this.mc.f_70816363 instanceof ReplayScreen r && r.testDialogFits(9),
                  String.valueOf(this.mc.f_70816363)
               );
            this.rs.moduleBlur.set(this.module);
            this.t.changeResolution(this.windowW, this.windowH);
            this.t.waitMillis(400L);
         }
      );
      this.step(() -> {
         if (this.mc.f_70816363 instanceof ReplayScreen r) {
            r.testChoiceClose();
         }

         this.t.waitMillis(200L);
      });
   }

   private void export(String how, double speed, double volume) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.advanced.set(true);
            this.rs.customFps.set(60.0);
            this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
            this.rs.speed.set(speed);
            this.rs.otherVolume.set(volume);
            this.sound = new ByteArrayOutputStream();
            ExportJob.testSound = pcm -> {
               for (int i = 0; pcm != null && i < pcm.length; i += 2) {
                  this.sound.write(pcm[i]);
                  this.sound.write(pcm[i] >> 8);
               }
            };
            long first = s.begins();
            String err = s.startExport((long)((this.heardAt - 0.5) * 1.0E9) - first, (long)((this.heardAt + 1.5 + 0.5) * 1.0E9) - first);
            this.job = s.export();
            this.t.check("Other sound: an export " + how + " starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.step(
         () -> {
            if (this.job != null && (this.job.active() || this.job.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
               this.t.again();
               this.t.waitMillis(100L);
            } else {
               ExportJob.testSound = null;
               byte[] pcm = this.sound == null ? new byte[0] : this.sound.toByteArray();
               float[] left = new float[pcm.length / 2];

               for (int i = 0; i < left.length; i++) {
                  left[i] = (short)(pcm[i * 2] & 255 | pcm[i * 2 + 1] << 8);
               }

               double[] tone = tone(left, 1000.0 * speed, 33.0 * Math.max(1.0, volume / 100.0));
               double seconds = left.length / 48000.0;
               this.t
                  .check(
                     "Other sound: a video has it " + how,
                     this.job != null
                        && this.job.state() == ExportJob.State.DONE
                        && Math.abs(seconds - 2.5 / speed) < 0.05
                        && (volume == 0.0 ? tone == null : is(tone, 0.5 / speed, 0.05, 1.5 / speed, 33.0 * volume / 100.0)),
                     (this.job == null ? "none" : this.job.state() + ", error " + this.job.error()) + ", " + seconds + " s, " + text(tone)
                  );
               if (this.job != null && this.job.out.isFile()) {
                  this.t.check("Other sound: the video can be deleted", this.job.out.delete(), "");
               }
            }
         }
      );
   }

   private void end() {
      this.step(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.waitMillis(300L);
      });
      this.step(
         () -> {
            System.clearProperty("aetheris.othersound.only");
            this.mc.f_58088711.m_81604679(C_28706180.f_07609830, this.master);
            this.rs.resetSettings();
            this.t
               .check(
                  "Other sound: the test's recordings can be deleted",
                  (this.rec == null || RecordingStore.delete(this.rec)) && (this.clip == null || RecordingStore.delete(this.clip)),
                  ""
               );
         }
      );
   }
}
