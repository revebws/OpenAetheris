package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Module;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.mixin.ChunkProbeRenderChunkAccessor;
import dev.aetheris.mc189.mixin.RenderGlobalAccessor;
import dev.aetheris.mc189.mixin.RenderGlobalChunksAccessor;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_10443251.C_56152438;

final class ExportTerrainChecks {
   private static final String WORLD = "aetheris-uitest-hills";
   private static final long SECOND = 1000000000L;
   private static final int FPS = 60;
   private static final int STEP = 2;
   private static final int APART = 24;
   private static final int WIDTH = 854;
   private static final int HEIGHT = 480;
   private static final int REBUILT = 15;
   private static final String MEASURE = System.getProperty("aetheris.uitest.replay.speed", "");
   private static final boolean PAIR = MEASURE.startsWith("pair");
   private static final boolean MORE = MEASURE.equals("pair-more");
   private static final boolean SPEED = PAIR || Boolean.getBoolean("aetheris.uitest.replay.speed");
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private final VideoSettings video;
   private long deadline;
   private boolean opened;
   private String openError;
   private Recording rec;
   private int clouds;
   private int distance;
   private int limit;
   private int width;
   private int height;
   private final List<Module> on;
   private long phase;
   private float yaw;
   private long standsAt;
   private long skyAt;
   private long fliesAt;
   private long items;
   private final List<String> marks;

   ExportTerrainChecks(UiTestController t) {
      this.video = AetherisCore.get().modules.video;
      this.on = new ArrayList<>();
      this.marks = new ArrayList<>();
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private void again(int millis) {
      this.t.stepIndex--;
      this.t.waitMillis(millis);
   }

   void build() {
      this.openHills();
      this.record();
      this.watch();
      if (PAIR) {
         this.pair();
      } else if (SPEED) {
         this.speed();
      } else {
         this.compare();
      }

      this.leave();
   }

   private void openHills() {
      this.step(() -> {
         this.t.tickAction = () -> {
            this.mc.f_26407825.m_99760164();
            this.mc.m_85741928(null);
            this.mc.m_52715402(new C_95462098());
         };
         this.t.waitTicks(20);
      });
      this.step(
         () -> {
            this.clouds = this.mc.f_58088711.f_03019041;
            this.distance = this.mc.f_58088711.f_97289845;
            this.limit = this.mc.f_58088711.f_35709851;
            this.mc.f_58088711.f_03019041 = 0;
            this.mc.f_58088711.f_97289845 = 12;

            for (BooleanSetting s : List.of(this.video.animWater, this.video.animLava, this.video.animFire, this.video.animPortal, this.video.animOther)) {
               s.set(false);
            }

            for (Module m : AetherisCore.get().modules.getModules()) {
               if (m.isEnabled()) {
                  this.on.add(m);
                  m.setEnabled(false);
               }
            }

            this.width = this.mc.f_31800787;
            this.height = this.mc.f_74192110;
            if (!SPEED) {
               this.t.changeResolution(854, 480);
            }

            this.t.tickAction = () -> {
               this.mc.m_98129977().m_45678673("aetheris-uitest-hills");
               this.mc
                  .m_16362034(
                     "aetheris-uitest-hills",
                     "aetheris-uitest-hills",
                     new C_06007608(4242L, C_36868821.f_11202516, false, false, C_61837504.f_99408143).m_53339308()
                  );
            };
            this.deadline = System.nanoTime() + 90000000000L;
            this.t.waitTicks(40);
         }
      );
      this.step(() -> {
         boolean there = this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null;
         if (!there && System.nanoTime() < this.deadline) {
            this.again(100);
         } else {
            this.t.check("Export terrain: the world with hills opens", there, String.valueOf(this.mc.f_70816363));
            this.command("/gamerule doMobSpawning false");
            this.command("/gamerule doMobLoot false");
            this.command("/gamerule doTileDrops false");
            this.command("/gamerule doDaylightCycle false");
            this.command("/time set 6000");
            this.command("/kill @e[type=!Player]");
            this.mc.f_28396371.f_77844715.f_86452611 = true;
            this.mc.f_28396371.m_11118191();
            C_32594356 top = this.mc.f_26407825.m_45270422(new C_32594356(this.mc.f_28396371));
            this.command("/tp @p " + top.m_32364273() + ".5 " + (top.m_62825721() + 24) + " " + top.m_23514936() + ".5 0 15");
            this.mc.f_58088711.f_35709851 = 60;
            this.deadline = System.nanoTime() + 60000000000L;
            this.t.waitMillis(8000L);
         }
      });
      this.waitForSections();
   }

   private void waitForSections() {
      int[] quiet = new int[1];
      this.step(() -> {
         Set<?> waiting = ((RenderGlobalAccessor)this.mc.f_48619021).aetheris$getChunksToUpdate();
         quiet[0] = waiting.isEmpty() ? quiet[0] + 1 : 0;
         if (quiet[0] < 20 && System.nanoTime() < this.deadline) {
            this.again(100);
         }
      });
   }

   private void command(String line) {
      this.mc.f_28396371.m_83442988(line);
   }

   private long items() {
      return this.mc.f_26407825.f_97717459.stream().filter(e -> e instanceof C_06774341).count();
   }

   private void mark(String what) {
      this.phase = System.nanoTime();
      this.yaw = this.mc.f_28396371.f_80130373;
      this.marks.add(Recorder.recordedMillis() + " " + what);
   }

   private void moves(String what, long nanos, Consumer<Double> frame) {
      this.step(() -> this.mark(what));
      this.step(() -> {
         double done = (double)(System.nanoTime() - this.phase) / nanos;
         frame.accept(Math.min(1.0, done));
         if (done < 1.0) {
            this.t.again();
            this.t.waitFrames(1);
         }
      });
   }

   private void view(int view) {
      this.step(() -> {
         this.mark("F5");
         this.mc.f_58088711.f_33865429 = view;
         this.mc.f_48619021.m_75387701();
         this.t.waitMillis(600L);
      });
   }

   private void record() {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.mc.f_58088711.f_06955029 = true;
         this.mc.f_58088711.f_33865429 = 0;
         this.rs.resetSettings();
         this.rs.mode.set(RecordingSettings.Mode.MANUAL);
         Recorder.requestToggle();
         this.t.waitMillis(1500L);
      });
      this.step(() -> {
         this.t.check("Export terrain: a recording starts", Recorder.isRecording(), "error " + Recorder.lastError());
         this.standsAt = Recorder.recordedMillis();
         this.items = this.items();
         this.mark("stands");
         this.t.waitMillis(SPEED ? 2500L : 500L);
      });
      if (PAIR) {
         float[] pitch = new float[1];
         this.step(() -> {
            pitch[0] = this.mc.f_28396371.f_03549461;
            this.mc.f_28396371.f_03549461 = -90.0F;
            this.skyAt = Recorder.recordedMillis();
            this.mark("looks at the sky");
            this.t.waitMillis(2500L);
         });
         this.step(() -> this.mc.f_28396371.f_03549461 = pitch[0]);
      }

      this.view(1);
      this.view(2);
      this.view(0);
      this.step(() -> {
         this.mark("turns at once");
         this.mc.f_28396371.f_80130373 += 90.0F;
         this.t.waitMillis(700L);
      });
      this.moves("turns slowly", 1500000000L, done -> this.mc.f_28396371.f_80130373 = this.yaw + 270.0F * done.floatValue());
      this.step(() -> this.fliesAt = Recorder.recordedMillis());
      this.moves("flies into new land", 4000000000L, done -> {
         this.mc.f_28396371.f_24826402 = -Math.sin(Math.toRadians(this.yaw)) * 2.5;
         this.mc.f_28396371.f_21201587 = Math.cos(Math.toRadians(this.yaw)) * 2.5;
         this.mc.f_28396371.f_35148123 = 0.0;
      });
      this.step(() -> {
         this.items = this.items + this.items();
         this.t.check("Export terrain: no dropped item is in the recording", this.items == 0L, this.items + " at its start and its end");
         Recorder.requestToggle();
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitTicks(10);
      });
      this.step(
         () -> {
            if (Recorder.finishing() && System.nanoTime() < this.deadline) {
               this.again(50);
            } else {
               List<Recording> list = RecordingStore.list();
               this.rec = list.isEmpty() ? null : list.get(0);
               this.t
                  .check(
                     "Export terrain: the recording is whole",
                     this.rec != null && this.rec.complete,
                     this.rec == null ? "none" : this.rec.durationMs + " ms; " + String.join(", ", this.marks)
                  );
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

   private void watch() {
      this.step(() -> {
         this.opened = false;
         Replay.openAsync(this.rec, p -> {}, err -> {
            this.openError = err;
            this.opened = true;
            if (err == null) {
               this.mc.m_52715402(new ReplayScreen(new C_95462098()));
            }
         });
         this.deadline = System.nanoTime() + 60000000000L;
         this.t.waitMillis(250L);
      });
      this.step(() -> {
         ReplaySession s = Replay.session();
         boolean ready = this.opened && s != null && this.mc.f_28396371 != null && !s.catchingUp();
         if (!ready && this.openError == null && System.nanoTime() < this.deadline) {
            this.again(250);
         } else {
            this.t.check("Export terrain: the recording opens", ready, "error " + this.openError);
            this.rs.advanced.set(true);
            this.rs.customFps.set(60.0);
            this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
            this.t.waitMillis(1000L);
         }
      });
   }

   private void everything(Runnable walk) {
      Set<C_68333747> queue = ((RenderGlobalChunksAccessor)this.mc.f_48619021).aetheris$chunksToUpdate();
      C_68333747[] sections = ((RenderGlobalAccessor)this.mc.f_48619021).aetheris$viewFrustum().f_18242127;
      long end = System.nanoTime() + 20000000000L;
      boolean open = true;

      while (open && System.nanoTime() < end) {
         open = false;

         for (C_68333747 section : sections) {
            C_10443251 task = ((ChunkProbeRenderChunkAccessor)section).aetheris$probeCompileTask();
            if (section.m_34795040()) {
               queue.add(section);
               open = true;
            } else if (section.m_06437328() == C_78125257.f_72200739 || task != null && task.m_42040679() != C_56152438.f_56781779) {
               open = true;
            }
         }

         this.mc.f_48619021.m_47246933(System.nanoTime() + 5000000L);
      }

      if (open) {
         this.t.check("Export terrain: every section around the camera gets built", false, "not within 20 s");
      }

      walk.run();
   }

   private Consumer<Runnable> nothing() {
      int[] frames = new int[1];
      return walk -> {
         if (++frames[0] == 15) {
            this.mc.f_48619021.m_12518137();
         }
      };
   }

   private void export(ExportTerrainChecks.Video v, long from, long to, int fps, Consumer<Runnable> terrain, boolean pixels) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.customFps.set(fps);
            ExportJob.testTerrain = terrain;
            ExportJob.testPixels = !pixels ? null : (rgba, bytes) -> {
               int w = this.mc.f_31800787;
               int h = bytes / 4 / w;
               int n = 0;
               byte[] light = new byte[(w + 2 - 1) / 2 * ((h + 2 - 1) / 2)];

               for (int y = 0; y < h; y += 2) {
                  for (int x = 0; x < w; x += 2) {
                     int i = (y * w + x) * 4;
                     light[n++] = (byte)((rgba[i] & 255) * 77 + (rgba[i + 1] & 255) * 150 + (rgba[i + 2] & 255) * 29 >> 8);
                  }
               }

               v.frames.add(light);
            };
            String err = s.startExport(from * 1000000L, to * 1000000L);
            v.job = s.export();
            this.t.check("Export terrain: the export " + v.name + " starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 180000000000L;
         }
      });
      this.step(() -> {
         ExportJob j = v.job;
         if (j != null && (j.active() || j.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
            this.again(10);
         } else {
            ExportJob.testTerrain = null;
            ExportJob.testPixels = null;
            if (j != null) {
               AetherisClient.LOGGER.info("[uitest] export {}: {} {}", v.name, j.state(), j.result());
               if (j.state() != ExportJob.State.DONE) {
                  this.t.check("Export terrain: the export " + v.name + " ends", false, j.state() + ", " + j.error());
               }

               j.out.delete();
            }
         }
      });
   }

   private void compare() {
      ExportTerrainChecks.Video client = new ExportTerrainChecks.Video("of the client");
      ExportTerrainChecks.Video all = new ExportTerrainChecks.Video("with every section built");
      ExportTerrainChecks.Video repeated = new ExportTerrainChecks.Video("of the client, repeating renders");
      ExportTerrainChecks.Video all2 = new ExportTerrainChecks.Video("with every section built, again");
      ExportTerrainChecks.Video none = new ExportTerrainChecks.Video("without a wait");
      this.step(() -> {
         long from = Math.max(0L, this.standsAt);
         long to = this.rec.durationMs - 50L;
         List<UiTestController.Step> later = new ArrayList<>(this.t.steps.subList(this.t.stepIndex, this.t.steps.size()));
         this.t.steps.subList(this.t.stepIndex, this.t.steps.size()).clear();
         this.export(client, from, to, 60, null, true);
         this.t.steps.add(() -> ExportJob.testRenderWait = 1L);
         this.export(repeated, from, to, 60, null, true);
         this.t.steps.add(() -> ExportJob.testRenderWait = 0L);
         this.export(all, from, to, 60, this::everything, true);
         this.export(none, from, to, 60, this.nothing(), true);
         this.export(all2, from, to, 60, this::everything, true);
         this.t.steps.addAll(later);
      });
      this.step(
         () -> {
            int n = all.frames.size();
            this.t
               .check(
                  "Export terrain: the exports have the same frames",
                  n > 400 && client.frames.size() == n && repeated.frames.size() == n && none.frames.size() == n && all2.frames.size() == n,
                  client.frames.size() + ", " + repeated.frames.size() + ", " + n + ", " + none.frames.size() + ", " + all2.frames.size()
               );
            double other = this.worst(all2, all, null);
            double with = this.worst(client, all, "export-terrain-client");
            double again = this.worst(repeated, all, "export-terrain-repeated");
            double without = this.worst(none, all, "export-terrain-none");
            this.t
               .check(
                  "Export terrain: every frame shows the whole terrain",
                  with <= other + 5.0E-4,
                  String.format(
                     Locale.ROOT, "worst frame %.3f%% of the pixels apart, two exports that waited for everything %.3f%%", with * 100.0, other * 100.0
                  )
               );
            this.t
               .check(
                  "Export terrain: a render that is repeated changes nothing in the video",
                  again <= other + 5.0E-4 && repeated.job.repeats() > 20,
                  String.format(Locale.ROOT, "%d renders repeated, worst frame %.3f%% of the pixels apart", repeated.job.repeats(), again * 100.0)
               );
            this.t
               .check(
                  "Export terrain: the comparison notices an export that does not wait",
                  without > other + 0.02,
                  String.format(Locale.ROOT, "worst frame %.3f%% of the pixels apart", without * 100.0)
               );
         }
      );
   }

   private double worst(ExportTerrainChecks.Video a, ExportTerrainChecks.Video whole, String picture) {
      int n = Math.min(a.frames.size(), whole.frames.size());
      double worst = 0.0;
      int at = 0;
      int differ = 0;
      StringBuilder parts = new StringBuilder();

      for (int i = 0; i < n; i++) {
         byte[] x = a.frames.get(i);
         byte[] y = whole.frames.get(i);
         int apart = 0;

         for (int k = 0; k < Math.min(x.length, y.length); k++) {
            if (Math.abs((x[k] & 255) - (y[k] & 255)) > 24) {
               apart++;
            }
         }

         double part = (double)apart / Math.max(1, x.length);
         if (part > 5.0E-4) {
            differ++;
            if (parts.length() < 1500) {
               parts.append(String.format(Locale.ROOT, " %d:%.2f%%", i, part * 100.0));
            }
         }

         if (part > worst) {
            worst = part;
            at = i;
         }
      }

      AetherisClient.LOGGER
         .info(
            "[uitest] export {}: {} of {} frames differ from the whole terrain, worst {} ({}%);{}",
            a.name,
            differ,
            n,
            at,
            String.format(Locale.ROOT, "%.3f", worst * 100.0),
            parts
         );
      if (picture != null && n > 0) {
         this.write(a.frames.get(at), picture + "-worst.png");
         this.write(whole.frames.get(at), picture + "-whole.png");
      }

      return worst;
   }

   private void write(byte[] light, String name) {
      int w = (this.mc.f_31800787 + 2 - 1) / 2;
      int h = light.length / w;
      BufferedImage image = new BufferedImage(w, h, 10);
      image.getRaster().setDataElements(0, 0, w, h, light);
      File dir = new File(this.mc.f_25803373, "screenshots");
      dir.mkdirs();

      try {
         ImageIO.write(image, "png", new File(dir, name));
      } catch (IOException var8) {
         this.t.check("Export terrain: a picture can be written", false, var8.toString());
      }
   }

   private void speed() {
      Consumer<Runnable> without = walk -> {};
      this.step(
         () -> {
            List<UiTestController.Step> later = new ArrayList<>(this.t.steps.subList(this.t.stepIndex, this.t.steps.size()));
            this.t.steps.subList(this.t.stepIndex, this.t.steps.size()).clear();
            this.export(new ExportTerrainChecks.Video("to warm up"), this.standsAt + 200L, this.standsAt + 2200L, 480, null, false);

            for (int i = 0; i < 16; i++) {
               boolean wait = i % 4 == 0 || i % 4 == 3;
               this.export(
                  new ExportTerrainChecks.Video(wait ? "standing, with" : "standing, without"),
                  this.standsAt + 200L,
                  this.standsAt + 2200L,
                  480,
                  wait ? null : without,
                  false
               );
            }

            for (int i = 0; i < 8; i++) {
               boolean wait = i % 4 == 0 || i % 4 == 3;
               this.export(
                  new ExportTerrainChecks.Video(wait ? "flying, with" : "flying, without"),
                  this.fliesAt,
                  this.fliesAt + 3800L,
                  60,
                  wait ? null : without,
                  false
               );
            }

            this.t.steps.addAll(later);
         }
      );
   }

   private void pair() {
      this.step(
         () -> {
            List<UiTestController.Step> later = new ArrayList<>(this.t.steps.subList(this.t.stepIndex, this.t.steps.size()));
            this.t.steps.subList(this.t.stepIndex, this.t.steps.size()).clear();
            this.export(new ExportTerrainChecks.Video("to warm up"), this.standsAt + 200L, this.standsAt + 2200L, 480, null, false);
            Consumer<Runnable> without = walk -> {};

            for (int i = 0; i < 4; i++) {
               boolean turned = i == 1 || i == 2;
               beside(MORE, turned, () -> this.export(new ExportTerrainChecks.Video("sky"), this.skyAt + 200L, this.skyAt + 2200L, 480, null, false), () -> {
                  this.step(() -> this.rs.showProgress.set(false));
                  this.export(new ExportTerrainChecks.Video("sky, no panel"), this.skyAt + 200L, this.skyAt + 2200L, 480, null, false);
                  this.step(this.rs.showProgress::reset);
               });
               beside(
                  MORE && turned,
                  i == 1,
                  () -> this.export(new ExportTerrainChecks.Video("hills"), this.standsAt + 200L, this.standsAt + 2200L, 480, null, false),
                  () -> this.export(new ExportTerrainChecks.Video("hills, no wait"), this.standsAt + 200L, this.standsAt + 2200L, 480, without, false)
               );
               beside(
                  MORE && turned,
                  i == 1,
                  () -> this.export(new ExportTerrainChecks.Video("flight"), this.fliesAt, this.fliesAt + 3800L, 60, null, false),
                  () -> this.export(new ExportTerrainChecks.Video("flight, no wait"), this.fliesAt, this.fliesAt + 3800L, 60, without, false)
               );
               if (i % 2 == 1) {
                  this.step(() -> {
                     this.rs.blurMode.set(RecordingSettings.BlurMode.MOTION_BLUR);
                     this.rs.blurSamples.set(4.0);
                  });
                  this.export(new ExportTerrainChecks.Video("hills with motion blur"), this.standsAt + 200L, this.standsAt + 2200L, 240, null, false);
                  this.step(this.rs.blurMode::reset);
               }
            }

            this.t.steps.addAll(later);
         }
      );
   }

   private static void beside(boolean both, boolean turned, Runnable one, Runnable other) {
      if (both && turned) {
         other.run();
      }

      one.run();
      if (both && !turned) {
         other.run();
      }
   }

   private void leave() {
      this.step(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.waitMillis(300L);
      });
      this.step(() -> {
         if (this.rec != null) {
            RecordingStore.delete(this.rec);
         }

         this.mc.f_58088711.f_03019041 = this.clouds;
         this.mc.f_58088711.f_97289845 = this.distance;
         this.mc.f_58088711.f_35709851 = this.limit;
         this.mc.f_58088711.f_06955029 = false;
         this.mc.f_58088711.f_33865429 = 0;
         this.on.forEach(m -> m.setEnabled(true));
         if (this.mc.f_31800787 != this.width || this.mc.f_74192110 != this.height) {
            this.t.changeResolution(this.width, this.height);
         }

         this.video.resetSettings();
         this.rs.resetSettings();
         this.mc.m_98129977().m_45678673("aetheris-uitest-hills");
      });
   }

   private static final class Video {
      final String name;
      final List<byte[]> frames = new ArrayList<>();
      ExportJob job;

      Video(String name) {
         this.name = name;
      }
   }
}
