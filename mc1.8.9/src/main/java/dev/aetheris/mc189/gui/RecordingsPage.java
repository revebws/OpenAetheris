package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.replay.ExportSize;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.RecordingIndicator;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingSizes;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.replay.StartRequest;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;

final class RecordingsPage {
   private static final RecordingSizes SIZES = new RecordingSizes(count -> {
      Thread t = new Thread(count, "Aetheris recording sizes");
      t.setDaemon(true);
      t.start();
   });
   private final AetherisScreen screen;
   private final Runnable rebuild;
   private String status = "";
   private int statusColour = -6511694;
   private volatile Recording opening;
   private volatile double openProgress;
   private List<Recording> cached;
   private int seenFinished;

   RecordingsPage(AetherisScreen screen, Runnable rebuild) {
      this.screen = screen;
      this.rebuild = rebuild;
   }

   private static String bufferStatus(RecordingSettings rs) {
      String notice = Recorder.saveNotice();
      if (notice != null) {
         return notice + ".";
      } else {
         long ms = Recorder.bufferMillis();
         if (ms < 0L) {
            return "The buffer runs while you are in a world" + (rs.singleplayer.get() ? "." : " on a server.");
         } else {
            String key = rs.bufferKey.get() == 0
               ? "Set a save key to save them in game."
               : "Press " + Widgets.Key.keyName(rs.bufferKey.get()) + " to save them.";
            return "Holding the last " + RecordingIndicator.format(ms) + ". " + key;
         }
      }
   }

   void build(List<Widgets.Widget> rows, AetherisScreen.Page page) {
      AetherisCore core = AetherisClient.core();
      if (core != null) {
         RecordingSettings rs = core.modules.recording;
         if (page == AetherisScreen.Page.CAPTURE) {
            for (Setting<?> s : rs.getSettings()) {
               if (s.getSection().equals("Recording")) {
                  rows.add(Widgets.resettable(s));
               }
            }

            rows.add(new Widgets.Header("Replay buffer"));

            for (Setting<?> sx : rs.getSettings()) {
               if (sx.getSection().equals("Replay buffer")) {
                  rows.add(Widgets.resettable(sx));
               }
            }

            Widgets.Note status = new Widgets.Note(() -> bufferStatus(rs));
            status.visible = rs.buffer::get;
            rows.add(status);
            Widgets.Button save = new Widgets.Button(
               "Save the replay buffer", "Saves the kept seconds now, as the key does.", "Save", "download", false, () -> {
                  Recorder.requestSave();
                  this.say("Saving the replay buffer.", -6511694);
               }
            );
            save.visible = () -> Recorder.bufferMillis() >= 0L;
            rows.add(save);
         } else if (page == AetherisScreen.Page.EXPORT) {
            for (Setting<?> sxx : rs.getSettings()) {
               if (sxx.getSection().equals("Export")) {
                  rows.add(Widgets.resettable(sxx));
               }
            }

            Widgets.Note renders = new Widgets.Note(() -> rs.blurCost() + " Export in a replay has a preview of the blur under Blur look.");
            renders.visible = rs::blursVideos;
            rows.add(renders);
            rows.add(
               new Widgets.Note(
                  () -> {
                     int[] size = ExportSize.of(rs);
                     return "A video exported now is "
                        + size[0]
                        + " x "
                        + size[1]
                        + ". The export goes on at that size when you make the game's window smaller, and with DirectX 11 also while it is minimised.";
                  }
               )
            );
            rows.add(new Widgets.Note(() -> "Packs and shaders in the replay's bar shows a recording, and its videos, with other resource packs and shaders."));
            rows.add(
               new Widgets.Button(
                  "Open videos folder", "Exported videos are saved here.", "Open folder", "folder-open", false, () -> this.open(RecordingStore.videos())
               )
            );
         } else {
            Minecraft mc = Minecraft.m_20213497();
            if (mc.f_26407825 != null && !Replay.active()) {
               boolean on = Recorder.isRecording();
               rows.add(
                  new Widgets.Button(
                     on ? "Stop recording" : "Record this session",
                     on
                        ? "Recording for " + RecordingIndicator.format(Math.max(0L, Recorder.recordedMillis())) + "."
                        : "Records from now until you stop or leave.",
                     on ? "Stop" : "Record",
                     on ? "square" : "circle-dot",
                     !on,
                     () -> {
                        Recorder.requestToggle();
                        this.say(on ? "Recording stopped." : "Recording started.", -6511694);
                        this.rebuild.run();
                     }
                  )
               );
            }

            if (Recorder.lastError() != null) {
               rows.add(new RecordingsPage.Note(() -> Recorder.lastError(), -1019528));
            }

            if (!this.status.isEmpty()) {
               String shown = this.status;
               int colour = this.statusColour;
               rows.add(new RecordingsPage.Note(() -> shown, colour));
            }

            this.seenFinished = Recorder.finished();
            this.cached = RecordingStore.list();
            List<Recording> list = this.cached;
            SIZES.count(list);
            Widgets.Note full = new Widgets.Note(
               () -> "Starred recordings take " + size(SIZES.starred(list)) + ", more than the storage limit. They are never removed."
            );
            full.visible = () -> SIZES.starred(list) >= rs.storage.getInt() * 1073741824L;
            rows.add(full);
            rows.add(new Widgets.Header("Recordings"));
            if (this.cached.isEmpty()) {
               rows.add(new Widgets.Note(() -> none(rs)));
            }

            if (mc.f_26407825 != null && !Replay.active() && !this.cached.isEmpty()) {
               rows.add(new Widgets.Note(() -> "Leave the world to watch a recording."));
            }

            for (Recording r : this.cached) {
               rows.add(new RecordingsPage.RecordingRow(r));
            }

            rows.add(new Widgets.Header("Files"));
            rows.add(
               new Widgets.Button("Open recordings folder", "", "Open folder", "folder-open", false, () -> this.open(RecordingStore.root()))
                  .describe(() -> used(list, rs.storage.getInt()))
            );
         }
      }
   }

   private static String used(List<Recording> list, int limit) {
      if (!SIZES.counted()) {
         return "Counting what is used of " + limit + " GB.";
      } else {
         long starred = SIZES.starred(list);
         return size(SIZES.used(list)) + " used of " + limit + " GB" + (starred > 0L ? ", and " + size(starred) + " starred." : ".");
      }
   }

   static String none(RecordingSettings rs) {
      return rs.mode.get() == RecordingSettings.Mode.OFF
         ? "Recording is off. Turn it on under Recording."
         : (
            rs.mode.get() == RecordingSettings.Mode.MANUAL
               ? "No recordings yet. Press " + Widgets.Key.keyName(rs.key.get()) + " in game to start one."
               : "No recordings yet. The next session you join is recorded."
         );
   }

   String subtitle(AetherisScreen.Page page) {
      if (page == AetherisScreen.Page.CAPTURE) {
         return "What is recorded, and how much is kept.";
      } else if (page == AetherisScreen.Page.EXPORT) {
         return "The video files made from recordings.";
      } else {
         List<Recording> list = this.cached != null ? this.cached : RecordingStore.list();
         return list.size() + (list.size() == 1 ? " recording" : " recordings");
      }
   }

   void tick() {
      if (this.cached != null && this.opening == null && this.seenFinished != Recorder.finished() && this.screen.getPage() == AetherisScreen.Page.RECORDINGS) {
         this.rebuild.run();
      }
   }

   private void say(String text, int colour) {
      this.status = text;
      this.statusColour = colour;
   }

   private void open(File dir) {
      MenuKit.openFolder(dir, () -> {
         this.say("Could not open " + dir.getName() + ".", -1019528);
         this.rebuild.run();
      });
   }

   boolean opening() {
      return this.opening != null;
   }

   void watch(StartRequest asked) {
      Recording r = asked.find(RecordingStore.root());
      if (r == null) {
         this.say("The recording " + asked.folder + " is not there any more.", -1019528);
         this.rebuild.run();
      } else {
         this.watch(r, asked);
      }
   }

   void watch(Recording r) {
      this.watch(r, null);
   }

   private void watch(Recording r, StartRequest asked) {
      Minecraft mc = Minecraft.m_20213497();
      if (this.opening == null && mc.f_26407825 == null && !Replay.active()) {
         this.opening = r;
         this.openProgress = 0.0;
         Replay.openAsync(r, p -> this.openProgress = p, () -> mc.f_70816363 == this.screen, err -> {
            this.opening = null;
            if (err != null) {
               if (mc.f_70816363 == this.screen) {
                  this.say(err, -1019528);
                  this.rebuild.run();
               }
            } else {
               ReplayScreen replay = new ReplayScreen(new AetherisScreen(null, AetherisScreen.Page.RECORDINGS));
               mc.m_52715402(replay);
               if (asked != null) {
                  replay.begin(asked.export);
               }
            }
         });
      }
   }

   private static String size(long bytes) {
      if (bytes >= 1000000000L) {
         return String.format("%.1f GB", bytes / 1.0E9);
      } else if (bytes >= 1000000L) {
         return String.format("%.0f MB", bytes / 1000000.0);
      } else {
         return bytes <= 0L ? "0 KB" : Math.max(1L, bytes / 1000L) + " KB";
      }
   }

   private static final class Note extends Widgets.Widget {
      private final Supplier<String> text;
      private final int colour;

      Note(Supplier<String> text, int colour) {
         this.text = text;
         this.colour = colour;
      }

      @Override
      public int height() {
         return 40;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         String t = this.text.get();
         p.text(p.fit(t == null ? "" : t, this.w - 32, 12.5F, 0), this.x + 16, this.y + 20, 12.5F, 0, this.colour);
      }
   }

   final class RecordingRow extends Widgets.Widget {
      private final Recording rec;
      private long confirmUntil;
      private float watchHover;
      private float starHover;
      private float binHover;

      RecordingRow(Recording rec) {
         this.rec = rec;
      }

      @Override
      public String label() {
         return this.name();
      }

      @Override
      public int height() {
         return 64;
      }

      private String name() {
         return Servers.name(this.rec.name, this.rec.address, Minecraft.m_20213497().f_58088711.f_39380965);
      }

      private float binX() {
         return this.x + this.w - 16 - 30;
      }

      private float starX() {
         return this.binX() - 6.0F - 30.0F;
      }

      private float watchX() {
         return this.starX() - 8.0F - 72.0F;
      }

      private boolean live() {
         return Recorder.isRecordingTo(this.rec.dir);
      }

      private boolean canWatch() {
         return !this.live() && RecordingsPage.this.opening == null && Minecraft.m_20213497().f_26407825 == null && !Replay.active();
      }

      int[] watchPoint() {
         return new int[]{Math.round(this.watchX() + 36.0F), this.y + this.height() / 2};
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         float cy = this.y + this.height() / 2.0F;
         boolean live = this.live();
         p.round(this.x + 14, cy - 18.0F, 36.0F, 36.0F, 9.0F, live ? Colors.alpha(-1019528, 0.18F) : -14670803);
         p.icon(live ? "circle-dot" : "film", this.x + 32, cy, 16.0F, live ? -1019528 : -6511694);
         float room = this.watchX() - (this.x + 62) - 12.0F;
         p.text(p.fit(this.name(), room, 13.5F, 1), this.x + 62, cy - 9.0F, 13.5F, 1, -1512463);
         StringBuilder sb = new StringBuilder(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(this.rec.started)));
         if (live) {
            sb.append("  ·  recording now");
         } else {
            sb.append("  ·  ").append(RecordingIndicator.format(this.rec.durationMs));
            long bytes = RecordingsPage.SIZES.of(this.rec);
            if (bytes >= 0L) {
               sb.append("  ·  ").append(RecordingsPage.size(bytes));
            }

            if (!this.rec.complete) {
               sb.append("  ·  cut short");
            }
         }

         p.text(p.fit(sb.toString(), room, 11.5F, 0), this.x + 62, cy + 10.0F, 11.5F, 0, -9209206);
         boolean loading = RecordingsPage.this.opening == this.rec;
         boolean enabled = this.canWatch();
         boolean overWatch = enabled && hovered && c.mouseX >= this.watchX() && c.mouseX < this.watchX() + 72.0F;
         this.watchHover = Widgets.approach(this.watchHover, overWatch ? 1.0F : 0.0F, c.dt, 18.0F);
         int fill = Colors.mix(-9667073, -8285953, this.watchHover);
         p.round(this.watchX(), cy - 15.0F, 72.0F, 30.0F, 9.0F, !enabled && !loading ? Colors.alpha(fill, 0.35F) : fill);
         if (loading) {
            p.round(this.watchX(), cy - 15.0F, 72.0F * (float)RecordingsPage.this.openProgress, 30.0F, 9.0F, 1090519039);
         }

         p.textCentre(
            loading ? (int)(RecordingsPage.this.openProgress * 100.0) + "%" : "Watch",
            this.watchX() + 36.0F,
            cy,
            12.5F,
            1,
            !enabled && !loading ? Colors.alpha(-1, 0.5F) : -1
         );
         boolean overStar = hovered && c.mouseX >= this.starX() && c.mouseX < this.starX() + 30.0F;
         this.starHover = Widgets.approach(this.starHover, overStar ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(this.starX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, Colors.alpha(-1, 0.06F * this.starHover));
         p.icon("star", this.starX() + 15.0F, cy, 14.0F, this.rec.starred ? -11930 : Colors.mix(-9209206, -1512463, this.starHover));
         boolean confirming = c.now < this.confirmUntil;
         boolean overBin = hovered && c.mouseX >= this.binX();
         this.binHover = Widgets.approach(this.binHover, overBin ? 1.0F : 0.0F, c.dt, 18.0F);
         int bg = confirming ? Colors.alpha(-1019528, 0.2F) : Colors.alpha(-1, 0.06F * this.binHover);
         p.round(this.binX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, bg);
         p.icon("trash", this.binX() + 15.0F, cy, 14.0F, confirming ? -1019528 : Colors.mix(-9209206, -1512463, this.binHover));
         if (confirming) {
            p.textRight("Click again to delete", this.binX() + 30.0F, cy + 24.0F, 10.5F, 0, -1019528);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else if (mx >= this.binX()) {
            if (this.live()) {
               return true;
            } else {
               long now = System.nanoTime();
               if (now < this.confirmUntil) {
                  this.confirmUntil = 0L;
                  if (RecordingStore.delete(this.rec)) {
                     RecordingsPage.this.say("Deleted " + this.name() + ".", -6511694);
                  } else {
                     RecordingsPage.this.say("Could not delete " + this.name() + ".", -1019528);
                  }

                  RecordingsPage.this.rebuild.run();
               } else {
                  this.confirmUntil = now + 3000000000L;
               }

               return true;
            }
         } else if (mx >= this.starX() && mx < this.starX() + 30.0F) {
            if (!RecordingStore.setStarred(this.rec, !this.rec.starred)) {
               RecordingsPage.this.say("Could not change " + this.name() + ".", -1019528);
               RecordingsPage.this.rebuild.run();
            }

            return true;
         } else if (mx >= this.watchX() && mx < this.watchX() + 72.0F) {
            if (this.canWatch()) {
               RecordingsPage.this.watch(this.rec);
            }

            return true;
         } else {
            return false;
         }
      }

      @Override
      void activate() {
         if (this.canWatch()) {
            RecordingsPage.this.watch(this.rec);
         }
      }
   }
}
