package dev.aetheris.mc1710;

import com.mojang.authlib.GameProfile;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.replay.ViewChoice;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97598839;

final class RecordingTest {
   private static final long SECOND = 1000000000L;
   private static final String OTHER = "uitest_other";
   private static final int OTHER_ID = 900001;
   private static final int MAP = 8;
   private final SelfTest t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private final Set<File> before = new HashSet<>();
   private long deadline;
   private long bufferStart;
   private int x;
   private int y;
   private int z;
   private C_54810664 other;
   private Recording rec;
   private Recording clip;
   private byte[] map;
   private int entities;
   private int chunks;
   private long quietAt;
   private long chestFullAt;
   private long chestEmptyAt;
   private long bowAt;
   private long sneakAt;
   private long blocksAt;
   private long walkAt;
   private long goneAt;
   private long turnAt;
   private int bowTicks;
   private int effectLeft;
   private Map<String, Integer> chat = Map.of();
   private double eyes;
   private long turnBegan;
   private boolean opened;
   private String openError;
   private ExportJob job;
   private int renders;

   RecordingTest(SelfTest t) {
      this.t = t;
   }

   void build() {
      this.record();
      this.open(() -> this.rec, "the recording opens");
      this.watch();
      this.view();
      this.export();
      this.close();
      this.playToTheEnd(() -> this.rec, "the recording");
      this.playToTheEnd(() -> this.clip, "the clip of the replay buffer");
      this.t
         .step(
            () -> {
               this.t
                  .check(
                     "Recordings: the test's files can be deleted",
                     RecordingStore.delete(this.rec)
                        && RecordingStore.delete(this.clip)
                        && (this.job == null || !this.job.out.isFile() || this.job.out.delete()),
                     ""
                  );
               this.rs.resetSettings();
            }
         );
   }

   private void again() {
      this.t.next--;
      this.t.millis(50L);
   }

   private void waitUntil(BooleanSupplier done) {
      this.t.step(() -> this.deadline = System.nanoTime() + 30000000000L);
      this.t.step(() -> {
         if (!done.getAsBoolean() && System.nanoTime() < this.deadline) {
            this.again();
         }
      });
   }

   private void send(C_03562565 p) {
      Recorder.received(p, null, this.mc.m_55181026(), () -> p.m_04853589(this.mc.m_55181026()));
   }

   private void hold(int slot, C_88708284 stack) {
      this.mc.f_28396371.f_29439708.f_13682807 = slot;
      this.t.put(36 + slot, stack);
   }

   private byte[] mapColors() {
      C_88708284 held = this.mc.f_28396371.f_29439708.f_35249023[8];
      if (held != null && held.m_23235460() == C_97448347.f_14930216) {
         C_88220120 d = C_97448347.f_14930216.m_67587820(held, this.mc.f_26407825);
         return d == null ? null : (byte[])d.f_92352078.clone();
      } else {
         return null;
      }
   }

   private static int colored(byte[] map) {
      int n = 0;

      for (int i = 0; map != null && i < map.length; i++) {
         if (map[i] != 0) {
            n++;
         }
      }

      return n;
   }

   private Map<String, Integer> chatAges() {
      Map<String, Integer> out = new LinkedHashMap<>();

      for (C_46155730 l : ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$lines()) {
         int age = this.mc.f_28235293.m_76131799() - l.m_65631873();
         if (age < 190) {
            out.putIfAbsent(l.m_15183391().m_30058393(), age);
         }
      }

      return out;
   }

   private static int count(C_88708284 s) {
      return s == null ? 0 : s.f_60602012;
   }

   private C_23527099 there() {
      return (this.mc.f_26407825 == null ? null : this.mc.f_26407825.m_99124674(900001)) instanceof C_23527099 p ? p : null;
   }

   private Recording added() {
      for (Recording r : RecordingStore.list()) {
         if (!this.before.contains(r.dir)) {
            return r;
         }
      }

      return null;
   }

   private void press(C_23708450 k, boolean down) {
      C_23708450.m_57566831(k.m_31350030(), down);
   }

   private void record() {
      this.t.step(this.t::home);
      this.t.step(() -> {
         this.t.frames = true;
         this.t.now = "Recordings";
         this.mc.m_52715402(null);
         this.rs.mode.set(RecordingSettings.Mode.MANUAL);
         this.rs.buffer.set(true);
         this.rs.bufferSeconds.set(5.0);
         this.bufferStart = System.nanoTime();

         for (Recording r : RecordingStore.list()) {
            this.before.add(r.dir);
         }

         this.x = C_45510667.m_80489169(this.mc.f_28396371.f_78826675);
         this.y = C_45510667.m_80489169(this.mc.f_28396371.f_00583773.f_80314167);
         this.z = C_45510667.m_80489169(this.mc.f_28396371.f_97691941);
         this.mc.f_28396371.f_80130373 = 0.0F;
         this.mc.f_28396371.f_03549461 = 20.0F;
         this.hold(8, new C_88708284(C_97448347.f_14930216));
         this.t.say("/effect Bench clear");
         this.t.say("/effect Bench 1 60");
         this.t.say("/setblock " + (this.x + 1) + " " + this.y + " " + (this.z + 2) + " chest 2 replace {Items:[{Slot:0,id:264,Count:5}]}");
         this.other = new C_54810664(this.mc.f_26407825, new GameProfile(UUID.randomUUID(), "uitest_other"));
         this.other.m_16450697(900001);
         this.other.m_03000503(this.mc.f_28396371.f_78826675 - 0.6, this.y, this.mc.f_28396371.f_97691941 + 4.0, 180.0F, 0.0F);
         this.send(new C_18608044(this.other));
         this.send(new C_10010951(this.other, (byte)-128));
         this.send(new C_21829382(900001, 0, new C_88708284(C_97448347.f_77207181)));
         this.send(new C_21829382(900001, 3, new C_88708284(C_97448347.f_58688586)));
         this.t.millis(2500L);
      });
      this.t
         .step(
            () -> {
               this.t
                  .check(
                     "Recordings: the world has a drawn map and another player",
                     colored(this.mapColors()) > 0 && this.there() != null && "uitest_other".equals(this.there().m_98997855()),
                     colored(this.mapColors()) + " points drawn, " + this.there()
                  );
               Recorder.requestToggle();
               this.t.millis(500L);
            }
         );
      this.t
         .step(
            () -> {
               this.t
                  .check(
                     "Recordings: a recording starts with an effect and the replay buffer on",
                     Recorder.isRecording() && this.mc.f_28396371.m_27258118(C_26934808.f_83121517),
                     "error " + Recorder.lastError()
                  );
               this.quietAt = Recorder.recordedMillis();
               this.map = this.mapColors();
               this.effectLeft = this.effect();
               this.chat = this.chatAges();
               this.entities = this.mc.f_26407825.f_97717459.size();
               this.chunks = this.loaded();
            }
         );
      this.t.step(() -> this.t.picture("r-quiet-game"));
      this.t
         .step(
            () -> {
               this.mc
                  .f_17639899
                  .m_10759796(
                     this.mc.f_28396371,
                     this.mc.f_26407825,
                     this.mc.f_28396371.m_68650840(),
                     this.x + 1,
                     this.y,
                     this.z + 2,
                     1,
                     new C_94584382(this.x + 1.5, this.y + 0.9, this.z + 2.5)
                  );
               this.t.millis(800L);
            }
         );
      this.t
         .step(
            () -> {
               C_46053237 open = this.mc.f_28396371.f_25936683;
               this.chestFullAt = Recorder.recordedMillis();
               this.t
                  .check(
                     "Recordings: the chest opens with its items",
                     open.f_66294390 != 0 && count(open.m_89372629(0).m_96527510()) == 5,
                     open + ", first slot " + open.m_89372629(0).m_96527510()
                  );
            }
         );
      this.t.step(() -> this.t.picture("r-chest-game"));
      this.t.step(() -> {
         if (this.mc.f_28396371.f_25936683.f_66294390 != 0) {
            this.mc.f_17639899.m_01117962(this.mc.f_28396371.f_25936683.f_66294390, 0, 0, 1, this.mc.f_28396371);
         }

         this.t.millis(500L);
      });
      this.t.step(() -> {
         this.chestEmptyAt = Recorder.recordedMillis();
         this.t.millis(400L);
      });
      this.t.step(() -> {
         this.mc.f_28396371.m_13107648();
         this.hold(0, new C_88708284(C_97448347.f_09748618));
         this.t.millis(500L);
      });
      this.t.step(() -> {
         this.press(this.mc.f_58088711.f_49149367, true);
         this.mc.f_17639899.m_85917970(this.mc.f_28396371, this.mc.f_26407825, this.mc.f_28396371.m_68650840());
         this.t.millis(1000L);
      });
      this.t.step(() -> {
         this.bowAt = Recorder.recordedMillis();
         this.bowTicks = this.mc.f_28396371.m_14571956() ? this.mc.f_28396371.m_42839784() : -1;
         this.t.check("Recordings: the bow is drawn", this.bowTicks > 10, this.bowTicks + " ticks");
      });
      this.t.step(() -> this.t.picture("r-bow-game"));
      this.t.step(() -> {
         this.press(this.mc.f_58088711.f_49149367, false);
         this.hold(2, new C_88708284(C_53524147.f_55862445, 64));
         this.press(this.mc.f_58088711.f_89071996, true);
         this.t.millis(700L);
      });
      this.t
         .step(
            () -> {
               this.sneakAt = Recorder.recordedMillis();
               this.eyes = this.mc.f_28396371.f_31030949;
               this.t
                  .check(
                     "Recordings: the player sneaks",
                     this.mc.f_28396371.m_40164672(),
                     "eyes at " + this.eyes + ", feet at " + this.mc.f_28396371.f_00583773.f_80314167
                  );
            }
         );
      this.t.step(() -> this.t.picture("r-sneak-game"));
      this.t
         .step(
            () -> {
               this.press(this.mc.f_58088711.f_89071996, false);
               this.mc.f_17639899.m_60676490(this.x - 1, this.y - 1, this.z + 2, 1);
               this.mc
                  .f_17639899
                  .m_10759796(
                     this.mc.f_28396371,
                     this.mc.f_26407825,
                     this.mc.f_28396371.m_68650840(),
                     this.x,
                     this.y - 1,
                     this.z + 3,
                     1,
                     new C_94584382(this.x + 0.5, (double)this.y, this.z + 3.5)
                  );
               this.t.millis(500L);
            }
         );
      this.t.step(() -> {
         this.blocksAt = Recorder.recordedMillis();
         this.t.check("Recordings: a block is broken and one is placed", this.blocks(), this.changedBlocks());
      });
      this.t.step(() -> this.t.picture("r-blocks-game"));
      this.t.step(() -> this.walkAt = Recorder.recordedMillis());

      for (int i = 1; i <= 20; i++) {
         int n = i;
         this.t.step(() -> {
            this.other.m_03000503(this.other.f_78826675 + 0.1, this.other.f_31030949, this.other.f_97691941, 180.0F + n * 3.0F, n);
            this.send(new C_14614014(this.other));
            this.send(new C_10010951(this.other, (byte)(this.other.f_80130373 * 256.0F / 360.0F)));
            if (n % 8 == 0) {
               this.send(new C_44929569(this.other, 0));
            }

            this.t.millis(50L);
         });
      }

      this.t.step(() -> {
         this.send(new C_97598839(900001));
         this.t.millis(500L);
      });
      this.t.step(() -> {
         this.goneAt = Recorder.recordedMillis();
         this.t.millis(400L);
      });
      this.t.step(() -> {
         this.turnAt = Recorder.recordedMillis();
         this.turnBegan = System.nanoTime();
      });
      this.t.step(() -> {
         double done = Math.min(1.0, (System.nanoTime() - this.turnBegan) / 1.0E9);
         this.mc.f_28396371.f_80130373 = 180.0F * (float)done;
         if (done < 1.0) {
            this.t.next--;
         } else {
            Recorder.requestToggle();
            this.t.millis(300L);
         }
      });
      this.waitUntil(() -> !Recorder.isRecording() && !Recorder.finishing() && System.nanoTime() - this.bufferStart > 12000000000L);
      this.t
         .step(
            () -> {
               this.rec = this.added();
               this.t
                  .check(
                     "Recordings: the recording is complete, with all of its seconds",
                     this.rec != null && this.rec.complete && this.rec.durationMs >= this.turnAt + 950L,
                     this.rec == null ? "none" : this.rec.durationMs + " ms, the last turn began at " + this.turnAt
                  );
               this.t
                  .check(
                     "Recordings: there were chunks and entities to record",
                     this.chunks >= 25 && this.entities >= 3,
                     this.chunks + " chunks, " + this.entities + " entities"
                  );
               if (this.rec != null) {
                  this.before.add(this.rec.dir);
               }

               Recorder.requestSave();
               this.t.millis(200L);
            }
         );
      this.waitUntil(() -> Recorder.saveNotice() != null && !Recorder.saveNotice().startsWith("Saving"));
      this.t
         .step(
            () -> {
               this.clip = this.added();
               this.t
                  .check(
                     "Recordings: a clip of the replay buffer is saved",
                     this.clip != null && this.clip.complete && this.clip.durationMs >= 4500L && this.clip.durationMs <= 5200L,
                     String.valueOf(Recorder.saveNotice())
                  );
               this.rs.buffer.set(false);
               this.t.millis(200L);
            }
         );
      this.t.step(() -> {
         this.mc.f_26407825.m_99760164();
         this.mc.m_85741928(null);
         this.mc.m_52715402(new C_95462098());
         this.t.millis(500L);
      });
   }

   private int effect() {
      C_30281404 e = this.mc.f_28396371.m_71815087(C_26934808.f_83121517);
      return e == null ? -1 : e.m_58936292();
   }

   private boolean blocks() {
      return this.mc.f_26407825.m_33234383(this.x - 1, this.y - 1, this.z + 2) == C_53524147.f_11276734
         && this.mc.f_26407825.m_33234383(this.x, this.y, this.z + 3) == C_53524147.f_55862445;
   }

   private String changedBlocks() {
      return this.mc.f_26407825.m_33234383(this.x - 1, this.y - 1, this.z + 2).m_72526337()
         + ", "
         + this.mc.f_26407825.m_33234383(this.x, this.y, this.z + 3).m_72526337();
   }

   private int loaded() {
      int n = 0;

      for (int cx = -8; cx <= 8; cx++) {
         for (int cz = -8; cz <= 8; cz++) {
            if (!this.mc.f_26407825.m_27928573((this.x >> 4) + cx, (this.z >> 4) + cz).m_44951106()) {
               n++;
            }
         }
      }

      return n;
   }

   private void open(Supplier<Recording> which, String name) {
      this.t.step(() -> {
         this.opened = false;
         Recording r = which.get();
         this.openError = r == null ? "no recording" : null;
         if (r != null) {
            Replay.openAsync(r, p -> {}, err -> {
               this.openError = err;
               this.opened = true;
               if (err == null) {
                  this.mc.m_52715402(new ReplayScreen(new C_95462098()));
               }
            });
         }
      });
      this.waitUntil(() -> this.openError != null || this.ready());
      this.t.step(() -> this.t.check("Recordings: " + name, this.ready(), "error " + this.openError));
   }

   private boolean ready() {
      ReplaySession s = Replay.session();
      return this.opened && s != null && this.mc.f_26407825 != null && this.mc.f_28396371 != null && !s.catchingUp();
   }

   private void close() {
      this.t.step(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.millis(400L);
      });
   }

   private void post(Consumer<ReplaySession> what) {
      ReplaySession s = Replay.session();
      if (s != null) {
         s.post(() -> what.accept(s));
      }
   }

   private void seek(LongSupplier millis) {
      this.t.step(() -> {
         this.post(s -> {
            s.setPlaying(false);
            s.seek(millis.getAsLong() * 1000000L);
         });
         this.t.millis(150L);
      });
      this.waitUntil(() -> Replay.session() == null || !Replay.session().catchingUp() && this.mc.f_26407825 != null);
      this.t.step(() -> this.t.millis(300L));
   }

   private void shown(String shot, Runnable look) {
      this.t.step(() -> {
         if (Replay.session() != null && this.mc.f_26407825 != null) {
            look.run();
         } else {
            this.t.check("Recordings: " + shot, false, "no replay");
         }
      });
      this.t.step(() -> this.t.picture("r-" + shot));
   }

   private void after(String shot, Consumer<ReplaySession> what, Runnable look) {
      this.t.step(() -> {
         this.post(what);
         this.t.millis(300L);
      });
      this.shown(shot, look);
   }

   private void type(int key) {
      this.t.step(() -> {
         if (this.mc.f_70816363 instanceof ReplayScreen s) {
            s.testKey(key);
         }

         this.t.millis(150L);
      });
   }

   private void watch() {
      this.type(35);
      this.seek(() -> this.quietAt);
      this.shown(
         "quiet-replay",
         () -> {
            byte[] now = this.mapColors();
            int same = 0;

            for (int i = 0; now != null && this.map != null && i < this.map.length; i++) {
               if (now[i] == this.map[i]) {
                  same++;
               }
            }

            this.t
               .check(
                  "Recordings: the map shows its picture",
                  colored(this.map) > 0 && same > 15564,
                  colored(now) + " points drawn, was " + colored(this.map) + ", " + same + " alike"
               );
            C_23527099 p = this.there();
            this.t
               .check(
                  "Recordings: the other player is there with name and armour",
                  p != null && "uitest_other".equals(p.m_98997855()) && p.f_29439708.f_52412003[2] != null,
                  String.valueOf(p)
               );
            Map<String, Integer> lines = this.chatAges();
            this.t
               .check(
                  "Recordings: the chat's lines are as old as they were",
                  this.chat.values().stream().anyMatch(a -> a > 20)
                     && lines.keySet().equals(this.chat.keySet())
                     && this.chat.entrySet().stream().allMatch(e -> Math.abs(lines.get(e.getKey()) - e.getValue()) <= 6),
                  lines + ", were " + this.chat
               );
            int now2 = this.mc.f_26407825.f_97717459.size();
            this.t
               .check(
                  "Recordings: the chunks and entities of that time are there",
                  this.loaded() >= this.chunks * 9 / 10 && Math.abs(now2 - this.entities) <= 2,
                  this.loaded() + " chunks, were " + this.chunks + ", " + now2 + " entities, were " + this.entities
               );
            this.t
               .check(
                  "Recordings: the effect has the time left that it had",
                  this.effectLeft > 0 && Math.abs(this.effect() - this.effectLeft) <= 6,
                  this.effect() + " ticks, was " + this.effectLeft
               );
            this.t
               .check(
                  "Recordings: the player stands on the ground",
                  Math.abs(this.mc.f_28396371.f_00583773.f_80314167 - this.y) < 0.01,
                  this.mc.f_28396371.f_00583773.f_80314167 + ", eyes at " + this.mc.f_28396371.f_31030949
               );
         }
      );
      this.seek(() -> this.chestFullAt);
      this.shown("chest-replay", () -> this.chest("the chest shows its items", 5));
      this.seek(() -> this.chestEmptyAt + 150L);
      this.shown("taken-replay", () -> this.chest("what the player took is out of the chest", 0));
      this.seek(() -> this.bowAt);
      this.shown(
         "bow-replay",
         () -> {
            int ticks = this.mc.f_28396371.m_14571956() ? this.mc.f_28396371.m_42839784() : -1;
            this.t
               .check(
                  "Recordings: the bow is drawn as far as it was",
                  this.bowTicks > 10 && Math.abs(ticks - this.bowTicks) <= 6,
                  ticks + " ticks, was " + this.bowTicks
               );
         }
      );
      this.seek(() -> this.sneakAt);
      this.shown(
         "sneak-replay",
         () -> this.t
            .check(
               "Recordings: a sneaking player has its eyes and feet where they were",
               this.mc.f_28396371.m_40164672()
                  && Math.abs(this.mc.f_28396371.f_31030949 - this.eyes) < 0.01
                  && Math.abs(this.mc.f_28396371.f_00583773.f_80314167 - this.y) < 0.02,
               "eyes at " + this.mc.f_28396371.f_31030949 + ", were at " + this.eyes + ", feet at " + this.mc.f_28396371.f_00583773.f_80314167
            )
      );
      this.seek(() -> this.blocksAt);
      this.shown("blocks-replay", () -> this.t.check("Recordings: the broken block is gone and the placed one is there", this.blocks(), this.changedBlocks()));
      this.seek(() -> this.quietAt);
      this.shown(
         "back-replay",
         () -> this.t
            .check(
               "Recordings: back at the start the blocks are as before",
               this.mc.f_26407825.m_33234383(this.x, this.y, this.z + 3) == C_53524147.f_11276734
                  && this.mc.f_26407825.m_33234383(this.x - 1, this.y - 1, this.z + 2) != C_53524147.f_11276734,
               this.changedBlocks()
            )
      );
   }

   private void chest(String name, int items) {
      C_46053237 open = this.mc.f_28396371.f_25936683;
      int has = open.f_66294390 == 0 ? -1 : count(open.m_89372629(0).m_96527510());
      this.t.check("Recordings: " + name, has == items, has + " in its first slot, screen " + this.mc.f_70816363);
   }

   private void view() {
      this.after(
         "behind", s -> s.view().camera.set(ViewChoice.Camera.BEHIND), () -> this.t.check("Recordings: from behind", this.mc.f_58088711.f_33865429 == 1, "")
      );
      this.after(
         "night",
         s -> {
            s.view().resetValues();
            s.view().time.set(18000.0);
         },
         () -> this.t
            .check(
               "Recordings: night at noon", Math.abs(this.mc.f_26407825.m_15038091(1.0F) - 0.5F) < 0.01F, String.valueOf(this.mc.f_26407825.m_15038091(1.0F))
            )
      );
      this.after("rain", s -> {
         s.view().resetValues();
         s.view().weather.set(ViewChoice.Weather.RAIN);
      }, () -> this.t.check("Recordings: rain", this.mc.f_26407825.m_77661568(1.0F) == 1.0F, String.valueOf(this.mc.f_26407825.m_77661568(1.0F))));
      this.after("no-hud", s -> {
         s.view().resetValues();
         s.view().hud.set(RecordingSettings.Hud.HIDDEN);
      }, () -> this.t.check("Recordings: without the HUD", Replay.hideHud(), ""));
      this.t.step(() -> this.post(s -> s.view().resetValues()));
      this.type(35);
      this.type(47);
      this.t
         .step(
            () -> {
               this.t
                  .check(
                     "Recordings: the panel lists the other player",
                     this.mc.f_70816363 instanceof ReplayScreen s && s.testView("uitest_other"),
                     String.valueOf(this.mc.f_70816363)
                  );
               this.t.millis(400L);
            }
         );
      this.t.step(() -> this.t.picture("r-panel"));
      this.type(1);
      this.type(35);
      this.shown(
         "other",
         () -> {
            C_23527099 p = this.there();
            this.t
               .check(
                  "Recordings: the camera is with the other player",
                  p != null && this.mc.f_63700667 == p && Replay.watched() == p,
                  String.valueOf(this.mc.f_63700667)
               );
            C_88708284 held = Replay.hand() == null ? null : Replay.hand().m_68650840();
            this.t.check("Recordings: their sword is in the hand", held != null && held.m_23235460() == C_97448347.f_77207181, String.valueOf(held));
         }
      );
      this.t.step(() -> {
         this.post(s -> {
            s.seek((this.walkAt + 100L) * 1000000L);
            s.setPlaying(true);
         });
         this.t.millis(450L);
      });
      this.after(
         "other-walking",
         s -> s.setPlaying(false),
         () -> {
            C_23527099 p = this.there();
            ReplaySession s = Replay.session();
            this.t
               .check(
                  "Recordings: the camera goes along with them",
                  p != null && this.mc.f_63700667 == p && p.f_03549461 > 1.0F && s.failedPackets() == 0 && s.error() == null,
                  (p == null ? "gone" : "pitch " + p.f_03549461) + ", " + s.failedPackets() + " packets failed, " + s.error()
               );
         }
      );
      this.seek(() -> this.goneAt);
      this.shown(
         "other-gone",
         () -> this.t
            .check(
               "Recordings: when they are gone it is the recorded player again",
               this.mc.f_63700667 == this.mc.f_28396371 && this.there() == null,
               String.valueOf(this.mc.f_63700667)
            )
      );
   }

   private void export() {
      File shot = new File(new File(this.mc.f_25803373, "screenshots"), "t1710-r-video.png");
      this.t.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.advanced.set(true);
            this.rs.customFps.set(60.0);
            this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
            this.renders = 0;
            ExportJob.testPixels = (rgba, bytes) -> {
               if (++this.renders == 15) {
                  try {
                     ImageIO.write(image(rgba, this.mc.f_31800787, this.mc.f_74192110), "png", shot);
                  } catch (IOException var5) {
                     this.t.check("Recordings: a picture of the video can be written", false, var5.toString());
                  }
               }
            };
            String err = s.startExport((this.turnAt + 200L) * 1000000L, (this.turnAt + 700L) * 1000000L);
            this.job = s.export();
            this.t.check("Recordings: an export starts", err == null && this.job != null, String.valueOf(err));
         }
      });
      this.waitUntil(() -> this.job == null || !this.job.active() && this.job.state() != ExportJob.State.FINISHING);
      this.t
         .step(
            () -> {
               ExportJob.testPixels = null;
               this.t
                  .check(
                     "Recordings: the video has all of its frames",
                     this.job != null
                        && this.renders == 30
                        && this.job.state() == ExportJob.State.DONE
                        && this.job.frames() == 30
                        && this.job.out.length() > 1000L,
                     this.job == null
                        ? "none"
                        : this.renders
                           + " renders, "
                           + this.job.state()
                           + ", "
                           + this.job.frames()
                           + "/"
                           + this.job.total()
                           + " frames, "
                           + this.job.out.length()
                           + " bytes, error "
                           + this.job.error()
                  );
               this.rs.advanced.reset();
               this.rs.customFps.reset();
               this.rs.videoSize.reset();
               this.t.millis(1000L);
            }
         );
   }

   private static BufferedImage image(byte[] rgba, int w, int h) {
      BufferedImage i = new BufferedImage(w, h, 1);
      boolean down = CompatRecorder.full();

      for (int row = 0; row < h; row++) {
         for (int col = 0; col < w; col++) {
            int at = (row * w + col) * 4;
            i.setRGB(col, down ? row : h - 1 - row, (rgba[at] & 255) << 16 | (rgba[at + 1] & 255) << 8 | rgba[at + 2] & 255);
         }
      }

      return i;
   }

   private void playToTheEnd(Supplier<Recording> of, String name) {
      this.open(of, name + " opens for playing");
      this.t.step(() -> {
         this.post(s -> {
            s.setSpeed(8.0);
            s.setPlaying(true);
         });
         this.t.millis(300L);
      });
      this.waitUntil(() -> Replay.session() == null || !Replay.session().playing() || Replay.session().error() != null);
      this.t
         .step(
            () -> {
               ReplaySession s = Replay.session();
               this.t
                  .check(
                     "Recordings: " + name + " plays to its end",
                     s != null && s.error() == null && s.failedPackets() == 0 && s.position() >= s.duration(),
                     s == null
                        ? "no replay"
                        : s.position() / 1000000L + " of " + s.duration() / 1000000L + " ms, error " + s.error() + ", " + s.failedPackets() + " packets failed"
                  );
            }
         );
      this.close();
   }
}
