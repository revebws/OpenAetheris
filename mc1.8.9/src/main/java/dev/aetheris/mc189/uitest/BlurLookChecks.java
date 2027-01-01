package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.MotionBlur;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.render.WorldBlur;
import dev.aetheris.mc189.replay.BlurPreview;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.render.blur.BlurStyle;
import dev.aetheris.replay.ExportBlur;
import dev.aetheris.replay.FrameBlend;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import net.minecraft.client.Minecraft;

final class BlurLookChecks {
   private static final long SECOND = 1000000000L;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private long deadline;
   private int clouds;
   private int particles;
   private int width;
   private int height;

   BlurLookChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private void again() {
      this.t.stepIndex--;
      this.t.waitMillis(20L);
   }

   private ReplayScreen screen() {
      return this.mc.f_70816363 instanceof ReplayScreen ? (ReplayScreen)this.mc.f_70816363 : null;
   }

   private BlurPreview preview() {
      ReplayScreen s = this.screen();
      return s == null ? null : s.testBlur();
   }

   void build(LongSupplier turning) {
      BlurPreview.Picture[] normal = new BlurPreview.Picture[1];
      BlurPreview.Picture[] longer = new BlurPreview.Picture[1];
      long[] from = new long[1];
      long[] fromLonger = new long[1];
      this.step(() -> {
         this.clouds = this.mc.f_58088711.f_03019041;
         this.mc.f_58088711.f_03019041 = 0;
         this.particles = this.mc.f_58088711.f_02308280;
         this.mc.f_58088711.f_02308280 = 2;
         this.width = this.mc.f_31800787;
         this.height = this.mc.f_74192110;
         this.t.changeResolution(1280, 720);
         this.t.waitMillis(300L);
      });
      this.step(() -> {
         AetherisCore.get().modules.video.vignette.set(false);
         this.rs.advanced.set(false);
         this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
         this.rs.blur.set(RecordingSettings.Blur.OFF);
         this.seek(turning.getAsLong() * 1000000L);
      });
      this.ready();
      this.step(() -> this.key(18));
      this.step(
         () -> {
            this.t
               .check(
                  "Blur look: the export has no row for it without motion blur",
                  this.screen() != null && !this.screen().testChoice("Blur look"),
                  String.valueOf(this.mc.f_70816363)
               );
            this.key(1);
            this.rs.blur.set(RecordingSettings.Blur.X8);
            this.key(18);
         }
      );
      this.step(() -> this.t.waitMillis(400L));
      this.step(() -> this.t.shotAfter("uitest-blur-dialog.png", 3));
      this.step(() -> this.t.check("Blur look: the export's dialog opens it", this.screen() != null && this.screen().testChoice("Blur look"), ""));
      this.made("the normal look", p -> {
         normal[0] = p;
         from[0] = this.preview().from();
         this.t.shot("uitest-blur-normal.png");
      });
      BlurPreview.Picture[] weak = new BlurPreview.Picture[1];
      BlurPreview.Picture[] first = new BlurPreview.Picture[1];
      BlurPreview.Picture[] last = new BlurPreview.Picture[1];
      BlurPreview.Picture[] again = new BlurPreview.Picture[1];
      this.step(() -> this.rs.blurAmount.set(5.0));
      this.made("5% amount", p -> {
         weak[0] = p;
         this.t.shot("uitest-blur-weak.png");
      });
      this.step(() -> {
         this.rs.advanced.set(true);
         this.rs.customFps.set(this.rs.frameRate.get().fps);
         this.rs.blurMode.set(RecordingSettings.BlurMode.MOTION_BLUR);
         this.rs.blurSamples.set(RecordingSettings.Blur.X8.samples);
         this.rs.shutter.set(100.0);
         this.rs.sharpFrame.set(ExportBlur.Sharp.START);
      });
      this.made("5% amount, sharp at the start", p -> first[0] = p);
      this.step(() -> this.rs.sharpFrame.set(ExportBlur.Sharp.END));
      this.made("5% amount, sharp at the end", p -> last[0] = p);
      this.step(() -> {
         this.rs.blurAmount.reset();
         this.rs.sharpFrame.reset();
         this.rs.shutter.reset();
         this.rs.blurSamples.reset();
         this.rs.blurMode.reset();
         this.rs.customFps.reset();
         this.rs.advanced.set(false);
      });
      this.made("the normal amount again", p -> again[0] = p);
      this.step(
         () -> {
            if (normal[0] != null && weak[0] != null && first[0] != null && last[0] != null && again[0] != null) {
               double full = apart(normal[0].blurred(), normal[0].sharp());
               double least = apart(first[0].blurred(), first[0].sharp());
               this.t
                  .check(
                     "Blur look: a weak blur is close to the frame without blur",
                     full > 0.5 && least < full / 5.0,
                     String.format(Locale.ROOT, "apart by %.3f at 5%%, %.3f at 100%%", least, full)
                  );
               this.t
                  .check(
                     "Blur look: a weak blur has the end of the movement in front",
                     apart(weak[0].blurred(), last[0].blurred()) < 0.1 && apart(weak[0].blurred(), first[0].blurred()) > full,
                     String.format(
                        Locale.ROOT,
                        "apart by %.3f from one with its end sharp, %.3f from one with its start",
                        apart(weak[0].blurred(), last[0].blurred()),
                        apart(weak[0].blurred(), first[0].blurred())
                     )
                  );
               this.t
                  .check(
                     "Blur look: the same settings give the same picture again",
                     apart(normal[0].blurred(), again[0].blurred()) < 0.5,
                     "apart by " + apart(normal[0].blurred(), again[0].blurred())
                  );
            }
         }
      );
      this.step(() -> this.rs.blurLength.set(200.0));
      this.made("200% length", p -> {
         longer[0] = p;
         fromLonger[0] = this.preview().from();
         this.t.shot("uitest-blur-long.png");
      });
      this.step(() -> this.key(1));
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            this.t
               .check(
                  "Blur look: afterwards the replay is where it was, with the dialog open",
                  s != null
                     && this.preview() == null
                     && Math.abs(s.position() - turning.getAsLong() * 1000000L) < 100000000L
                     && this.screen() != null
                     && this.screen().testChoice(null),
                  s == null ? "no replay" : "at " + s.position() / 1000000L + " ms"
               );
            this.key(1);
         }
      );
      this.compare("200% length", longer, fromLonger);
      this.step(() -> this.rs.blurLength.reset());
      this.compare("the normal look", normal, from);
      this.withoutTheModule(turning, normal, from);
      this.withTheModule(turning, normal, from);
      this.step(() -> {
         ReplaySession s = Replay.session();
         this.seek(s == null ? 0L : s.duration());
      });
      this.ready();
      this.step(() -> this.key(18));
      this.step(() -> {
         if (this.screen() != null) {
            this.screen().testChoice("Blur look");
         }
      });
      this.made("the end of the recording", p -> this.t.shot("uitest-blur-end.png"));
      this.step(() -> this.key(1));
      this.step(() -> {
         this.key(1);
         this.rs.blur.reset();
         this.rs.advanced.reset();
         this.rs.videoSize.reset();
         AetherisCore.get().modules.video.vignette.reset();
         this.mc.f_58088711.f_03019041 = this.clouds;
         this.mc.f_58088711.f_02308280 = this.particles;
         this.t.changeResolution(this.width, this.height);
         this.t.waitMillis(300L);
      });
   }

   private void key(int key) {
      if (this.screen() != null) {
         this.screen().testKey(key);
      }
   }

   private void seek(long pos) {
      ReplaySession s = Replay.session();
      if (s != null) {
         s.post(() -> {
            s.setPlaying(false);
            s.seek(pos);
         });
      }

      this.deadline = System.nanoTime() + 20000000000L;
      this.t.waitMillis(100L);
   }

   private void ready() {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null && s.catchingUp() && System.nanoTime() < this.deadline) {
            this.again();
         }
      });
   }

   private void made(String what, Consumer<BlurPreview.Picture> then) {
      this.step(() -> {
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitMillis(100L);
      });
      this.step(
         () -> {
            BlurPreview p = this.preview();
            if (p != null && (p.working() || p.picture() == null) && System.nanoTime() < this.deadline) {
               this.again();
            } else {
               boolean there = p != null && !p.working() && p.picture() != null;
               this.t
                  .check(
                     "Blur look: there is a picture for " + what,
                     there && p.picture().width() == this.mc.f_31800787 && p.picture().height() == this.mc.f_74192110,
                     there ? p.picture().width() + "x" + p.picture().height() + (p.cut() ? ", cut by the end" : "") : "none"
                  );
               if (there) {
                  then.accept(p.picture());
               }

               this.t.waitMillis(200L);
            }
         }
      );
   }

   private void compare(String what, BlurPreview.Picture[] seen, long[] from) {
      FrameBlend[] sum = new FrameBlend[1];
      ExportJob[] job = new ExportJob[1];
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null && seen[0] != null) {
            ExportBlur blur = this.rs.exportBlur();
            sum[0] = new FrameBlend(seen[0].width(), seen[0].height(), blur.weights(), blur.linear());
            ExportJob.testPixels = (rgba, bytes) -> {
               if (!sum[0].complete() && bytes == sum[0].width * sum[0].height * 4) {
                  sum[0].add(rgba, !ArcFrame.full());
               }
            };
            String err = s.startExport(from[0], from[0] + 100000000L);
            job[0] = s.export();
            this.t.check("Blur look: an export to compare with starts (" + what + ")", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.step(
         () -> {
            ExportJob j = job[0];
            if (j != null && (j.active() || j.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
               this.again();
            } else {
               ExportJob.testPixels = null;
               if (j != null && seen[0] != null) {
                  boolean whole = sum[0].complete();
                  double apart = whole ? apart(seen[0].blurred(), sum[0].result()) : 255.0;
                  double sharp = apart(seen[0].blurred(), seen[0].sharp());
                  this.t
                     .check(
                        "Blur look: the preview is the first frame of a video from there (" + what + ")",
                        whole && apart < 1.0 && apart < sharp / 3.0,
                        String.format(Locale.ROOT, "apart by %.3f; the frame without blur is by %.3f", apart, sharp)
                     );
                  j.out.delete();
               }
            }
         }
      );
   }

   private void withoutTheModule(LongSupplier turning, BlurPreview.Picture[] normal, long[] from) {
      MotionBlur module = Features.MOTION_BLUR;
      double[] seen = new double[]{255.0};
      long[] captured = new long[1];
      this.lookAgain("the normal look after going there again", turning, p -> seen[0] = normal[0] == null ? 255.0 : apart(normal[0].blurred(), p.blurred()));
      this.step(() -> {
         module.resetSettings();
         module.length.set(module.length.getMax());
         module.setEnabled(true);
         captured[0] = WorldBlur.captured;
      });
      this.lookAgain(
         "the normal look with the Motion Blur module on",
         turning,
         p -> {
            double apart = normal[0] == null ? 255.0 : apart(normal[0].blurred(), p.blurred());
            long drawn = WorldBlur.captured - captured[0];
            this.t
               .check(
                  "Blur look: the Motion Blur module is not in the preview",
                  drawn == 0L && seen[0] < 0.5 && apart <= seen[0] + 0.25,
                  String.format(Locale.ROOT, "apart by %.3f, without it by %.3f, %d passes of it in the renders", apart, seen[0], drawn)
               );
         }
      );
      this.step(() -> module.setEnabled(false));
      List<byte[]> first = new ArrayList<>();
      List<byte[]> second = new ArrayList<>();
      List<byte[]> with = new ArrayList<>();
      long[] passes = new long[2];
      this.video("without the module", first, from, passes);
      this.video("without the module, again", second, from, passes);
      this.step(() -> {
         module.style.set(BlurStyle.TRAIL);
         module.setEnabled(true);
      });
      this.video("with the module", with, from, passes);
      this.step(
         () -> {
            long drawn = passes[1] - passes[0];
            module.setEnabled(false);
            module.resetSettings();
            double usual = furthest(first, second);
            double apart = furthest(first, with);
            this.t
               .check(
                  "Export: the Motion Blur module changes no frame of a video",
                  drawn == 0L && usual < 1.0 && apart <= usual + 0.25,
                  String.format(
                     Locale.ROOT, "%d frames, apart by %.3f at most, two videos without it by %.3f, %d passes of it", with.size(), apart, usual, drawn
                  )
               );
         }
      );
   }

   private void withTheModule(LongSupplier turning, BlurPreview.Picture[] normal, long[] from) {
      MotionBlur module = Features.MOTION_BLUR;
      BlurPreview.Picture[] seen = new BlurPreview.Picture[1];
      long[] at = new long[1];
      long[] before = new long[1];
      long[] captured = new long[1];
      this.step(() -> {
         module.resetSettings();
         module.length.set(20.0);
         this.rs.moduleLength.set(20.0);
         this.rs.moduleBlur.set(RecordingSettings.ModuleBlur.OWN);
         captured[0] = WorldBlur.captured;
      });
      this.lookAgain(
         "the module's blur",
         turning,
         p -> {
            seen[0] = p;
            at[0] = this.preview().from();
            before[0] = Math.max(0L, at[0] - 100000000L);
            double more = normal[0] == null ? 0.0 : apart(p.blurred(), normal[0].blurred());
            this.t
               .check(
                  "Blur look: the Motion Blur module blurs the preview when it is chosen for videos",
                  more > 0.1 && WorldBlur.captured - captured[0] == this.rs.exportBlur().images(),
                  String.format(
                     Locale.ROOT,
                     "apart by %.3f from the export's own blur alone, by %.3f from the frame without, %d passes",
                     more,
                     apart(p.blurred(), p.sharp()),
                     WorldBlur.captured - captured[0]
                  )
               );
            this.t.shot("uitest-blur-module.png");
         }
      );
      List<byte[]> plain = new ArrayList<>();
      List<byte[]> own = new ArrayList<>();
      List<byte[]> game = new ArrayList<>();
      long[] none = new long[2];
      long[] some = new long[2];
      long[] same = new long[2];
      this.video("with the module's own settings for videos", own, before, some);
      this.step(() -> this.rs.moduleBlur.set(RecordingSettings.ModuleBlur.GAME));
      this.video("with the module as in the game", game, before, same);
      this.step(() -> this.rs.moduleBlur.reset());
      this.video("without the module at the same place", plain, before, none);
      this.step(
         () -> {
            int renders = own.size() * this.rs.exportBlur().samples();
            double blurred = furthest(own, plain);
            double alike = furthest(own, game);
            this.t
               .check(
                  "Export: the module's blur is in each render of a video but the first, which has nothing before it",
                  some[1] - some[0] >= renders - 3 && same[1] - same[0] == some[1] - some[0] && none[1] == none[0],
                  some[1] - some[0] + " and " + (same[1] - same[0]) + " passes in " + renders + " renders, " + (none[1] - none[0]) + " without"
               );
            this.t
               .check(
                  "Export: it changes the picture, and is the same with the same settings in the game",
                  blurred > 0.2 && alike < 0.1,
                  String.format(Locale.ROOT, "apart by %.3f from the video without, %.3f from the one with the game's settings", blurred, alike)
               );
            int frame = (int)((at[0] - before[0]) * this.rs.outputFps() / 1000000000L);
            boolean there = seen[0] != null && frame > 0 && frame < own.size();
            double apart = there ? apart(seen[0].blurred(), own.get(frame)) : 255.0;
            double off = there ? apart(seen[0].blurred(), plain.get(frame)) : 255.0;
            this.t
               .check(
                  "Blur look: the preview with the module is the video's frame at that moment",
                  apart < 1.0 && apart < off / 2.0,
                  String.format(Locale.ROOT, "frame %d of %d, apart by %.3f; the one without the module is by %.3f", frame, own.size(), apart, off)
               );
            this.t.check("Export: the module stays off for playing", !module.isEnabled(), "");
            this.rs.moduleLength.reset();
            module.resetSettings();
         }
      );
   }

   private void lookAgain(String what, LongSupplier turning, Consumer<BlurPreview.Picture> then) {
      this.step(() -> this.seek(turning.getAsLong() * 1000000L));
      this.ready();
      this.step(() -> this.key(18));
      this.step(() -> {
         if (this.screen() != null) {
            this.screen().testChoice("Blur look");
         }
      });
      this.made(what, then);
      this.step(() -> this.key(1));
      this.step(() -> this.key(1));
   }

   private void video(String what, List<byte[]> frames, long[] from, long[] passes) {
      FrameBlend[] sum = new FrameBlend[1];
      ExportJob[] job = new ExportJob[1];
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            ExportBlur blur = this.rs.exportBlur();
            int width = this.mc.f_31800787;
            int height = this.mc.f_74192110;
            boolean[] begun = new boolean[1];
            ExportJob.testPixels = (rgba, bytes) -> {
               if (bytes == width * height * 4) {
                  passes[1] = WorldBlur.motions + WorldBlur.means;
                  if (!begun[0]) {
                     begun[0] = true;
                     passes[0] = passes[1];
                  }

                  if (sum[0] == null) {
                     sum[0] = new FrameBlend(width, height, blur.weights(), blur.linear());
                  }

                  sum[0].add(rgba, !ArcFrame.full());
                  if (sum[0].complete()) {
                     frames.add(sum[0].result());
                     sum[0] = null;
                  }
               }
            };
            String err = s.startExport(from[0], from[0] + 150000000L);
            job[0] = s.export();
            this.t.check("Export: a short video starts " + what, err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.step(() -> {
         ExportJob j = job[0];
         if (j != null && (j.active() || j.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
            this.again();
         } else {
            ExportJob.testPixels = null;
            if (j != null) {
               j.out.delete();
            }
         }
      });
   }

   private static double furthest(List<byte[]> a, List<byte[]> b) {
      double most = !a.isEmpty() && a.size() == b.size() ? 0.0 : 255.0;

      for (int i = 0; i < a.size() && i < b.size(); i++) {
         most = Math.max(most, apart(a.get(i), b.get(i)));
      }

      return most;
   }

   private static double apart(byte[] a, byte[] b) {
      if (a.length != b.length) {
         return 255.0;
      } else {
         long sum = 0L;

         for (int i = 0; i < a.length; i++) {
            if (i % 4 != 3) {
               sum += Math.abs((a[i] & 255) - (b[i] & 255));
            }
         }

         return sum / (a.length * 0.75);
      }
   }
}
