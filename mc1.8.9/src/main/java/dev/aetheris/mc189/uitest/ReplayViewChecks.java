package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.gui.ScaledScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.replay.ViewChoice;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_14230742;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_70759607.C_20916865;

final class ReplayViewChecks {
   private static final String OTHER = "Watched_One";
   private static final String FIGURE = "shop_figure";
   private static final long SECOND = 1000000000L;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private final Set<File> before = new HashSet<>();
   private long deadline;
   private Recording rec;
   private volatile C_49202226 other;
   private volatile C_49202226 figure;
   private float yaw;
   private int guiScale;
   private int windowW;
   private int windowH;
   private long quietAt;
   private long menuAt;
   private long turnAt;
   private long goneAt;
   private boolean opened;
   private String openError;
   private BufferedImage plain;
   private BufferedImage noHud;
   private BufferedImage ownNoHand;
   private BufferedImage noHand;
   private BufferedImage theirs;
   private ExportJob job;
   private int jobRenders;
   private boolean jobTheirs;

   ReplayViewChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   void build() {
      this.record();
      this.open("View: the recording opens");
      this.seek(() -> this.quietAt);
      this.overTheWorld();
      this.panel();
      this.eyes();
      this.export();
      this.kept();
   }

   private void send(C_03562565<?> p) {
      this.mc.m_37046522().m_49852985().m_05763283(p);
   }

   private C_49202226 spawn(C_70668269 w, UUID id, String name, double x, double z, float yaw) {
      MinecraftServer server = this.mc.m_37046522();
      C_49202226 p = new C_49202226(server, w, new GameProfile(id, name), new C_14230742(w));
      p.m_03000503(x, this.mc.f_28396371.f_31030949, z, yaw, 0.0F);
      p.f_50412996 = yaw;
      this.send(new C_70759607(C_20916865.f_17390376, p));
      this.send(new C_18608044(p));
      this.send(new C_10010951(p, (byte)(yaw * 256.0F / 360.0F)));
      return p;
   }

   private void record() {
      this.step(
         () -> {
            this.mc.m_52715402(null);
            this.rs.mode.set(RecordingSettings.Mode.MANUAL);

            for (Recording r : RecordingStore.list()) {
               this.before.add(r.dir);
            }

            this.mc.f_28396371.f_29439708.f_13682807 = 0;
            C_88708284 own = new C_88708284(C_97448347.f_77207181);
            this.mc.f_28396371.f_29439708.m_33431716(0, own);
            this.mc.f_17639899.m_40375207(own, 36);
            this.yaw = this.mc.f_28396371.f_80130373 = 0.0F;
            this.mc.f_28396371.f_03549461 = 5.0F;
            double x = this.mc.f_28396371.f_78826675;
            double z = this.mc.f_28396371.f_97691941;
            MinecraftServer server = this.mc.m_37046522();
            server.m_78135006(
               () -> {
                  C_70668269 w = server.m_54705229(0);
                  this.other = this.spawn(w, UUID.randomUUID(), "Watched_One", x + 0.4, z + 4.0, 180.0F);
                  UUID r = UUID.randomUUID();
                  this.figure = this.spawn(
                     w, new UUID(r.getMostSignificantBits() & -61441L | 8192L, r.getLeastSignificantBits()), "shop_figure", x - 3.0, z + 5.0, 180.0F
                  );
                  this.send(new C_21829382(this.other.m_27036738(), 0, new C_88708284(C_97448347.f_77207181)));
                  this.send(new C_21829382(this.other.m_27036738(), 3, new C_88708284(C_97448347.f_58688586)));
               }
            );
            this.t.waitTicks(20);
         }
      );
      this.step(() -> {
         Recorder.requestToggle();
         this.t.waitTicks(20);
      });
      this.step(
         () -> {
            this.quietAt = Recorder.recordedMillis();
            this.t
               .check(
                  "View: a recording runs with another player in it",
                  Recorder.isRecording() && this.mc.f_26407825.m_99124674(this.other.m_27036738()) instanceof C_23527099,
                  String.valueOf(Recorder.lastError())
               );
            this.t.waitTicks(20);
         }
      );
      this.step(() -> {
         this.t.tickAction = () -> this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.menuAt = Recorder.recordedMillis();
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.t.tickAction = () -> this.mc.f_28396371.m_13107648();
         this.turnAt = Recorder.recordedMillis();
         this.t.waitTicks(5);
      });

      for (int i = 1; i <= 20; i++) {
         int n = i;
         this.step(() -> {
            C_49202226 p = this.other;
            p.m_03000503(p.f_78826675 + 0.1, p.f_31030949, p.f_97691941, 180.0F + n * 3.0F, n);
            this.send(new C_14614014(p));
            this.send(new C_10010951(p, (byte)(p.f_80130373 * 256.0F / 360.0F)));
            if (n % 8 == 0) {
               this.send(new C_44929569(p, 0));
            }

            this.mc.f_28396371.f_80130373 = this.yaw - n * 2.0F;
            this.t.waitTicks(1);
         });
      }

      this.step(() -> {
         this.send(new C_97598839(this.other.m_27036738(), this.figure.m_27036738()));
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.goneAt = Recorder.recordedMillis();
         this.t.waitTicks(20);
      });
      this.step(() -> {
         Recorder.requestToggle();
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitTicks(5);
      });
      this.step(() -> {
         if ((Recorder.isRecording() || Recorder.finishing()) && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(100L);
         } else {
            this.rec = RecordingStore.list().stream().filter(r -> !this.before.contains(r.dir)).findFirst().orElse(null);
            this.t.check("View: the recording is whole", this.rec != null && this.rec.complete, "");
            this.send(new C_70759607(C_20916865.f_38385708, this.other, this.figure));
            this.mc.f_28396371.f_29439708.m_33431716(0, null);
            this.mc.f_17639899.m_40375207(null, 36);
            this.t.tickAction = () -> {
               this.mc.f_26407825.m_99760164();
               this.mc.m_85741928(null);
               this.mc.m_52715402(new C_95462098());
            };
            this.t.waitTicks(20);
         }
      });
   }

   private void open(String name) {
      this.step(() -> {
         this.opened = false;
         this.openError = this.rec == null ? "no recording" : null;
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
            this.t.check(name, ready, "error " + this.openError);
         }
      });
   }

   private void seek(LongSupplier millis) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            s.post(() -> {
               s.setPlaying(false);
               s.seek(millis.getAsLong() * 1000000L);
            });
         }

         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitMillis(150L);
      });
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null && (s.catchingUp() || this.mc.f_26407825 == null) && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(100L);
         }
      });
   }

   private void after(String shot, Consumer<ReplaySession> what, Consumer<BufferedImage> to) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            s.post(() -> what.accept(s));
         }

         this.t.waitMillis(250L);
      });
      this.step(() -> this.t.postShotNamed("uitest-view-" + shot + ".png"));
      this.step(() -> {
         BufferedImage i = this.t.postShotOrRetry();
         if (i != null && Replay.session() != null) {
            to.accept(i);
         }
      });
   }

   private void key(int key) {
      this.step(() -> {
         if (this.mc.f_70816363 instanceof ReplayScreen) {
            ((ReplayScreen)this.mc.f_70816363).testKey(key);
         }

         this.t.waitMillis(100L);
      });
   }

   private static int differs(BufferedImage a, BufferedImage b, int x0, int y0, int x1, int y1) {
      if (a != null && b != null && a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight()) {
         int n = 0;
         int w = a.getWidth();
         int h = a.getHeight();

         for (int y = h * y0 / 100; y < h * y1 / 100; y++) {
            for (int x = w * x0 / 100; x < w * x1 / 100; x++) {
               int p = a.getRGB(x, y);
               int q = b.getRGB(x, y);
               if (Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) + Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) + Math.abs((p & 0xFF) - (q & 0xFF)) > 24) {
                  n++;
               }
            }
         }

         return n;
      } else {
         return -1;
      }
   }

   private static int elsewhere(BufferedImage with, BufferedImage without, BufferedImage with2, BufferedImage without2) {
      if (with != null && without != null && with2 != null && without2 != null) {
         int n = 0;

         for (int y = with.getHeight() / 4; y < with.getHeight(); y++) {
            for (int x = with.getWidth() / 2; x < with.getWidth(); x++) {
               if (with.getRGB(x, y) != without.getRGB(x, y) != (with2.getRGB(x, y) != without2.getRGB(x, y))) {
                  n++;
               }
            }
         }

         return n;
      } else {
         return -1;
      }
   }

   private static int light(BufferedImage a) {
      int c = a.getRGB(a.getWidth() * 90 / 100, a.getHeight() * 12 / 100);
      return (c >> 16 & 0xFF) + (c >> 8 & 0xFF) + (c & 0xFF);
   }

   private C_23527099 there() {
      C_42232651 e = this.mc.f_26407825 != null && this.other != null ? this.mc.f_26407825.m_99124674(this.other.m_27036738()) : null;
      return e instanceof C_23527099 ? (C_23527099)e : null;
   }

   private ReplaySession session() {
      return Replay.session();
   }

   private void overTheWorld() {
      this.key(35);
      this.after(
         "plain",
         s -> {},
         i -> {
            this.plain = i;
            this.t
               .check(
                  "View: untouched it is the recording",
                  this.session().view().asRecorded()
                     && this.session().viewLine().isEmpty()
                     && this.mc.m_67314413() == this.mc.f_28396371
                     && Features.AMBIENCE.time() < 0L,
                  this.session().viewLine()
               );
         }
      );
      this.after("no-hud", s -> s.view().hud.set(RecordingSettings.Hud.HIDDEN), i -> {
         this.noHud = i;
         int bar = differs(this.plain, i, 35, 90, 65, 100);
         int hand = differs(this.plain, i, 70, 40, 100, 100);
         this.t.check("View: without the HUD the hand stays", bar > 500 && hand == 0, bar + " points of the hotbar, " + hand + " of the hand");
      });
      this.after("no-hand", s -> s.view().hand.set(false), i -> {
         this.ownNoHand = i;
         int hand = differs(this.noHud, i, 50, 30, 100, 100);
         this.t.check("View: the hand goes too when it is switched off", hand > 2000, hand + " points");
      });
      this.after("no-names", s -> s.view().names.set(false), i -> {
         int name = differs(this.ownNoHand, i, 30, 20, 70, 50);
         this.t.check("View: the name tags go", name > 100 && !Minecraft.m_28306370(), name + " points");
      });
      this.after(
         "night",
         s -> {
            s.view().resetValues();
            s.view().time.set(18000.0);
         },
         i -> this.t
            .check(
               "View: night at noon",
               light(i) < light(this.plain) / 2 && Math.abs(this.mc.f_26407825.m_15038091(1.0F) - 0.5F) < 0.01F,
               String.format(Locale.ROOT, "%d, was %d, angle %.3f", light(i), light(this.plain), this.mc.f_26407825.m_15038091(1.0F))
            )
      );
      this.after("rain", s -> {
         s.view().resetValues();
         s.view().weather.set(ViewChoice.Weather.RAIN);
      }, i -> this.t.check("View: rain", this.mc.f_26407825.m_77661568(1.0F) == 1.0F && light(i) < light(this.plain), light(i) + ", was " + light(this.plain)));
      this.after("snow", s -> s.view().weather.set(ViewChoice.Weather.SNOW), i -> {});
      this.after("behind", s -> {
         s.view().resetValues();
         s.view().camera.set(ViewChoice.Camera.BEHIND);
      }, i -> {
         int own = differs(this.plain, i, 40, 40, 60, 80);
         this.t.check("View: from behind the recorded player is in the picture", this.mc.f_58088711.f_33865429 == 1 && own > 5000, own + " points");
      });
      this.after("front", s -> s.view().camera.set(ViewChoice.Camera.FRONT), i -> this.t.check("View: from the front", this.mc.f_58088711.f_33865429 == 2, ""));
      this.after("again", s -> s.view().resetValues(), i -> {
         int all = differs(this.plain, i, 0, 0, 100, 100);
         this.t.check("View: taken back it is the same picture again", all == 0, all + " points differ");
      });
      this.seek(() -> this.menuAt);
      this.after(
         "menu",
         s -> {},
         i -> {
            this.plain = i;
            this.t
               .check(
                  "View: the inventory is open as recorded",
                  this.session().recordedScreen() != 0 && this.session().menusShown(),
                  "screen " + this.session().recordedScreen()
               );
         }
      );
      this.after(
         "no-pointer",
         s -> s.view().pointer.set(false),
         i -> {
            double[] at = this.session().pointer();
            int x = (int)at[0];
            int y = (int)at[1];
            int size = (int)Math.ceil(24.0 * at[2]);
            int all = differs(this.plain, i, 0, 0, 100, 100);
            int here = differs(cut(this.plain, x - 3, y - 3, size, size), cut(i, x - 3, y - 3, size, size), 0, 0, 100, 100);
            this.t
               .check(
                  "View: the recorded mouse pointer is where it was, and only it goes",
                  all > 60 && here == all,
                  all + " points, " + here + " at " + x + ", " + y
               );
            this.session().view().pointer.set(true);
         }
      );
      this.anotherWindow("menu", 30, 25, 70, 75);
      this.after("no-menus", s -> s.view().menus.set(false), i -> {
         int panel = differs(this.plain, i, 35, 30, 65, 70);
         this.t.check("View: opened menus can be left out", panel > 20000, panel + " points");
         this.session().view().resetValues();
      });
      this.seek(() -> this.quietAt);
      this.after("hud", s -> {}, i -> this.plain = i);
      this.anotherWindow("hud", 30, 86, 70, 100);
   }

   private void anotherWindow(String what, int x0, int y0, int x1, int y1) {
      this.after(what + "-scale", s -> {
         this.guiScale = this.mc.f_58088711.f_16434998;
         this.mc.f_58088711.f_16434998 = 1;
         ScaledScreen.sizeChanged();
      }, i -> {
         int all = differs(this.plain, i, 0, 0, 100, 100);
         this.t.check("View: with another GUI scale the " + what + " looks as recorded", all == 0, all + " points differ");
      });
      this.step(() -> {
         this.windowW = this.mc.f_31800787;
         this.windowH = this.mc.f_74192110;
         this.t.changeResolution(this.windowW * 2 / 3, this.windowH * 2 / 3);
         ScaledScreen.sizeChanged();
         this.t.waitMillis(400L);
      });
      this.after(
         what + "-small",
         s -> {},
         i -> {
            int off = differs(smaller(this.plain, i.getWidth(), i.getHeight()), smaller(i, i.getWidth(), i.getHeight()), x0, y0, x1, y1);
            int all = i.getWidth() * (x1 - x0) / 100 * (i.getHeight() * (y1 - y0) / 100);
            this.t
               .check(
                  "View: in a smaller window the " + what + " has the same place",
                  i.getWidth() < this.plain.getWidth() && off >= 0 && off < all / 4,
                  off + " of " + all + " points"
               );
         }
      );
      this.step(() -> {
         this.t.changeResolution(this.windowH * 4 / 3, this.windowH);
         ScaledScreen.sizeChanged();
         this.t.waitMillis(400L);
      });
      this.after(
         what + "-narrow",
         s -> {},
         i -> this.t
            .check("View: a narrower window has room above and below", Math.abs(i.getWidth() * 3 - i.getHeight() * 4) < 5, i.getWidth() + "x" + i.getHeight())
      );
      this.step(() -> {
         this.mc.f_58088711.f_16434998 = this.guiScale;
         this.t.changeResolution(this.windowW, this.windowH);
         ScaledScreen.sizeChanged();
         this.t.waitMillis(400L);
      });
      this.after(what + "-again", s -> {}, i -> {
         int all = differs(this.plain, i, 0, 0, 100, 100);
         this.t.check("View: back in the first window the " + what + " is the same again", all == 0, all + " points differ");
      });
   }

   private static BufferedImage cut(BufferedImage a, int x, int y, int w, int h) {
      int left = Math.max(0, Math.min(a.getWidth() - 1, x));
      int top = Math.max(0, Math.min(a.getHeight() - 1, y));
      return a.getSubimage(left, top, Math.max(1, Math.min(a.getWidth() - left, x + w - left)), Math.max(1, Math.min(a.getHeight() - top, y + h - top)));
   }

   private static BufferedImage smaller(BufferedImage a, int w, int h) {
      BufferedImage half = new BufferedImage(w / 3, h / 3, 1);
      Graphics2D g = half.createGraphics();
      g.drawImage(a.getScaledInstance(w / 3, h / 3, 16), 0, 0, null);
      g.dispose();
      BufferedImage out = new BufferedImage(w, h, 1);
      g = out.createGraphics();
      g.drawImage(half, 0, 0, w, h, null);
      g.dispose();
      return out;
   }

   private void panel() {
      this.key(35);
      this.key(47);
      this.after(
         "panel",
         s -> s.view().time.set(13000.0),
         i -> {
            List<String> names = this.session().camera.others().stream().map(c -> c.name()).toList();
            this.t
               .check(
                  "View: the panel lists the other player, not a server's figure",
                  names.contains("Watched_One") && !names.contains("shop_figure"),
                  names.toString()
               );
         }
      );
      this.step(() -> {
         ReplayScreen screen = this.mc.f_70816363 instanceof ReplayScreen ? (ReplayScreen)this.mc.f_70816363 : null;
         this.t.check("View: a press on the other player's row", screen != null && screen.testView("Watched_One"), String.valueOf(this.mc.f_70816363));
         this.t.waitMillis(300L);
      });
      this.after(
         "panel-other",
         s -> {},
         i -> this.t.check("View: the line says what differs", this.session().viewLine().equals("Watched_One, 19:00"), this.session().viewLine())
      );
      this.key(1);
      this.step(
         () -> this.t
            .check(
               "View: Esc closes the panel and not the replay",
               this.mc.f_70816363 instanceof ReplayScreen && !((ReplayScreen)this.mc.f_70816363).testView("Watched_One") && Replay.active(),
               String.valueOf(this.mc.f_70816363)
            )
      );
      this.key(35);
   }

   private void eyes() {
      this.after(
         "other",
         s -> s.view().resetValues(),
         i -> {
            this.theirs = i;
            C_23527099 p = this.there();
            this.t
               .check(
                  "Other's view: the camera is with them",
                  p != null && this.mc.m_67314413() == p && Replay.watched() == p && Replay.fov(0.0F) == this.mc.f_58088711.f_24379561,
                  String.valueOf(this.mc.m_67314413())
               );
            C_88708284 held = Replay.hand() == null ? null : Replay.hand().m_68650840();
            this.t.check("Other's view: their sword is in the hand", held != null && held.m_23235460() == C_97448347.f_77207181, String.valueOf(held));
            this.t.check("Other's view: no HUD of the recorded player", Replay.hideHud() && !this.mc.f_58088711.f_06955029, "");
         }
      );
      this.after("other-no-hand", s -> s.view().hand.set(false), i -> {
         this.noHand = i;
         int hand = differs(this.theirs, i, 50, 30, 100, 100);
         this.t.check("Other's view: the hand is drawn", hand > 2000, hand + " points");
         int off = elsewhere(this.noHud, this.ownNoHand, this.theirs, i);
         this.t.check("Other's view: the sword is where the recorded player's own is", off >= 0 && off < 60, off + " points covered by one of them only");
      });
      this.after("other-alone", s -> this.mc.f_28396371.m_73397844(true), i -> {
         int own = differs(this.noHand, i, 30, 20, 70, 80);
         this.t.check("Other's view: the recorded player is in the picture", own > 2000, own + " points");
      });
      this.step(() -> {
         if (this.mc.f_28396371 != null) {
            this.mc.f_28396371.m_73397844(false);
         }
      });
      this.seek(() -> this.quietAt - 500L);
      this.seek(() -> this.quietAt);
      this.after("other-ticked", s -> {}, i -> {
         int all = differs(this.noHand, i, 0, 25, 100, 100);
         this.t.check("Other's view: switched to while the replay stands, it is the same picture as with ticks", all >= 0 && all < 60, all + " points differ");
      });
      this.after("other-behind", s -> {
         s.view().resetValues();
         s.view().camera.set(ViewChoice.Camera.BEHIND);
      }, i -> this.t.check("Other's view: from behind", this.mc.f_58088711.f_33865429 == 1 && Replay.watched() != null, ""));
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            s.post(() -> {
               s.view().resetValues();
               s.seek((this.turnAt + 500L) * 1000000L);
               s.setPlaying(true);
            });
         }

         this.t.waitMillis(700L);
      });
      this.after(
         "other-walking",
         s -> s.setPlaying(false),
         i -> {
            C_23527099 p = this.there();
            this.t
               .check(
                  "Other's view: it goes along while it plays",
                  p != null && this.mc.m_67314413() == p && p.f_03549461 > 1.0F && this.session().failedPackets() == 0 && this.session().error() == null,
                  p == null ? "gone" : "pitch " + p.f_03549461 + ", " + this.session().error()
               );
         }
      );
      this.seek(() -> this.goneAt);
      this.after(
         "other-gone",
         s -> {},
         i -> this.t
            .check(
               "Other's view: when they are gone it is the recorded one, and the choice stays",
               this.there() == null && this.mc.m_67314413() == this.mc.f_28396371 && !Replay.hideHud() && this.session().camera.wanted() != null,
               String.valueOf(this.mc.m_67314413())
            )
      );
      this.seek(() -> this.quietAt);
      this.step(
         () -> this.t
            .check("Other's view: it comes back with them", this.there() != null && this.mc.m_67314413() == this.there(), String.valueOf(this.mc.m_67314413()))
      );
   }

   private void export() {
      File shot = new File(new File(this.mc.f_25803373, "screenshots"), "uitest-view-export.png");
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.advanced.set(true);
            this.rs.customFps.set(60.0);
            this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
            s.view().time.set(12500.0);
            this.jobRenders = 0;
            this.jobTheirs = true;
            ExportJob.testPixels = (rgba, bytes) -> {
               this.jobTheirs = this.jobTheirs & (Replay.watched() != null && this.mc.m_67314413() == Replay.watched());
               if (++this.jobRenders == 15) {
                  try {
                     ImageIO.write(PauseChecks.image(rgba, this.mc.f_31800787, this.mc.f_74192110), "png", shot);
                  } catch (IOException var5) {
                     this.t.check("Other's view: a picture of the video can be written", false, var5.toString());
                  }
               }
            };
            String err = s.startExport((this.turnAt + 300L) * 1000000L, (this.turnAt + 800L) * 1000000L);
            this.job = s.export();
            this.t.check("Other's view: an export starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.step(
         () -> {
            if (this.job != null && (this.job.active() || this.job.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
               this.t.again();
               this.t.waitMillis(100L);
            } else {
               ExportJob.testPixels = null;
               this.t
                  .check(
                     "Other's view: the video is seen with their eyes from its first to its last frame",
                     this.job != null && this.jobTheirs && this.jobRenders == 30 && this.job.state() == ExportJob.State.DONE && this.job.frames() == 30,
                     this.job == null
                        ? "none"
                        : this.jobTheirs
                           + ", "
                           + this.jobRenders
                           + " renders, "
                           + this.job.state()
                           + ", "
                           + this.job.frames()
                           + "/"
                           + this.job.total()
                           + " frames, error "
                           + this.job.error()
                  );
               this.rs.advanced.reset();
               this.rs.customFps.reset();
               this.rs.videoSize.reset();
               this.t.waitMillis(1200L);
            }
         }
      );
   }

   private void kept() {
      this.step(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.waitMillis(300L);
      });
      this.step(
         () -> this.t
            .check(
               "View: with the replay everything ends",
               Replay.timeOfDay() < 0L
                  && Features.AMBIENCE.time() < 0L
                  && Minecraft.m_28306370()
                  && !Replay.noHand()
                  && Replay.watched() == null
                  && Replay.hand() == null
                  && this.mc.f_58088711.f_33865429 == 0,
               ""
            )
      );
      this.open("View: the recording opens again");
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            this.t
               .check(
                  "View: the choice was kept with the recording, but not who was watched",
                  s != null && s.view().timeOfDay() == 12500L && s.camera.wanted() == null,
                  s == null ? "" : s.viewLine()
               );
            Replay.close();
            this.mc.m_52715402(new C_95462098());
            this.t.waitMillis(300L);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "View: the test's recording and video can be deleted",
                  this.rec != null && RecordingStore.delete(this.rec) && (this.job == null || !this.job.out.isFile() || this.job.out.delete()),
                  ""
               );
            this.rs.resetSettings();
         }
      );
   }
}
