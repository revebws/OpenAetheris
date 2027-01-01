package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.replay.BlurPreview;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.ExportSize;
import dev.aetheris.mc189.replay.RecordingIndicator;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.replay.EscAfterExport;
import dev.aetheris.replay.ExportBlur;
import dev.aetheris.replay.OtherSound;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.replay.VideoFiles;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class ReplayScreen extends ScaledScreen {
   private static final double[] SPEEDS = new double[]{0.25, 0.5, 1.0, 2.0, 4.0};
   private static final long HIDE_NANOS = 2500000000L;
   private static final long NOTICE_NANOS = 10000000000L;
   private static final long REST_NANOS = 150000000L;
   private static final int CONTROLS = 84;
   private static final String LOOK = "Packs and shaders";
   private static final String BLUR = "Blur look";
   private static final String MODULE_BLUR = "Motion Blur module";
   private static final String OTHER_SOUND = "Other apps' sound";
   private static final String VIEW = "View";
   private final C_85740840 parent;
   private final Widgets.Ctx ctx = new Widgets.Ctx();
   private final List<MenuKit.Btn> buttons = new ArrayList<>();
   private final MenuKit.Btn play;
   private final MenuKit.Btn speedBtn;
   private final MenuKit.Btn inBtn;
   private final MenuKit.Btn outBtn;
   private final MenuKit.Btn viewBtn;
   private final MenuKit.Btn lookBtn;
   private final MenuKit.Btn exportBtn;
   private final MenuKit.Btn closeBtn;
   private MenuKit.Modal modal;
   private BlurLook blurLook;
   private ViewPanel view;
   private long lastNanos = System.nanoTime();
   private long lastMove = System.nanoTime();
   private int lastMx = -1;
   private int lastMy = -1;
   private boolean uiHidden;
   private float shown = 1.0F;
   private boolean scrubbing;
   private boolean resumeAfterScrub;
   private long inPoint = -1L;
   private long outPoint = -1L;
   private int speedIndex = 2;
   private float barX;
   private float barW;
   private float barY;
   private C_85740840 embedded;
   private int embeddedKind = -1;
   private String told;
   private long toldAt;
   private double otherVolume = 100.0;
   private ExportJob exporting;
   private final EscAfterExport afterExport = new EscAfterExport();
   private File saveTo;
   private SaveDialog saving;
   private MenuKit.Modal exportModal;
   private ExportJob closedPanel;
   private long scrubPos;
   private long scrubFrom;
   private long scrubSince;
   private boolean jumpWaits;

   public ReplayScreen(C_85740840 parent) {
      this.parent = parent;
      this.play = this.add(new MenuKit.Btn("", "play", 2, this::togglePlay));
      this.play.tip = "Play / pause (Space)";
      this.speedBtn = this.add(new MenuKit.Btn("1x", "gauge", 2, this::cycleSpeed));
      this.speedBtn.tip = "Playback speed";
      this.inBtn = this.add(new MenuKit.Btn("Start", "flag", 2, () -> this.setIn(this.position())));
      this.inBtn.tip = "Export from here (I)";
      this.outBtn = this.add(new MenuKit.Btn("End", "flag", 2, () -> this.setOut(this.position())));
      this.outBtn.tip = "Export up to here (O)";
      this.viewBtn = this.add(new MenuKit.Btn("View", "eye", 2, this::toggleView));
      this.lookBtn = this.add(new MenuKit.Btn("Packs and shaders", "palette", 2, () -> this.openLook(false)));
      this.exportBtn = this.add(new MenuKit.Btn("Export", "clapperboard", 0, this::openExport));
      this.closeBtn = this.add(new MenuKit.Btn("", "x", 2, this::exit));
      this.closeBtn.tip = "Close (Esc)";
   }

   private MenuKit.Btn add(MenuKit.Btn b) {
      this.buttons.add(b);
      return b;
   }

   @Override
   public boolean m_94022149() {
      return false;
   }

   private ReplaySession session() {
      return Replay.session();
   }

   private long position() {
      ReplaySession s = this.session();
      return s == null ? 0L : s.position();
   }

   private void post(Runnable r) {
      ReplaySession s = this.session();
      if (s != null) {
         s.post(r);
      }
   }

   private void togglePlay() {
      this.post(() -> {
         ReplaySession s = this.session();
         s.setPlaying(!s.playing());
      });
   }

   private void cycleSpeed() {
      this.speedIndex = (this.speedIndex + 1) % SPEEDS.length;
      double v = SPEEDS[this.speedIndex];
      this.speedBtn.label = (v == Math.rint(v) ? String.valueOf((int)v) : String.valueOf(v)) + "x";
      this.post(() -> this.session().setSpeed(v));
   }

   private void seek(long pos) {
      this.post(() -> this.session().seek(pos));
   }

   private void setIn(long pos) {
      this.inPoint = this.inPoint == pos ? -1L : pos;
      if (this.outPoint >= 0L && this.inPoint >= this.outPoint) {
         this.outPoint = -1L;
      }
   }

   private void setOut(long pos) {
      this.outPoint = this.outPoint == pos ? -1L : pos;
      if (this.inPoint >= 0L && this.outPoint >= 0L && this.outPoint <= this.inPoint) {
         this.inPoint = -1L;
      }
   }

   private void exit() {
      this.post(() -> {
         Replay.close();
         this.f_78495264.m_52715402(this.parent);
      });
   }

   private void toggleView() {
      ReplaySession s = this.session();
      if (this.view != null) {
         this.view.release();
         this.view = null;
      } else if (s != null) {
         this.view = new ViewPanel(s, this::toggleView);
      }
   }

   private void openLook(boolean exportAfter) {
      this.post(() -> {
         ReplaySession s = this.session();
         boolean resume = s.playing();
         s.setPlaying(false);
         this.modal = null;
         this.f_78495264.m_52715402(new LookScreen(this, s, () -> {
            if (resume) {
               this.post(() -> this.session().setPlaying(true));
            }

            if (exportAfter) {
               this.openExport();
            }
         }));
      });
   }

   void begin(boolean export) {
      this.post(() -> {
         this.session().setPlaying(!export);
         if (export) {
            this.openExport();
         }
      });
   }

   private void openExport() {
      ReplaySession s = this.session();
      AetherisCore core = AetherisCore.get();
      if (s != null && core != null) {
         RecordingSettings rs = core.modules.recording;
         long from = Math.max(0L, this.inPoint);
         long to = this.outPoint >= 0L ? this.outPoint : s.duration();
         MenuKit.Modal m = new MenuKit.Modal("Export video");
         double speed = rs.exportSpeed();
         int[] size = ExportSize.of(rs);
         m.message = String.format(
            "%s to %s (%s of video). %d x %d, %d FPS, %s. Change the output in Settings, Recordings.",
            RecordingIndicator.format(from / 1000000L),
            RecordingIndicator.format(to / 1000000L),
            RecordingIndicator.format((long)((to - from) / speed / 1000000.0)),
            size[0],
            size[1],
            rs.outputFps(),
            !rs.advanced.get() && rs.exportCodec() == rs.codec.get() ? rs.quality.get().toString() : rs.exportCodec().toString()
         );
         if (!s.viewLine().isEmpty()) {
            m.message = m.message + " View: " + s.viewLine() + ".";
         }

         m.choice("Frame rate", fpsLabel(rs), () -> {
            RecordingSettings.FrameRate[] all = RecordingSettings.FrameRate.values();
            rs.frameRate.set(all[(rs.frameRate.get().ordinal() + 1) % all.length]);
            this.openExport();
         });
         m.choice("Quality", rs.quality.get().toString(), () -> {
            RecordingSettings.Quality[] all = RecordingSettings.Quality.values();
            rs.quality.set(all[(rs.quality.get().ordinal() + 1) % all.length]);
            this.openExport();
         });
         m.choice("Motion blur", blurLabel(rs), () -> {
            RecordingSettings.Blur[] all = RecordingSettings.Blur.values();
            rs.blur.set(all[(rs.blur.get().ordinal() + 1) % all.length]);
            this.openExport();
         });
         if (rs.advanced.get()) {
            for (int i = 0; i < m.choices.size(); i++) {
               m.choices.get(i).enabled = false;
            }
         }

         ExportBlur blur = rs.exportBlur();
         RecordingSettings.ModuleBlur module = rs.moduleBlur.get();
         m.choice("Motion Blur module", Paint.get().fit(module.toString(), 140.0F, 12.5F, 1), () -> {
            RecordingSettings.ModuleBlur[] all = RecordingSettings.ModuleBlur.values();
            rs.moduleBlur.set(all[(module.ordinal() + 1) % all.length]);
            this.openExport();
         });
         if (blur.on() || module != RecordingSettings.ModuleBlur.OFF) {
            m.choice("Blur look", Paint.get().fit(blur.on() ? blur.toText() : "Preview and settings", 140.0F, 12.5F, 1), () -> this.openBlurLook(rs)).icon = "chevron-right";
         }

         m.choice("Video size", Paint.get().fit(sizeLabel(rs.videoSize.get(), size), 140.0F, 12.5F, 1), () -> {
            RecordingSettings.VideoSize[] all = RecordingSettings.VideoSize.values();
            rs.videoSize.set(all[(rs.videoSize.get().ordinal() + 1) % all.length]);
            this.openExport();
         });
         if (rs.exportAudio() && OtherSound.in(s.rec)) {
            double loud = rs.otherVolume.get();
            m.choice("Other apps' sound", loud > 0.0 ? Math.round(loud) + "%" : "Off", () -> {
               if (loud > 0.0) {
                  this.otherVolume = loud;
               }

               rs.otherVolume.set(loud > 0.0 ? 0.0 : this.otherVolume);
               this.openExport();
            });
         }

         if (SaveDialog.possible()) {
            m.choice("Save as", Paint.get().fit(this.saveTo == null ? "Videos folder" : this.saveTo.getName(), 140.0F, 12.5F, 1), () -> this.chooseFile(s, rs)).icon = "folder-open";
         }

         m.choice("Packs and shaders", Paint.get().fit(s.look().line(), 140.0F, 12.5F, 1), () -> this.openLook(true)).icon = "chevron-right";
         m.button("Cancel", 1, () -> this.modal = null);
         m.button("Export", 0, () -> this.post(() -> {
            ReplaySession now = this.session();
            if (this.modal == m && now != null && this.saving == null) {
               m.error = now.startExport(from, to, this.saveTo);
               if (m.error == null) {
                  this.modal = null;
                  this.saveTo = null;
               }
            }
         }));
         m.onCancel = () -> this.modal = null;
         this.modal = this.exportModal = m;
      }
   }

   private void chooseFile(ReplaySession s, RecordingSettings rs) {
      if (this.saving == null) {
         File dir = new File(rs.saveAsFolder.get());
         boolean known = dir.isAbsolute() && dir.isDirectory();
         if (!known) {
            dir = RecordingStore.videos();
            dir.mkdirs();
         }

         this.saving = SaveDialog.open("Save the video as", this.saveTo != null ? this.saveTo : s.suggestedVideo(dir), "MP4 video", "mp4");
      }
   }

   private void takeFile() {
      if (this.saving != null && this.saving.closed()) {
         File chosen = this.saving.chosen();
         this.saving = null;
         if (chosen != null) {
            this.saveTo = VideoFiles.named(chosen);
            AetherisCore.get().modules.recording.saveAsFolder.set(this.saveTo.getParent());
         }

         if (this.modal != null && this.modal == this.exportModal) {
            this.openExport();
         }
      }
   }

   private void openBlurLook(RecordingSettings rs) {
      this.post(() -> {
         ReplaySession s = this.session();
         if (this.blurLook == null && s.export() == null) {
            this.modal = null;
            this.blurLook = new BlurLook(s, rs, () -> {
               this.blurLook = null;
               this.openExport();
            });
         }
      });
   }

   @Override
   public void m_47002234() {
      super.m_47002234();
      if (this.view != null) {
         this.view.release();
      }

      if (this.blurLook != null) {
         this.blurLook.release();
         this.blurLook = null;
      }
   }

   private static String sizeLabel(RecordingSettings.VideoSize choice, int[] size) {
      return choice + " (" + size[0] + " x " + size[1] + ")";
   }

   private static String fpsLabel(RecordingSettings rs) {
      return rs.outputFps() + " FPS";
   }

   private static String blurLabel(RecordingSettings rs) {
      int n = rs.exportSamples();
      if (rs.advanced.get()) {
         return n > 1 ? rs.blurMode.get() + " (" + n + "x)" : "Off";
      } else {
         boolean blend = n > 1 && rs.exportBlur().length() == 1.0;
         return blend ? rs.blur.get() + " (" + n * rs.outputFps() + " FPS blend)" : rs.blur.get().toString();
      }
   }

   private void exportPaused() {
      ReplaySession s = this.session();
      ExportJob job = s == null ? null : s.export();
      if (job != null) {
         job.pause(true);
         MenuKit.Modal m = new MenuKit.Modal("Exporting");
         m.message = progressText(job);
         m.button("Stop export", 3, () -> this.post(() -> {
            ReplaySession ss = this.session();
            if (ss != null && ss.export() != null) {
               ss.cancelExport();
            }

            this.modal = null;
         }));
         m.button("Continue", 0, () -> {
            job.pause(false);
            this.modal = null;
         });
         m.onCancel = () -> {
            job.pause(false);
            this.modal = null;
         };
         this.modal = m;
      }
   }

   private static String progressText(ExportJob job) {
      String figures = job.figures();
      return String.format(
         "%d%% (%d of %d frames). %sThe video continues when you go back.",
         (int)(job.progress() * 100.0F),
         job.frames(),
         job.total(),
         figures.isEmpty() ? "" : figures + ". "
      );
   }

   @Override
   protected void render(int mouseX, int mouseY, float partialTicks) {
      ReplaySession s = this.session();
      if (s != null) {
         this.drawRecordedScreen(s, partialTicks);
         this.takeFile();
         this.watchExport(s);
         this.afterExport.frame(System.nanoTime(), this.finishing(s), Keyboard.isKeyDown(1));
         if (this.blurLook != null) {
            this.blurLook.frame(mouseX, mouseY, this.uiScale);
         } else {
            ExportJob job = s.export();
            if (job == null || !job.capturing() || this.modal != null) {
               long now = System.nanoTime();
               float dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
               this.lastNanos = now;
               if (mouseX != this.lastMx || mouseY != this.lastMy) {
                  this.lastMx = mouseX;
                  this.lastMy = mouseY;
                  this.lastMove = now;
               }

               this.jumpWhenRested(now);
               boolean exporting = job != null;
               boolean idle = s.playing() && !this.scrubbing && this.view == null && now - this.lastMove > 2500000000L && mouseY < this.f_07021018 - 110;
               float want = !this.uiHidden && !exporting && !idle ? 1.0F : 0.0F;
               this.shown = Widgets.approach(this.shown, want, dt, 10.0F);
               GlStateManager.disableDepth();
               Paint p = Paint.get();
               p.begin(this.uiScale);
               this.ctx.p = p;
               this.ctx.dt = dt;
               this.ctx.now = now;
               this.ctx.mouseX = this.modal != null ? -10000 : mouseX;
               this.ctx.mouseY = this.modal != null ? -10000 : mouseY;
               if (this.shown > 0.01F) {
                  this.drawControls(p, s, now);
                  if (this.view != null) {
                     float a = p.getAlpha();
                     p.setAlpha(a * this.shown);
                     this.view.draw(this.ctx, this.f_05230747, this.f_07021018 - 84);
                     p.setAlpha(a);
                  }
               }

               if (this.finishing(s) && this.modal == null) {
                  ExportJob last = s.lastExport();
                  ExportPanel.draw(p, this.f_78495264.f_31800787 / this.uiScale, this.f_78495264.f_74192110 / this.uiScale, last.progress(), last.line());
               }

               String status = this.status(p, s);
               if (status != null) {
                  float w = p.width(status, 12.5F, 1) + 28.0F;
                  p.round((this.f_05230747 - w) / 2.0F, 18.0F, w, 30.0F, 15.0F, -804253160);
                  p.textCentre(status, this.f_05230747 / 2.0F, 33.0F, 12.5F, 1, s.error() != null ? -1019528 : -1512463);
               }

               if (this.modal != null) {
                  if (job != null && this.modal.title.equals("Exporting")) {
                     this.modal.message = progressText(job);
                  }

                  this.ctx.mouseX = mouseX;
                  this.ctx.mouseY = mouseY;
                  this.modal.draw(this.ctx, this.f_05230747, this.f_07021018);
               }

               p.flush();
               Draw.endOverlay();
               GlStateManager.enableDepth();
            }
         }
      }
   }

   public boolean free() {
      return this.modal == null && this.blurLook == null;
   }

   private boolean finishing(ReplaySession s) {
      ExportJob last = s.lastExport();
      return last != null && last != this.closedPanel && last.state() == ExportJob.State.FINISHING && last.panel();
   }

   private void watchExport(ReplaySession s) {
      ExportJob job = s.export();
      if (job == null && this.exporting != null && this.exporting.state() != ExportJob.State.CANCELLED) {
         this.afterExport.ended(Keyboard.isKeyDown(1));
      }

      this.exporting = job;
   }

   private String status(Paint p, ReplaySession s) {
      if (s.error() != null) {
         return s.error();
      } else {
         ExportJob job = s.lastExport();
         boolean panel = job != null && job != this.closedPanel && job.panel();
         if (s.catchingUp() && !panel) {
            return "Loading the recording...";
         } else {
            Shaders.Notice off = Shaders.notice;
            if (off != null) {
               Shaders.notice = null;
               this.told = off.text();
               this.toldAt = System.nanoTime();
            }

            String end = s.takeNotice();
            if (end != null) {
               this.told = end;
               this.toldAt = System.nanoTime();
            }

            if (this.told != null && System.nanoTime() - this.toldAt < 10000000000L) {
               return this.told;
            } else if (s.packNotice() == null || panel && !s.packsReady()) {
               String failure = Shaders.failure();
               if (failure != null) {
                  return failure;
               } else if (job == null) {
                  return null;
               } else {
                  switch (job.state()) {
                     case FINISHING:
                        return panel ? null : "Finishing the video...";
                     case DONE:
                        String how = " " + job.result();
                        return p.fit("Saved " + job.out.getName(), this.f_05230747 - 60 - p.width(how, 12.5F, 1), 12.5F, 1) + how;
                     case FAILED:
                        return "Export failed: " + job.error();
                     default:
                        return null;
                  }
               }
            } else {
               return s.packNotice();
            }
         }
      }
   }

   private void drawControls(Paint p, ReplaySession s, long now) {
      float a = p.getAlpha();
      p.setAlpha(a * this.shown);
      float h = 96.0F;
      p.gradient(0.0F, this.f_07021018 - h - 40.0F, this.f_05230747, h + 40.0F, 0, 0, -805306368, -805306368);
      long dur = Math.max(1L, s.duration());
      long pos = this.scrubbing ? this.scrubPos : s.position();
      this.barX = 24.0F;
      this.barW = this.f_05230747 - 48;
      this.barY = this.f_07021018 - 62;
      boolean overBar = this.ctx.mouseY >= this.barY - 10.0F
         && this.ctx.mouseY <= this.barY + 14.0F
         && this.ctx.mouseX >= this.barX
         && this.ctx.mouseX <= this.barX + this.barW;
      float th = !overBar && !this.scrubbing ? 4.0F : 6.0F;
      p.round(this.barX, this.barY - th / 2.0F, this.barW, th, th / 2.0F, 1090519039);
      if (this.inPoint >= 0L || this.outPoint >= 0L) {
         float x0 = this.barX + this.barW * ((float)Math.max(0L, this.inPoint) / (float)dur);
         float x1 = this.barX + this.barW * ((float)(this.outPoint >= 0L ? this.outPoint : dur) / (float)dur);
         p.rect(x0, this.barY - th / 2.0F - 3.0F, x1 - x0, th + 6.0F, 862748159);
         p.rect(x0 - 1.0F, this.barY - 9.0F, 2.0F, 18.0F, -8285953);
         p.rect(x1 - 1.0F, this.barY - 9.0F, 2.0F, 18.0F, -8285953);
      }

      float px = this.barX + this.barW * Math.min(1.0F, (float)pos / (float)dur);
      p.round(this.barX, this.barY - th / 2.0F, px - this.barX, th, th / 2.0F, -9667073);

      for (long b : s.bookmarks()) {
         float bx = this.barX + this.barW * ((float)b / (float)dur);
         p.rect(bx - 1.0F, this.barY - 7.0F, 2.0F, 4.0F, -11930);
      }

      p.circle(px, this.barY, !overBar && !this.scrubbing ? 5.0F : 7.0F, -1);
      if (overBar && !this.scrubbing) {
         long at = (long)((this.ctx.mouseX - this.barX) / this.barW * (float)dur);
         String t = RecordingIndicator.format(at / 1000000L);
         float tw = p.width(t, 11.5F, 1) + 14.0F;
         float tx = Math.max(4.0F, Math.min(this.f_05230747 - tw - 4.0F, this.ctx.mouseX - tw / 2.0F));
         p.round(tx, this.barY - 34.0F, tw, 20.0F, 6.0F, -535817704);
         p.textCentre(t, tx + tw / 2.0F, this.barY - 24.0F, 11.5F, 1, -1512463);
      }

      float rowY = this.f_07021018 - 44;
      this.play.icon = s.playing() ? "pause" : "play";
      this.play.at(16.0F, rowY, 36.0F, 34.0F);
      String time = RecordingIndicator.format(pos / 1000000L) + " / " + RecordingIndicator.format(dur / 1000000L);
      p.text(time, 60.0F, rowY + 17.0F, 12.5F, 1, -1512463);
      float x = this.f_05230747 - 16;
      float var32;
      this.closeBtn.at(var32 = x - 36.0F, rowY, 36.0F, 34.0F);
      float w = this.exportBtn.natural(p);
      this.exportBtn.at(x = var32 - (w + 8.0F), rowY, w, 34.0F);
      this.exportBtn.enabled = s.export() == null;
      this.lookBtn.label = this.f_05230747 >= 900 ? "Packs and shaders" : "";
      this.lookBtn.tip = this.lookBtn.label.isEmpty() ? "Packs and shaders (P)" : "Other resource packs and shaders for this recording (P)";
      w = this.lookBtn.natural(p);
      float var34;
      this.lookBtn.at(var34 = x - (w + 4.0F), rowY, w, 34.0F);
      this.viewBtn.label = this.f_05230747 >= 900 ? "View" : "";
      this.viewBtn.tip = "Camera, time of day, weather, HUD (V)";
      w = this.viewBtn.natural(p);
      this.viewBtn.at(x = var34 - (w + 4.0F), rowY, w, 34.0F);
      w = this.outBtn.natural(p);
      float var36;
      this.outBtn.at(var36 = x - (w + 4.0F), rowY, w, 34.0F);
      w = this.inBtn.natural(p);
      this.inBtn.at(x = var36 - (w + 4.0F), rowY, w, 34.0F);
      w = this.speedBtn.natural(p);
      float var38;
      this.speedBtn.at(var38 = x - (w + 4.0F), rowY, w, 34.0F);
      String name = !s.rec.address.isEmpty()
         ? Servers.title(s.rec.name, s.rec.address, this.f_78495264.f_58088711.f_39380965)
         : (s.rec.singleplayer ? s.rec.name + "  ·  Singleplayer" : s.rec.name);
      float nx = 60.0F + p.width(time, 12.5F, 1) + 24.0F;
      float room = this.speedBtn.x - 24.0F - nx;
      if (room > 60.0F) {
         p.text(p.fit(name, room, 12.5F, 0), nx, rowY + 17.0F, 12.5F, 0, -6511694);
      }

      for (MenuKit.Btn b : this.buttons) {
         b.draw(this.ctx);
      }

      for (MenuKit.Btn b : this.buttons) {
         if (b.tip != null && b.contains(this.ctx.mouseX, this.ctx.mouseY)) {
            float tw = p.width(b.tip, 11.5F, 0) + 16.0F;
            float tx = Math.max(4.0F, Math.min(this.f_05230747 - tw - 4.0F, b.x + b.w / 2.0F - tw / 2.0F));
            p.round(tx, b.y - 30.0F, tw, 22.0F, 6.0F, -535817704);
            p.textCentre(b.tip, tx + tw / 2.0F, b.y - 19.0F, 11.5F, 0, -1512463);
         }
      }

      p.setAlpha(a);
   }

   private void drawRecordedScreen(ReplaySession s, float pt) {
      if (!s.menusShown()) {
         this.embedded = null;
         this.embeddedKind = -1;
      } else {
         int kind = s.recordedScreen();
         float k = this.uiScale / this.hudFactor;
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0F / k, 1.0F / k, 1.0F);
         s.window().lay(this.f_78495264, () -> {
            ContainerScale.projectGame(this.f_78495264);

            try {
               this.drawRecordedScreen(s, kind, pt);
            } catch (RuntimeException var5x) {
               this.embedded = null;
               this.embeddedKind = -1;
            }
         });
         ContainerScale.projectGame(this.f_78495264);
         GlStateManager.popMatrix();
         C_14999373.m_94129982();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableBlend();
         if (kind >= 1 && kind <= 4 && s.view().pointer.get()) {
            GlStateManager.disableDepth();
            Paint p = Paint.get();
            p.begin(this.uiScale);
            double[] at = s.pointer();
            p.pointer((float)(at[0] / this.uiScale), (float)(at[1] / this.uiScale), (float)(at[2] / this.uiScale));
            p.flush();
            GlStateManager.enableDepth();
         }
      }
   }

   private void drawRecordedScreen(ReplaySession s, int kind, float pt) {
      ScaledResolution res = new ScaledResolution(this.f_78495264);
      int sw = res.m_39119333();
      int sh = res.m_16103615();
      int px = s.recordedMouseX() + (this.f_78495264.f_31800787 - s.window().width()) / 2;
      int py = s.recordedMouseY() + (this.f_78495264.f_74192110 - s.window().height()) / 2;
      switch (kind) {
         case 1:
            C_29058632.m_57734177(2, sh - 14, sw - 2, sh - 2, Integer.MIN_VALUE);
            this.f_78495264.f_21497584.m_27673420(s.chatText(), 4, sh - 12, 14737632);
            break;
         case 2:
         case 3:
         case 4:
            C_85740840 g = this.embeddedFor(s, kind, sw, sh);
            double scale = ContainerScale.of(g);
            if (g != null && scale != 0.0) {
               ContainerScale.project(this.f_78495264, scale);
               g.m_93956703(ContainerScale.pointerX(px, scale), ContainerScale.pointerY(this.f_78495264, py, scale), pt);
            } else if (g != null) {
               g.m_93956703(px * sw / this.f_78495264.f_31800787, sh - py * sh / this.f_78495264.f_74192110 - 1, pt);
            }
            break;
         default:
            this.embedded = null;
            this.embeddedKind = -1;
      }
   }

   private boolean fits(C_85740840 g, int sw, int sh) {
      double scale = ContainerScale.of(g);
      return g.f_05230747 == (scale == 0.0 ? sw : ContainerScale.width(this.f_78495264, scale))
         && g.f_07021018 == (scale == 0.0 ? sh : ContainerScale.height(this.f_78495264, scale));
   }

   private C_85740840 embeddedFor(ReplaySession s, int kind, int sw, int sh) {
      if (kind == 3) {
         C_85740840 c = s.containerScreen();
         if (c != null && !this.fits(c, sw, sh)) {
            c.m_55923303(this.f_78495264, sw, sh);
         }

         return c;
      } else if (this.f_78495264.f_28396371 == null) {
         return null;
      } else {
         if (this.embedded == null || this.embeddedKind != kind || !this.fits(this.embedded, sw, sh)) {
            C_85740840 g;
            if (kind == 4) {
               g = new C_72377497();
            } else if (this.f_78495264.f_17639899 != null && this.f_78495264.f_17639899.m_87073809()) {
               g = new C_70699216(this.f_78495264.f_28396371);
            } else {
               g = new C_85589673(this.f_78495264.f_28396371);
            }

            g.m_55923303(this.f_78495264, sw, sh);
            this.embedded = g;
            this.embeddedKind = kind;
         }

         return this.embedded;
      }
   }

   @Override
   protected void m_23755539(int mx, int my, int button) {
      this.lastMove = System.nanoTime();
      if (this.blurLook != null) {
         this.blurLook.mouseDown(mx, my, button);
      } else if (this.modal != null) {
         this.modal.mouseDown(Paint.get(), mx, my, button);
      } else {
         ReplaySession s = this.session();
         if (s != null && s.export() == null) {
            if (this.shown < 0.5F) {
               this.shown = 1.0F;
            } else if (this.view != null && this.view.contains(mx, my)) {
               this.view.mouseDown(mx, my, button);
            } else {
               if (this.view != null) {
                  this.view.release();
               }

               for (MenuKit.Btn b : this.buttons) {
                  if (b.click(mx, my, button)) {
                     return;
                  }
               }

               if (button == 0 && my >= this.barY - 12.0F && my <= this.barY + 14.0F && mx >= this.barX - 4.0F && mx <= this.barX + this.barW + 4.0F) {
                  this.scrubbing = true;
                  this.scrubFrom = s.position();
                  this.resumeAfterScrub = s.playing();
                  if (this.resumeAfterScrub) {
                     this.post(() -> this.session().setPlaying(false));
                  }

                  this.scrub(mx);
               } else if (button == 0 && my < this.f_07021018 - 110) {
                  this.togglePlay();
               }
            }
         }
      }
   }

   private void scrub(int mx) {
      ReplaySession s = this.session();
      if (s != null && s.export() == null && this.modal == null) {
         float f = Math.max(0.0F, Math.min(1.0F, (mx - this.barX) / Math.max(1.0F, this.barW)));
         this.scrubPos = (long)(f * (float)s.duration());
         this.scrubSince = System.nanoTime();
         this.jumpWaits = true;
         if (this.scrubPos >= this.scrubFrom) {
            this.jump();
         }
      }
   }

   private void jump() {
      ReplaySession s = this.session();
      if (this.jumpWaits && s != null && s.export() == null && this.modal == null) {
         this.scrubFrom = this.scrubPos;
         this.seek(this.scrubPos);
      }

      this.jumpWaits = false;
   }

   private void jumpWhenRested(long now) {
      if (this.jumpWaits && now - this.scrubSince >= 150000000L) {
         this.jump();
      }
   }

   @Override
   protected void m_52921597(int mx, int my, int button, long held) {
      this.lastMove = System.nanoTime();
      if (this.blurLook != null) {
         this.blurLook.mouseDrag(mx, my);
      } else if (this.scrubbing) {
         this.scrub(mx);
      } else if (this.view != null) {
         this.view.mouseDrag(mx, my);
      }
   }

   @Override
   protected void m_47537840(int mx, int my, int button) {
      if (this.blurLook != null) {
         this.blurLook.mouseUp();
      } else if (this.scrubbing) {
         this.scrubbing = false;
         this.jump();
         if (this.resumeAfterScrub) {
            this.post(() -> this.session().setPlaying(true));
         }
      } else if (this.view != null) {
         this.view.mouseUp();
      }
   }

   @Override
   public void m_81260096() {
      if (Keyboard.getEventKey() == 1 && !Keyboard.getEventKeyState()) {
         this.afterExport.released();
      }

      super.m_81260096();
   }

   private void escape(ReplaySession s) {
      switch (this.afterExport.pressed(System.nanoTime())) {
         case CLOSE_REPLAY:
            this.exit();
            break;
         case CLOSE_PANEL:
            this.closedPanel = s.lastExport();
      }
   }

   @Override
   protected void m_29116903(char ch, int key) {
      this.lastMove = System.nanoTime();
      if (this.blurLook != null) {
         this.blurLook.key(key);
      } else {
         ReplaySession s = this.session();
         if (s != null) {
            this.watchExport(s);
         }

         if (this.modal != null) {
            this.modal.keyTyped(ch, key);
         } else if (s != null) {
            if (s.export() != null) {
               if (key == 1) {
                  this.exportPaused();
               }
            } else if (this.view == null || !this.view.keyTyped(ch, key) && key != 1) {
               boolean shift = Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
               long step = shift ? 1000000000L : 5000000000L;
               switch (key) {
                  case 1:
                     this.escape(s);
                     break;
                  case 18:
                     this.openExport();
                     break;
                  case 23:
                     this.setIn(s.position());
                     break;
                  case 24:
                     this.setOut(s.position());
                     break;
                  case 25:
                     this.openLook(false);
                     break;
                  case 35:
                     this.uiHidden = !this.uiHidden;
                     break;
                  case 36:
                  case 203:
                     this.seek(Math.max(0L, s.position() - step));
                     break;
                  case 37:
                  case 57:
                     this.togglePlay();
                     break;
                  case 38:
                  case 205:
                     this.seek(Math.min(s.duration(), s.position() + step));
                     break;
                  case 47:
                     this.toggleView();
                     break;
                  case 51:
                     this.post(() -> {
                        ReplaySession ss = this.session();
                        ss.setPlaying(false);
                        ss.seek(ss.frameStep(ss.position(), -1));
                     });
                     break;
                  case 52:
                     this.post(() -> {
                        ReplaySession ss = this.session();
                        ss.setPlaying(false);
                        ss.seek(ss.frameStep(ss.position(), 1));
                     });
                     break;
                  case 199:
                     this.seek(0L);
                     break;
                  case 207:
                     this.seek(s.duration());
               }
            } else {
               if (key == 1 && !this.uiHidden) {
                  this.toggleView();
               }
            }
         }
      }
   }

   @Override
   protected void onWheel(int mx, int my, int delta) {
      if (this.blurLook != null) {
         this.blurLook.wheel(mx, my, delta);
      } else if (this.view != null && this.modal == null) {
         this.view.wheel(mx, my, delta);
      }
   }

   @Override
   public void m_29921564() {
      super.m_29921564();
      if (Mouse.getEventDX() != 0 || Mouse.getEventDY() != 0) {
         this.lastMove = System.nanoTime();
      }
   }

   @Override
   protected boolean showsMark() {
      return false;
   }

   public boolean testChoice(String label) {
      if (this.modal != null && label != null) {
         int i = this.modal.choiceLabels.indexOf(label);
         if (i >= 0 && this.modal.choices.get(i).enabled) {
            this.modal.choices.get(i).action.run();
            return true;
         } else {
            return false;
         }
      } else {
         return this.modal != null;
      }
   }

   public void testExport() {
      this.openExport();
   }

   public boolean testDialogFits(int rows) {
      return this.modal != null && this.modal.choices.size() == rows && this.modal.y >= 0.0F;
   }

   public void testChoiceClose() {
      this.modal = null;
   }

   public BlurPreview testBlur() {
      return this.blurLook == null ? null : this.blurLook.preview();
   }

   public boolean testView(String label) {
      return this.view != null && this.view.testRow(label);
   }

   public boolean testFinishing() {
      ReplaySession s = this.session();
      return s != null && this.modal == null && this.finishing(s);
   }

   public void testKey(int key) {
      this.m_29116903('\u0000', key);
   }
}
