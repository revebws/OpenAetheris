package dev.aetheris.mc189.bench;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.EntityAbShot;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_95462098;

final class ReplayRun {
   static final int PAIRS = Integer.getInteger("aetheris.diag.replayRun", -1);
   static final boolean ON = PAIRS >= 0;
   private static final String FILE = System.getProperty("aetheris.diag.replayFile", "");
   private static final Set<String> BEFORE = new HashSet<>();
   private static final double[] SPEEDS = new double[]{1.0, 0.25, 4.0};
   private static final int SEEKS = 12;
   private static final Random RANDOM = new Random(5L);
   private static ReplayRun.Stage stage = ReplayRun.Stage.LEAVE;
   private static int count;
   private static long until;
   private static long limit;
   private static boolean opened;
   private static String openError;
   private static ExportJob job;
   private static RecordingSettings.FrameRate savedRate;

   private ReplayRun() {
   }

   private static void settleVignette(Minecraft mc) {
      if (mc.f_28396371 != null) {
         mc.f_28235293.f_58317046 = C_45510667.m_08389758(1.0F - mc.f_28396371.m_95186532(1.0F), 0.0F, 1.0F);
      }
   }

   static void begin() {
      for (Recording r : RecordingStore.list()) {
         BEFORE.add(r.dir.getName());
      }
   }

   static boolean step(Minecraft mc, long now) {
      if (limit == 0L) {
         limit = now + 240000000000L;
      }

      if (now > limit) {
         return failed(mc, "timed out in " + stage);
      } else {
         ReplaySession s = Replay.session();
         if (stage.ordinal() <= ReplayRun.Stage.OPENING.ordinal() || s != null && s.error() == null) {
            switch (stage) {
               case LEAVE:
                  mc.f_26407825.m_99760164();
                  mc.m_85741928(null);
                  mc.m_52715402(new C_95462098());
                  until = now + 1000000000L;
                  next(ReplayRun.Stage.OPEN);
                  break;
               case OPEN:
                  if (now >= until && !Recorder.finishing()) {
                     Recording mine = null;

                     for (Recording r : RecordingStore.list()) {
                        mine = FILE.isEmpty() ? (BEFORE.contains(r.dir.getName()) ? mine : r) : (FILE.equals(r.dir.getName()) ? r : mine);
                     }

                     if (mine == null) {
                        return failed(mc, "no recording of this run");
                     }

                     Replay.openAsync(mine, p -> {}, errx -> {
                        openError = errx;
                        opened = true;
                        if (errx == null) {
                           mc.m_52715402(new ReplayScreen(new C_95462098()));
                        }
                     });
                     next(ReplayRun.Stage.OPENING);
                  }
                  break;
               case OPENING:
                  if (openError != null) {
                     return failed(mc, openError);
                  }

                  if (opened && s != null && mc.f_26407825 != null && mc.f_28396371 != null && !s.catchingUp()) {
                     AetherisClient.LOGGER.info("[bench] replay: open, {} ms", s.duration() / 1000000L);
                     next(ReplayRun.Stage.SPEED);
                     speed(s, now);
                  }
                  break;
               case SPEED:
                  if (now >= until) {
                     if (++count < SPEEDS.length) {
                        speed(s, now);
                     } else {
                        s.post(() -> s.setSpeed(1.0));
                        next(ReplayRun.Stage.SEEK);
                     }
                  }
                  break;
               case SEEK:
                  long to = count == 0 ? 0L : place(s);
                  s.post(() -> {
                     s.seek(to);
                     s.setPlaying(true);
                  });
                  until = now + 700000000L;
                  stage = ReplayRun.Stage.SOUGHT;
                  break;
               case SOUGHT:
                  if (s.catchingUp() || mc.f_26407825 == null) {
                     until = now + 700000000L;
                  } else if (now >= until) {
                     count++;
                     stage = ReplayRun.Stage.SEEK;
                     if (count == 12) {
                        AetherisClient.LOGGER.info("[bench] replay: sought {} times", 12);
                        next(ReplayRun.Stage.PAIR_SEEK);
                     }
                  }
                  break;
               case PAIR_SEEK:
                  if (count == PAIRS) {
                     next(ReplayRun.Stage.EXPORT);
                  } else {
                     long at = place(s);
                     s.post(() -> {
                        s.setPlaying(false);
                        s.seek(at);
                     });
                     until = now + 1500000000L;
                     stage = ReplayRun.Stage.PAIR;
                  }
                  break;
               case PAIR:
                  if (now >= until && !s.catchingUp() && mc.f_26407825 != null) {
                     settleVignette(mc);
                     int left = EntityAbShot.step(mc, "replay-" + String.format(Locale.ROOT, "%02d", count));
                     if (left < 0) {
                        return failed(mc, "the opt has no switch or does not run");
                     }

                     if (left == 0) {
                        count++;
                        stage = ReplayRun.Stage.PAIR_SEEK;
                     }
                  }
                  break;
               case EXPORT:
                  RecordingSettings rs = AetherisCore.get().modules.recording;
                  if (savedRate == null) {
                     savedRate = rs.frameRate.get();
                  }

                  if (count == 2) {
                     next(ReplayRun.Stage.END);
                  } else {
                     rs.frameRate.set(count == 0 ? RecordingSettings.FrameRate.FPS60 : RecordingSettings.FrameRate.FPS240);
                     long from = s.duration() / 2L;
                     String err = s.startExport(from, from + (count == 0 ? 3000000000L : 1000000000L));
                     job = s.export();
                     if (err != null) {
                        return failed(mc, "export: " + err);
                     }

                     stage = ReplayRun.Stage.EXPORTING;
                  }
                  break;
               case EXPORTING:
                  if (job == null || !job.active() && job.state() != ExportJob.State.FINISHING) {
                     AetherisClient.LOGGER
                        .info(
                           "[bench] replay: export {}: {} of {} frames, {} bytes, error {}",
                           job == null ? null : job.state(),
                           job == null ? 0 : job.frames(),
                           job == null ? 0 : job.total(),
                           job == null ? 0L : job.out.length(),
                           job == null ? null : job.error()
                        );
                     count++;
                     stage = ReplayRun.Stage.EXPORT;
                  }
                  break;
               default:
                  AetherisClient.LOGGER.info("[bench] replay: done");
                  close(mc);
                  return false;
            }

            return true;
         } else {
            return failed(mc, s == null ? "the replay is gone" : s.error());
         }
      }
   }

   private static void next(ReplayRun.Stage s) {
      stage = s;
      count = 0;
   }

   private static void speed(ReplaySession s, long now) {
      double v = SPEEDS[count];
      s.post(() -> {
         s.setSpeed(v);
         s.setPlaying(true);
      });
      until = now + (count == 0 ? 8000000000L : 3000000000L);
   }

   private static long place(ReplaySession s) {
      return (long)(s.duration() * (0.35 + 0.55 * RANDOM.nextDouble()));
   }

   private static boolean failed(Minecraft mc, String why) {
      AetherisClient.LOGGER.error("[bench] replay: FAILED: {}", why);
      close(mc);
      return false;
   }

   private static void close(Minecraft mc) {
      if (savedRate != null) {
         AetherisCore.get().modules.recording.frameRate.set(savedRate);
      }

      if (Replay.session() != null) {
         mc.m_52715402(new C_95462098());
         Replay.close();
      }
   }

   private static enum Stage {
      LEAVE,
      OPEN,
      OPENING,
      SPEED,
      SEEK,
      SOUGHT,
      PAIR_SEEK,
      PAIR,
      EXPORT,
      EXPORTING,
      END;
   }
}
