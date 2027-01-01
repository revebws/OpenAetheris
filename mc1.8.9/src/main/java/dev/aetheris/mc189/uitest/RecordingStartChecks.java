package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.MenuSwap;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.replay.StartRequest;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_95462098;

final class RecordingStartChecks {
   private static final long SECOND = 1000000000L;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final Set<File> before = new HashSet<>();
   private long deadline;
   private Recording made;

   RecordingStartChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);

         for (Recording r : RecordingStore.list()) {
            this.before.add(r.dir);
         }

         Recorder.requestToggle();
         this.limit(20);
         this.t.waitTicks(40);
      });
      this.t
         .steps
         .add(
            () -> {
               this.made = RecordingStore.list().stream().filter(r -> !this.before.contains(r.dir)).findFirst().orElse(null);
               this.t
                  .check(
                     "Recording's picture: none in the first two seconds",
                     Recorder.isRecording() && this.made != null && !this.picture().exists(),
                     "recording " + Recorder.isRecording() + ", " + Recorder.lastError()
                  );
            }
         );
      this.until(() -> this.picture().exists());
      this.t
         .steps
         .add(
            () -> {
               BufferedImage i = this.picture().exists() ? ImageIO.read(this.picture()) : null;
               int wide = Math.min(this.mc.f_31800787, 800);
               this.t
                  .check(
                     "Recording's picture: a frame of the game in the folder of the recording",
                     i != null
                        && i.getWidth() == wide
                        && Math.abs(i.getHeight() - (double)this.mc.f_74192110 * wide / this.mc.f_31800787) <= 1.0
                        && colours(i) > 8,
                     i == null
                        ? "none"
                        : i.getWidth() + "x" + i.getHeight() + " of " + this.mc.f_31800787 + "x" + this.mc.f_74192110 + ", " + colours(i) + " colours"
                  );
               if (i != null) {
                  ImageIO.write(i, "png", new File(this.mc.f_25803373, "screenshots/uitest-recording-picture.png"));
               }

               File[] left = this.made == null ? null : this.made.dir.listFiles((d, n) -> n.startsWith("preview.png."));
               this.t.check("Recording's picture: nothing else is left in the folder", left != null && left.length == 0, "");
               Recorder.requestToggle();
               this.limit(20);
               this.t.waitTicks(5);
            }
         );
      this.until(() -> !Recorder.isRecording() && !Recorder.finishing());
      this.t.steps.add(() -> {
         this.made = this.made == null ? null : Recording.load(this.made.dir);
         this.t.check("Recording's picture: the recording itself is whole", this.made != null && this.made.complete && this.made.frames > 0L, "");
         this.t.tickAction = () -> {
            this.mc.f_26407825.m_99760164();
            this.mc.m_85741928(null);
            this.mc.m_52715402(new C_95462098());
         };
         this.t.waitTicks(20);
      });
      this.started("--aetherisReplay", false);
      this.started("--aetherisExport", true);
      this.t.steps.add(() -> {
         StartRequest.take(new String[]{"--aetherisReplay", "2001-01-01_00-00-00"});
         this.t.tickAction = () -> MenuSwap.afterStart(this.mc);
         this.t.waitTicks(10);
      });
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Started for a recording: one that is gone leaves the player at the list of recordings",
                     this.mc.f_70816363 instanceof AetherisScreen && !Replay.active(),
                     String.valueOf(this.mc.f_70816363)
                  );
               this.t.shotAfter("uitest-recording-gone.png", 5);
            }
         );
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Started for a recording: the recording of this test can be deleted, with its picture",
                     this.made != null && RecordingStore.delete(this.made) && !this.made.dir.exists(),
                     ""
                  );
               this.mc.m_52715402(new C_95462098());
               this.t.waitTicks(5);
            }
         );
   }

   private void started(String argument, boolean export) {
      String what = "Started for a recording" + (export ? "'s video: " : ": ");
      this.t.steps.add(() -> {
         String[] rest = StartRequest.take(new String[]{"--username", "Player", argument, this.made == null ? "none" : this.made.id()});
         this.t.check(what + "the game's own arguments stay", rest.length == 2 && rest[1].equals("Player"), String.join(" ", rest));
         this.t.tickAction = () -> MenuSwap.afterStart(this.mc);
         this.limit(60);
         this.t.waitMillis(300L);
      });
      this.until(() -> this.mc.f_70816363 instanceof ReplayScreen && Replay.active());
      this.t.steps.add(() -> this.t.waitMillis(1500L));
      this.t
         .steps
         .add(
            () -> {
               boolean shown = this.mc.f_70816363 instanceof ReplayScreen && Replay.active();
               boolean dialog = shown && ((ReplayScreen)this.mc.f_70816363).testChoice(null);
               this.t.check(what + "it is shown", shown && this.mc.f_26407825 != null, String.valueOf(this.mc.f_70816363));
               this.t
                  .check(
                     what + (export ? "it stands at its start with the export window open" : "it plays"),
                     shown && dialog == export && Replay.session().playing() != export && (!export || Replay.session().position() < 200000000L),
                     !shown ? "" : "dialog " + dialog + ", playing " + Replay.session().playing() + ", at " + Replay.session().position() / 1000000L + " ms"
                  );
               this.t.shotAfter(export ? "uitest-recording-export.png" : "uitest-recording-watch.png", 3);
            }
         );
      this.t.steps.add(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.waitMillis(300L);
      });
   }

   private void limit(int seconds) {
      this.deadline = System.nanoTime() + seconds * 1000000000L;
   }

   private void until(BooleanSupplier holds) {
      this.t.steps.add(() -> {
         if (!holds.getAsBoolean() && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(50L);
         }
      });
   }

   private File picture() {
      return new File(this.made == null ? this.mc.f_25803373 : this.made.dir, "preview.png");
   }

   private static int colours(BufferedImage i) {
      Set<Integer> seen = new HashSet<>();

      for (int y = 0; y < i.getHeight(); y += 7) {
         for (int x = 0; x < i.getWidth(); x += 7) {
            seen.add(i.getRGB(x, y));
         }
      }

      return seen.size();
   }
}
