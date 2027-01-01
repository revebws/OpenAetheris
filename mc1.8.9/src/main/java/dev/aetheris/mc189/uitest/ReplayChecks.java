package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.mixin.GuiPlayerTabOverlayAccessor;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import io.netty.buffer.Unpooled;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_14230742;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_29639016;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_48105049;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_70759607.C_20916865;

final class ReplayChecks {
   private static final String HEADER = "uitest header";
   private static final String NPC = "uitest_npc";
   private static final int MAP_SLOT = 8;
   private static final long SHORTEST = 4000L;
   private static final int LOADED_CHUNKS = 25;
   private static final long SECOND = 1000000000L;
   private static final String SHADER = System.getProperty("aetheris.uitest.replay.shader", "");
   private final UiTestController t;
   private final LookChecks look;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private long deadline;
   private C_32594356 chest;
   private long bufferStart;
   private final Set<File> before = new HashSet<>();
   private Recording rec;
   private Recording clip;
   private long chestFullAt;
   private long chestEmptyAt;
   private long hiddenAt;
   private long turnsAt;
   private long turnBegan;
   private float yaw;
   private boolean hiddenThen;
   private int controls;
   private int controlsHidden;
   private ExportJob noHudJob;
   private int noHudRenders;
   private int noHudPanel;
   private boolean noHudHidden;
   private int[] skyWithChest;
   private int[] sky;
   private long bowAt;
   private int bowTicks;
   private long effectAt;
   private int effectLeft;
   private long borderAt;
   private double border;
   private double clipBorder;
   private int slotBefore;
   private byte[] map;
   private volatile int npc;
   private final List<Recording> given = new ArrayList<>();
   private final List<Recording> lost = new ArrayList<>();
   private int chunks;
   private int entities;
   private boolean opened;
   private String openError;
   private C_34399650 clipWorld;
   private double borderSeen;
   private ExportJob job;
   private int framesDown;
   private boolean vsyncBefore;
   private ExportJob shaderJob;
   private String packBefore;
   private int shaderFrames;
   private double shaderSeconds;
   private double shaderLowest;
   private int shaderSettles;
   private int framesAtLowest;

   ReplayChecks(UiTestController t) {
      this.t = t;
      this.look = new LookChecks(t);
   }

   void build() {
      if (Boolean.getBoolean("aetheris.uitest.replay.play")) {
         this.given.addAll(RecordingStore.list());
         this.step(() -> this.t.check("Replay: there are recordings of another version to play", !this.given.isEmpty(), ""));
      }

      this.record();
      this.step(() -> this.t.check("Replay: the game is still in the test world after recording", this.mc.f_26407825 != null, "screen " + this.mc.f_70816363));
      this.lose("the server kicks the player", () -> {
         MinecraftServer server = this.mc.m_37046522();
         String name = this.mc.f_28396371.m_98997855();
         server.m_78135006(() -> server.m_49852985().m_77290284(name).f_70275341.m_85508200("uitest"));
      });
      this.step(() -> {
         this.t.openWorldAgain();
         this.deadline = System.nanoTime() + 60000000000L;
         this.t.waitTicks(20);
      });
      this.step(() -> {
         boolean back = this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null;
         if (!back && System.nanoTime() < this.deadline) {
            this.again();
         } else {
            this.t.check("Replay: the test world opens again", back, String.valueOf(this.mc.f_70816363));
            this.t.waitTicks(40);
         }
      });
      this.lose("the connection breaks", () -> this.mc.m_37046522().m_49852985().m_05763283(new C_48105049(new C_69136080("uitest header"))));
      this.step(() -> {
         this.t.tickAction = () -> {
            if (this.mc.f_26407825 == null) {
               this.mc.m_52715402(new C_95462098());
            } else {
               this.mc.f_26407825.m_99760164();
               this.mc.m_85741928(null);
               this.mc.m_52715402(new C_95462098());
            }
         };
         this.t.waitTicks(20);
      });

      for (Recording r : this.given) {
         this.playToTheEnd(() -> r, "Replay: a recording made by " + r.client + " (" + r.id() + ") ", 1, 0);
      }

      this.playToTheEnd(() -> this.lost.get(0), "Replay: the recording that ended when the server kicked the player ", 25, 1);
      this.playToTheEnd(() -> this.lost.get(1), "Replay: the recording that ended when the connection broke ", 25, 1);
      this.step(() -> {
         for (Recording rx : this.lost) {
            this.t.check("Replay: a recording that ended with the world can be deleted", rx != null && RecordingStore.delete(rx), "");
         }
      });
      this.watch();
   }

   private void lose(String how, UiTestController.Step cut) {
      this.step(() -> {
         this.before.clear();

         for (Recording r : RecordingStore.list()) {
            this.before.add(r.dir);
         }

         this.rs.buffer.set(true);
         Recorder.requestToggle();
         this.command("/summon ArmorStand ~2 ~ ~2");
         this.t.waitMillis(4500L);
      });
      this.step(() -> {
         this.t.check("Replay: a recording runs before " + how, Recorder.isRecording() && this.mc.f_26407825 != null, "error " + Recorder.lastError());
         cut.run();
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitMillis(200L);
      });
      this.step(() -> {
         if ((this.mc.f_26407825 != null || Recorder.isRecording() || Recorder.finishing()) && System.nanoTime() < this.deadline) {
            this.again();
         } else {
            this.t.waitMillis(300L);
         }
      });
      this.step(
         () -> {
            Recording r = this.added();
            this.lost.add(r);
            this.t
               .check(
                  "Replay: when " + how + " the client says so on its screen",
                  this.mc.f_26407825 == null && this.mc.f_70816363 instanceof C_19869088,
                  String.valueOf(this.mc.f_70816363)
               );
            this.t
               .check(
                  "Replay: when " + how + " the recording is closed and whole",
                  !Recorder.isRecording() && r != null && r.complete && r.durationMs >= 4000L,
                  r == null ? "none" : r.durationMs + " ms"
               );
            this.rs.buffer.set(false);
            this.mc.m_52715402(new C_95462098());
            this.t.waitMillis(300L);
         }
      );
   }

   private int chunksNow() {
      return this.mc.f_26407825 == null ? 0 : this.mc.f_26407825.m_42764957().m_33045149();
   }

   private int entitiesNow() {
      return this.mc.f_26407825 == null ? 0 : this.mc.f_26407825.f_97717459.size();
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private void again() {
      this.t.stepIndex--;
      this.t.waitMillis(100L);
   }

   private static int count(C_88708284 s) {
      return s == null ? 0 : s.f_60602012;
   }

   private void command(String line) {
      this.mc.f_28396371.m_83442988(line);
   }

   private static String at(C_32594356 p) {
      return p.m_32364273() + " " + p.m_62825721() + " " + p.m_23514936();
   }

   private void hold(int slot, C_88708284 stack) {
      this.mc.f_28396371.f_29439708.f_13682807 = slot;
      this.mc.f_28396371.f_29439708.m_33431716(slot, stack);
      this.mc.f_17639899.m_40375207(stack, 36 + slot);
   }

   private byte[] mapColors() {
      Object d = this.mc.f_26407825.m_49388823(C_88220120.class, "map_0");
      return d instanceof C_88220120 ? (byte[])((C_88220120)d).f_92352078.clone() : null;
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

   private C_23527099 npc() {
      C_42232651 e = this.mc.f_26407825.m_99124674(this.npc);
      return e instanceof C_23527099 ? (C_23527099)e : null;
   }

   private void sendNpc(C_32594356 at) {
      MinecraftServer server = this.mc.m_37046522();
      server.m_78135006(() -> {
         C_70668269 w = server.m_54705229(0);
         C_49202226 p = new C_49202226(server, w, new GameProfile(UUID.randomUUID(), "uitest_npc"), new C_14230742(w));
         p.m_03000503(at.m_32364273() + 0.5, at.m_62825721(), at.m_23514936() + 0.5, 0.0F, 0.0F);
         this.npc = p.m_27036738();
         C_29639016 all = server.m_49852985();
         all.m_05763283(new C_70759607(C_20916865.f_17390376, p));
         all.m_05763283(new C_18608044(p));
         all.m_05763283(new C_70759607(C_20916865.f_38385708, p));
      });
   }

   private static C_48105049 headerAndFooter() throws IOException {
      C_04635774 b = new C_04635774(Unpooled.buffer(64));
      b.m_20104341(new C_69136080("uitest header"));
      b.m_20104341(new C_69136080(""));
      C_48105049 p = new C_48105049();
      p.m_13296744(b);
      return p;
   }

   void record() {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.rs.mode.set(RecordingSettings.Mode.MANUAL);
         this.rs.buffer.set(true);
         this.rs.bufferSeconds.set(5.0);
         this.bufferStart = System.nanoTime();
         this.before.clear();

         for (Recording r : RecordingStore.list()) {
            this.before.add(r.dir);
         }

         this.chest = new C_32594356(this.mc.f_28396371).m_78204897(1, 0, 1);
         this.slotBefore = this.mc.f_28396371.f_29439708.f_13682807;
         this.hold(8, new C_88708284(C_97448347.f_14930216));
         this.sendNpc(this.chest.m_78204897(1, 0, 1));
         this.command("/setblock " + at(this.chest) + " minecraft:chest");
         this.command("/replaceitem block " + at(this.chest) + " slot.container.0 minecraft:diamond 5");
         this.command("/effect " + this.mc.f_28396371.m_98997855() + " 1 60");
         this.command("/worldborder center " + this.chest.m_32364273() + " " + this.chest.m_23514936());
         this.command("/worldborder set 1000");
         this.t.waitMillis(1500L);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Replay: the world has a drawn map and an NPC",
                  colored(this.mapColors()) > 0 && this.npc() != null,
                  colored(this.mapColors()) + " points drawn, NPC " + this.npc()
               );
            Recorder.requestToggle();
            this.t.waitTicks(5);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Replay: a recording starts with a chest, an effect and the replay buffer on",
                  Recorder.isRecording() && this.mc.f_28396371.m_27258118(C_26934808.f_83121517),
                  "error " + Recorder.lastError() + ", effects " + this.mc.f_28396371.m_90679760()
               );
            this.command("/worldborder set 100 30");
            this.mc
               .f_17639899
               .m_10759796(
                  this.mc.f_28396371,
                  this.mc.f_26407825,
                  null,
                  this.chest,
                  C_28786548.f_59813843,
                  new C_94584382(this.chest.m_32364273() + 0.5, this.chest.m_62825721() + 0.9, this.chest.m_23514936() + 0.5)
               );
            this.t.waitMillis(600L);
         }
      );
      this.step(
         () -> {
            C_46053237 open = this.mc.f_28396371.f_25936683;
            this.chestFullAt = Recorder.recordedMillis();
            this.map = this.mapColors();
            this.t
               .check(
                  "Replay: the chest opens with its items",
                  open.f_66294390 != 0 && count(open.m_89372629(0).m_96527510()) == 5,
                  open + ", first slot " + open.m_89372629(0).m_96527510()
               );
            this.t.waitMillis(500L);
         }
      );
      this.step(() -> {
         if (this.mc.f_28396371.f_25936683.f_66294390 != 0) {
            this.mc.f_17639899.m_01117962(this.mc.f_28396371.f_25936683.f_66294390, 0, 0, 1, this.mc.f_28396371);
         }

         this.t.waitMillis(400L);
      });
      this.step(() -> {
         this.chestEmptyAt = Recorder.recordedMillis();
         this.t.waitMillis(500L);
      });
      this.look.loadServerPack();
      this.step(() -> {
         this.mc.f_28396371.m_13107648();
         this.mc.m_37046522().m_49852985().m_05763283(headerAndFooter());
         this.hold(this.slotBefore, new C_88708284(C_97448347.f_09748618));
         this.t.waitTicks(6);
      });
      this.step(() -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), true);
         this.mc.f_17639899.m_85917970(this.mc.f_28396371, this.mc.f_26407825, this.mc.f_28396371.m_68650840());
         this.t.waitTicks(20);
      });
      this.step(() -> {
         this.bowAt = Recorder.recordedMillis();
         this.bowTicks = this.mc.f_28396371.m_14571956() ? this.mc.f_28396371.m_42839784() : -1;
         this.t.check("Replay: the bow is drawn", this.bowTicks > 10, this.bowTicks + " ticks");
         this.t.waitTicks(8);
      });
      this.step(() -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), false);
         this.t.waitTicks(4);
      });
      this.step(() -> {
         this.hold(this.slotBefore, null);
         C_30281404 e = this.mc.f_28396371.m_71815087(C_26934808.f_83121517);
         this.effectAt = Recorder.recordedMillis();
         this.effectLeft = e == null ? -1 : e.m_58936292();
         this.borderAt = this.effectAt;
         this.chunks = this.chunksNow();
         this.entities = this.entitiesNow();
         this.border = this.mc.f_26407825.m_03846112().m_42768737();
         this.t.check("Replay: the world border moves", this.border < 950.0 && this.border > 500.0, String.format(Locale.ROOT, "%.1f", this.border));
         this.t.waitMillis(600L);
      });
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = true;
         this.t.waitMillis(200L);
      });
      this.step(() -> {
         this.hiddenAt = Recorder.recordedMillis();
         this.t.waitMillis(400L);
      });
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = false;
         this.t.waitMillis(100L);
      });
      this.step(() -> {
         this.turnsAt = Recorder.recordedMillis();
         this.turnBegan = System.nanoTime();
         this.yaw = this.mc.f_28396371.f_80130373;
      });
      this.step(() -> {
         double done = Math.min(1.0, (System.nanoTime() - this.turnBegan) / 1.0E9);
         this.mc.f_28396371.f_80130373 = this.yaw + 180.0F * (float)done;
         if (done < 1.0) {
            this.t.again();
            this.t.waitFrames(1);
         } else {
            if (Recorder.isRecording()) {
               Recorder.requestToggle();
            }

            this.mc.f_28396371.f_80130373 = this.yaw;
            this.command("/effect " + this.mc.f_28396371.m_98997855() + " 0");
            this.command("/setblock " + at(this.chest) + " minecraft:air");
            this.command("/clear " + this.mc.f_28396371.m_98997855() + " minecraft:diamond");
            this.deadline = System.nanoTime() + 30000000000L;
            this.t.waitTicks(5);
         }
      });
      this.step(
         () -> {
            if (System.nanoTime() - this.bufferStart >= 12000000000L && (!Recorder.finishing() || System.nanoTime() >= this.deadline)) {
               this.rec = this.added();
               this.t
                  .check(
                     "Replay: the recording is complete, with all of its seconds",
                     this.rec != null && this.rec.complete && this.rec.durationMs >= 4000L,
                     this.rec == null ? "none" : this.rec.durationMs + " ms"
                  );
               this.t
                  .check(
                     "Replay: there were chunks and entities to record",
                     this.chunks >= 25 && this.entities >= 2,
                     this.chunks + " chunks, " + this.entities + " entities"
                  );
               if (this.rec != null) {
                  this.before.add(this.rec.dir);
               }

               this.clipBorder = this.mc.f_26407825.m_03846112().m_42768737();
               Recorder.requestSave();
               this.deadline = System.nanoTime() + 20000000000L;
               this.t.waitMillis(200L);
            } else {
               this.again();
            }
         }
      );
      this.step(
         () -> {
            String notice = Recorder.saveNotice();
            if ((notice == null || notice.startsWith("Saving")) && System.nanoTime() < this.deadline) {
               this.again();
            } else {
               this.clip = this.added();
               this.t
                  .check(
                     "Replay: a clip over two parts of the replay buffer is saved",
                     this.clip != null && this.clip.complete && this.clip.durationMs >= 4500L && this.clip.durationMs <= 5200L,
                     notice
                  );
               this.rs.buffer.set(false);
               this.command("/worldborder set 60000000");
               this.command("/worldborder center 0 0");
               this.mc.f_28396371.f_29439708.m_33431716(8, null);
               this.mc.f_17639899.m_40375207(null, 44);
               this.mc.m_37046522().m_49852985().m_05763283(new C_97598839(this.npc));
               this.t.waitTicks(3);
            }
         }
      );
      this.look.takeServerPackOff(() -> Arrays.asList(this.rec, this.clip));
   }

   private Recording added() {
      for (Recording r : RecordingStore.list()) {
         if (!this.before.contains(r.dir)) {
            return r;
         }
      }

      return null;
   }

   void watch() {
      this.look.beforeWatching();
      this.open(() -> this.rec, "Replay: the recording opens");
      this.seek(() -> this.chestFullAt + 150L);
      this.step(() -> this.chest("Replay: the chest shows its items", 5, 0));
      this.step(
         () -> {
            if (Replay.session() != null) {
               byte[] now = this.mapColors();
               int same = 0;

               for (int i = 0; now != null && this.map != null && i < this.map.length; i++) {
                  if (now[i] == this.map[i]) {
                     same++;
                  }
               }

               this.t
                  .check(
                     "Replay: the map shows its picture",
                     colored(this.map) > 0 && same > this.map.length * 95 / 100,
                     colored(now) + " points drawn, was " + colored(this.map) + ", " + same + " alike"
                  );
               C_23527099 p = this.npc();
               this.t
                  .check(
                     "Replay: the NPC is there, with its name and its entry in the player list",
                     p != null && "uitest_npc".equals(p.m_98997855()) && p.m_51730379(),
                     String.valueOf(p)
                  );
            }
         }
      );
      this.seek(() -> this.chestEmptyAt + 150L);
      this.step(() -> this.chest("Replay: what the player took is out of the chest and in the inventory", 0, 5));
      int clouds = this.mc.f_58088711.f_03019041;
      int particles = this.mc.f_58088711.f_02308280;
      this.step(() -> {
         this.mc.f_58088711.f_03019041 = 0;
         this.mc.f_58088711.f_02308280 = 2;
         this.mc.f_49464910.m_86295162(this.mc.f_26407825);
         AetherisCore.get().modules.video.vignette.set(false);
         AetherisCore.get().modules.client.menuOpacity.set(0.0);
      });
      this.picture("uitest-look-sky-chest.png", image -> this.skyWithChest = sky(image));
      this.seek(() -> this.bowAt);
      this.step(
         () -> {
            if (Replay.session() != null) {
               int ticks = this.mc.f_28396371.m_14571956() ? this.mc.f_28396371.m_42839784() : -1;
               this.t
                  .check(
                     "Replay: the bow is drawn as far as it was",
                     this.bowTicks > 10 && Math.abs(ticks - this.bowTicks) <= 6,
                     ticks + " ticks, was " + this.bowTicks
                  );
            }
         }
      );
      this.seek(() -> this.hiddenAt);
      this.picture("uitest-look-hidden-hud.png", image -> {
         this.hiddenThen = this.mc.f_58088711.f_06955029;
         this.controlsHidden = controls(image);
      });
      this.seek(() -> this.effectAt);
      this.picture("uitest-look-sky.png", image -> {
         this.sky = sky(image);
         this.controls = controls(image);
      });
      this.step(
         () -> {
            this.mc.f_58088711.f_03019041 = clouds;
            this.mc.f_58088711.f_02308280 = particles;
            AetherisCore.get().modules.video.vignette.reset();
            AetherisCore.get().modules.client.menuOpacity.reset();
            if (Replay.session() != null) {
               this.t
                  .check(
                     "Replay: the sky beside an open chest has its own colour",
                     near(this.skyWithChest, this.sky),
                     text(this.skyWithChest) + " with the chest, " + text(this.sky) + " without"
                  );
               this.t
                  .check(
                     "Replay: the controls are there where the HUD was hidden while recording",
                     this.hiddenThen && this.controls > 500 && Math.abs(this.controlsHidden - this.controls) <= this.controls / 5,
                     "hidden then "
                        + this.hiddenThen
                        + ", "
                        + this.controlsHidden
                        + " points of the Export button, "
                        + this.controls
                        + " where the HUD was not hidden"
                  );
               C_30281404 e = this.mc.f_28396371.m_71815087(C_26934808.f_83121517);
               int left = e == null ? -1 : e.m_58936292();
               this.t
                  .check(
                     "Replay: the chunks and entities of that time are there",
                     this.chunksNow() >= this.chunks * 9 / 10 && this.chunks > 0 && Math.abs(this.entitiesNow() - this.entities) <= 3,
                     this.chunksNow() + " chunks, were " + this.chunks + ", " + this.entitiesNow() + " entities, were " + this.entities
                  );
               this.t
                  .check(
                     "Replay: the effect has the time left that it had",
                     this.effectLeft > 0 && Math.abs(left - this.effectLeft) <= 6,
                     left + " ticks, was " + this.effectLeft
                  );
               C_95231345 header = ((GuiPlayerTabOverlayAccessor)this.mc.f_28235293.m_27426891()).aetheris$header();
               this.t
                  .check(
                     "Replay: the text above the player list is the one sent while recording",
                     header != null && "uitest header".equals(header.m_30058393()),
                     String.valueOf(header)
                  );
               this.borderSeen = this.mc.f_26407825.m_03846112().m_42768737();
               this.t.waitMillis(1000L);
            }
         }
      );
      this.step(
         () -> {
            if (Replay.session() != null) {
               double later = this.mc.f_26407825.m_03846112().m_42768737();
               this.t
                  .check(
                     "Replay: the world border is where it was, and stands still while the replay does",
                     Math.abs(this.borderSeen - this.border) < 16.0 && Math.abs(later - this.borderSeen) < 0.01,
                     String.format(Locale.ROOT, "%.1f, was %.1f, a second later %.1f", this.borderSeen, this.border, later)
                  );
            }
         }
      );
      this.look.watch(SHADER);
      this.exportWithoutHud();
      new ExportPanelChecks(this.t).build(() -> this.chestFullAt, SHADER);
      new BlurLookChecks(this.t).build(() -> this.turnsAt + 400L);
      this.export();
      new SizeChecks(this.t).build();
      this.shaderExport(SHADER);
      new PauseChecks(this.t).build(() -> this.bowAt, SHADER);
      this.step(() -> this.t.waitMillis(900L));
      this.step(() -> {
         if (this.mc.f_70816363 instanceof ReplayScreen) {
            ((ReplayScreen)this.mc.f_70816363).testKey(1);
         }

         this.t.waitMillis(300L);
      });
      this.step(
         () -> this.t
            .check(
               "Replay: Esc closes the replay a second after an export",
               Replay.session() == null && !(this.mc.f_70816363 instanceof ReplayScreen),
               String.valueOf(this.mc.f_70816363)
            )
      );
      this.step(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.waitMillis(300L);
      });
      this.look.afterWatching();
      this.open(() -> this.clip, "Replay: the clip opens");
      this.step(() -> {
         this.clipWorld = this.mc.f_26407825;
         this.t.waitMillis(50L);
      });
      this.seek(() -> this.clip == null ? 0L : this.clip.durationMs);
      this.look.clip();
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            if (s != null) {
               this.t
                  .check(
                     "Replay: the world stays the same through the whole clip",
                     this.clipWorld != null && this.mc.f_26407825 == this.clipWorld && s.error() == null,
                     "error " + s.error()
                  );
               double at = this.mc.f_26407825.m_03846112().m_42768737();
               this.t
                  .check(
                     "Replay: the world border at the end of the clip is where it was",
                     this.clipBorder < 950.0 && this.clipBorder > 500.0 && Math.abs(at - this.clipBorder) < 20.0,
                     String.format(Locale.ROOT, "%.1f, was %.1f", at, this.clipBorder)
                  );
               this.t
                  .check(
                     "Replay: the clip has the map and the NPC, and the game took all of its packets",
                     colored(this.mapColors()) > 0 && this.npc() != null && s.failedPackets() == 0,
                     colored(this.mapColors()) + " points drawn, NPC " + this.npc() + ", " + s.failedPackets() + " packets failed"
                  );
               Replay.close();
               this.mc.m_52715402(new C_95462098());
               this.t.waitMillis(300L);
            }
         }
      );
      this.look.takeFileAway(() -> this.clip);
      this.open(() -> this.clip, "Replay: the clip opens without the file of the server's pack");
      this.look.withoutFiles();
      this.step(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.t.waitMillis(300L);
      });
      this.look.putFileBack();
      this.look.afterWatching();
      this.step(
         () -> {
            if (!Boolean.getBoolean("aetheris.uitest.replay.keep")) {
               this.t
                  .check(
                     "Replay: the test's recordings can be deleted",
                     (this.rec == null || RecordingStore.delete(this.rec)) && (this.clip == null || RecordingStore.delete(this.clip)),
                     ""
                  );
            }

            boolean keep = Boolean.getBoolean("aetheris.uitest.replay.keep");

            for (ExportJob j : new ExportJob[]{this.job, keep ? null : this.shaderJob, keep ? null : this.noHudJob}) {
               if (j != null && j.out.isFile() && !j.out.delete()) {
                  this.t.check("Replay: the test's video can be deleted", false, j.out.getName());
               }
            }

            this.look.clean(Boolean.getBoolean("aetheris.uitest.replay.keep"), this.rec);
            this.rs.resetSettings();
         }
      );
   }

   private void playToTheEnd(Supplier<Recording> of, String name, int leastChunks, int leastEntities) {
      this.open(of, name + "opens");
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            s.post(() -> {
               s.setSpeed(8.0);
               s.setPlaying(true);
            });
            this.deadline = System.nanoTime() + 60000000000L;
            this.t.waitMillis(300L);
         }
      });
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            if (s != null) {
               if (s.playing() && s.error() == null && System.nanoTime() < this.deadline) {
                  this.again();
               } else {
                  this.t
                     .check(
                        name + "plays to its end",
                        s.error() == null && s.failedPackets() == 0 && s.position() >= s.duration() && this.mc.f_28396371 != null,
                        s.position() / 1000000L + " of " + s.duration() / 1000000L + " ms, error " + s.error() + ", " + s.failedPackets() + " packets failed"
                     );
                  this.t
                     .check(
                        name + "has seconds, chunks and entities to show",
                        s.duration() >= 4000000000L && this.chunksNow() >= leastChunks && this.entitiesNow() > leastEntities,
                        s.duration() / 1000000L + " ms, " + this.chunksNow() + " chunks, " + this.entitiesNow() + " entities with the player"
                     );
                  Replay.close();
                  this.mc.m_52715402(new C_95462098());
                  this.t.waitMillis(300L);
               }
            }
         }
      );
   }

   private void open(Supplier<Recording> which, String name) {
      this.step(() -> {
         this.opened = false;
         this.openError = null;
         Recording r = which.get();
         if (r == null) {
            this.openError = "no recording";
         } else {
            Replay.openAsync(r, p -> {}, err -> {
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
            this.again();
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
            this.deadline = System.nanoTime() + 20000000000L;
            this.t.waitMillis(150L);
         }
      });
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null && (s.catchingUp() || this.mc.f_26407825 == null) && System.nanoTime() < this.deadline) {
            this.again();
         }
      });
   }

   private void picture(String shot, Consumer<BufferedImage> to) {
      this.step(() -> this.t.postShotNamed(shot));
      this.step(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null) {
            to.accept(image);
         }
      });
   }

   private static int[] sky(BufferedImage image) {
      return rgb(image.getRGB(image.getWidth() * 97 / 100, image.getHeight() * 17 / 100));
   }

   private static int controls(BufferedImage image) {
      return points(image, image.getHeight() * 4 / 5, -9667073);
   }

   private static int points(BufferedImage image, int top, int colour) {
      int[] want = rgb(colour);
      int n = 0;

      for (int y = top; y < image.getHeight(); y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            int[] c = rgb(image.getRGB(x, y));
            if (Math.abs(c[0] - want[0]) <= 3 && Math.abs(c[1] - want[1]) <= 3 && Math.abs(c[2] - want[2]) <= 3) {
               n++;
            }
         }
      }

      return n;
   }

   private static int[] rgb(int c) {
      return new int[]{c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF};
   }

   private static boolean near(int[] a, int[] b) {
      return a != null && b != null && b[2] >= 100 && Math.abs(a[0] - b[0]) <= 4 && Math.abs(a[1] - b[1]) <= 4 && Math.abs(a[2] - b[2]) <= 4;
   }

   private static String text(int[] rgb) {
      return rgb == null ? "no picture" : rgb[0] + "," + rgb[1] + "," + rgb[2];
   }

   private void chest(String name, int inChest, int taken) {
      ReplaySession s = Replay.session();
      if (s != null) {
         int own = 0;

         for (C_88708284 i : this.mc.f_28396371.f_29439708.f_35249023) {
            if (i != null && i.m_23235460() == C_97448347.f_74174800) {
               own += i.f_60602012;
            }
         }

         Object screen = s.containerScreen();
         int there = screen instanceof C_87711245 ? count(((C_87711245)screen).f_76651046.m_89372629(0).m_96527510()) : -1;
         this.t.check(name, there == inChest && own == taken, "screen " + screen + ", " + there + " in the chest, " + own + " taken");
      }
   }

   private void exportWithoutHud() {
      File shot = new File(new File(this.mc.f_25803373, "screenshots"), "uitest-look-export-no-hud.png");
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            Files.deleteIfExists(shot.toPath());
            this.rs.advanced.set(true);
            this.rs.customFps.set(60.0);
            this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
            this.rs.hud.set(RecordingSettings.Hud.HIDDEN);
            this.noHudRenders = 0;
            this.noHudPanel = Integer.MAX_VALUE;
            this.noHudHidden = true;
            ExportJob.testPixels = (rgba, bytes) -> {
               this.noHudHidden = this.noHudHidden & this.mc.f_58088711.f_06955029;
               BufferedImage image = PauseChecks.image(rgba, this.mc.f_31800787, this.mc.f_74192110);
               this.noHudPanel = Math.min(this.noHudPanel, points(image, 0, 13027014));
               if (++this.noHudRenders == 5) {
                  try {
                     ImageIO.write(image, "png", shot);
                  } catch (IOException var6) {
                     this.t.check("Replay: a picture of the video can be written", false, var6.toString());
                  }
               }
            };
            String err = s.startExport(this.chestFullAt * 1000000L, this.chestFullAt * 1000000L + 500000000L);
            this.noHudJob = s.export();
            this.t.check("Replay: an export without the HUD starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 60000000000L;
         }
      });
      this.step(
         () -> {
            if (this.noHudJob != null && (this.noHudJob.active() || this.noHudJob.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
               this.again();
            } else {
               ExportJob.testPixels = null;
               if (this.noHudJob != null) {
                  this.t
                     .check(
                        "Replay: a video without the HUD shows the chest that is open",
                        this.noHudHidden
                           && this.noHudRenders == 30
                           && this.noHudPanel > 5000
                           && this.noHudJob.state() == ExportJob.State.DONE
                           && this.noHudJob.frames() == 30,
                        "HUD hidden "
                           + this.noHudHidden
                           + ", at least "
                           + this.noHudPanel
                           + " points of the chest's panel in each of "
                           + this.noHudRenders
                           + " renders, "
                           + this.noHudJob.state()
                           + ", "
                           + this.noHudJob.frames()
                           + "/"
                           + this.noHudJob.total()
                           + " frames, error "
                           + this.noHudJob.error()
                     );
                  this.rs.advanced.reset();
                  this.rs.customFps.reset();
                  this.rs.hud.reset();
                  this.t.waitMillis(200L);
               }
            }
         }
      );
   }

   private void export() {
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            if (s != null) {
               this.t.check("Replay: the game took all of the recording's packets", s.failedPackets() == 0, s.failedPackets() + " failed");
               this.rs.frameRate.set(RecordingSettings.FrameRate.FPS960);
               this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
               C_76792751 gs = this.mc.f_58088711;
               this.vsyncBefore = gs.f_70387569;
               gs.f_70387569 = true;
               String err = s.startExport(1000000000L, 2000000000L);
               this.job = s.export();
               this.t.check("Replay: an export starts", err == null, String.valueOf(err));
               boolean off = !gs.f_70387569;
               gs.m_18664673();
               List<String> saved = Files.readAllLines(new File(this.mc.f_25803373, "options.txt").toPath());
               this.t
                  .check(
                     "Replay: options saved during an export have the player's VSync, and the export goes on without it",
                     off && !gs.f_70387569 && saved.contains("enableVsync:true"),
                     "off " + off + ", now " + gs.f_70387569
                  );
               this.deadline = System.nanoTime() + 60000000000L;
               this.t.waitMillis(100L);
            }
         }
      );
      this.step(
         () -> {
            if (this.job != null) {
               if (this.job.frames() < 20 && this.job.active() && System.nanoTime() < this.deadline) {
                  this.t.stepIndex--;
                  this.t.waitMillis(5L);
               } else {
                  this.t
                     .check(
                        "Replay: the window can be minimised during the export",
                        this.job.active() && ArcFrame.minimise(true),
                        this.job.state() + ", " + this.job.frames() + " frames"
                     );
                  this.t.waitMillis(400L);
               }
            }
         }
      );
      this.step(() -> {
         this.framesDown = this.job == null ? 0 : this.job.frames();
         this.t.waitMillis(1200L);
      });
      this.step(
         () -> {
            if (this.job != null) {
               int now = this.job.frames();
               this.t
                  .check(
                     "Replay: the export goes on while the window is minimised",
                     now > this.framesDown || now == this.job.total(),
                     this.job.state() + ", " + this.framesDown + " frames, 1.2 s later " + now
                  );
               ArcFrame.minimise(false);
               this.deadline = System.nanoTime() + 120000000000L;
               this.t.waitMillis(300L);
            }
         }
      );
      this.step(
         () -> {
            if (this.job != null) {
               if ((this.job.active() || this.job.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
                  this.again();
               } else {
                  this.t
                     .check(
                        "Replay: the export has all of its frames",
                        this.job.state() == ExportJob.State.DONE && this.job.frames() == 960 && this.job.out.length() > 1000L,
                        this.job.state()
                           + ", "
                           + this.job.frames()
                           + "/"
                           + this.job.total()
                           + " frames, "
                           + this.job.out.length()
                           + " bytes, error "
                           + this.job.error()
                     );
                  this.t.check("Replay: VSync is back after the export", this.mc.f_58088711.f_70387569, "");
                  this.mc.f_58088711.f_70387569 = this.vsyncBefore;
               }
            }
         }
      );
   }

   private void shaderExport(String pack) {
      if (!pack.isEmpty()) {
         double speed = 0.5;
         int fps = 60;
         this.step(() -> {
            ReplaySession s = Replay.session();
            if (s != null && Shaders.supported()) {
               this.rs.advanced.set(true);
               this.rs.customFps.set(fps);
               this.rs.videoSize.set(RecordingSettings.VideoSize.P1080);
               this.rs.speed.set(speed);
               this.rs.blurMode.set(RecordingSettings.BlurMode.MOTION_BLUR);
               this.rs.blurSamples.set(8.0);
               this.packBefore = Shaders.selected();
               Shaders.select(pack);
               String err = s.startExport(this.bowAt * 1000000L - 500000000L, this.bowAt * 1000000L + 500000000L);
               this.shaderJob = s.export();
               this.t.check("Replay: an export with a shader pack starts", err == null, String.valueOf(err));
               this.deadline = System.nanoTime() + 120000000000L;
               this.t.waitMillis(100L);
            }
         });
         this.step(() -> {
            if (this.shaderJob != null && this.shaderJob.frames() < 5 && this.shaderJob.active() && System.nanoTime() < this.deadline) {
               this.again();
            } else {
               if (this.shaderJob != null && this.mc.f_70816363 instanceof ReplayScreen) {
                  ((ReplayScreen)this.mc.f_70816363).testKey(1);
               }

               this.t.waitMillis(400L);
            }
         });
         this.step(
            () -> {
               if (this.shaderJob != null) {
                  this.shaderFrames = this.shaderJob.frames();
                  this.shaderSeconds = Shaders.testSeconds();
                  this.t
                     .check(
                        "Replay: an export with a shader pack can be paused",
                        this.shaderJob.state() == ExportJob.State.PAUSED,
                        this.shaderJob.state() + ", " + this.shaderFrames + "/" + this.shaderJob.total() + " frames"
                     );
                  if (this.shaderJob.state() == ExportJob.State.PAUSED) {
                     ((ReplayScreen)this.mc.f_70816363).testKey(1);
                  }

                  this.shaderLowest = Double.MAX_VALUE;
                  this.shaderSettles = this.shaderJob.settles();
               }
            }
         );
         this.step(
            () -> {
               if (this.shaderJob != null) {
                  if (Shaders.testSeconds() < this.shaderLowest) {
                     this.shaderLowest = Shaders.testSeconds();
                     this.framesAtLowest = this.shaderJob.frames();
                  }

                  if (this.shaderJob.frames() < this.shaderFrames + 2 && this.shaderJob.active() && System.nanoTime() < this.deadline) {
                     this.t.stepIndex--;
                     this.t.waitMillis(1L);
                  } else {
                     this.t
                        .check(
                           "Replay: the effects of the shader pack settle again before the video goes on after a pause",
                           this.shaderJob.settles() > this.shaderSettles
                              && this.shaderLowest < this.shaderSeconds - 1.0
                              && this.framesAtLowest == this.shaderFrames
                              && this.shaderJob.frames() >= this.shaderFrames + 2,
                           String.format(
                              Locale.ROOT,
                              "in the pause frame %d, the pack's time %.3f s; its lowest after it %.3f s at frame %d; %d renders to settle before the pause, %d after it; %s, %d/%d frames",
                              this.shaderFrames,
                              this.shaderSeconds,
                              this.shaderLowest,
                              this.framesAtLowest,
                              this.shaderSettles,
                              this.shaderJob.settles() - this.shaderSettles,
                              this.shaderJob.state(),
                              this.shaderJob.frames(),
                              this.shaderJob.total()
                           )
                        );
                     this.shaderFrames = this.shaderJob.frames();
                     this.shaderSeconds = Shaders.testSeconds();
                     this.t.waitMillis(1000L);
                  }
               }
            }
         );
         this.step(
            () -> {
               if (this.shaderJob != null) {
                  int frames = this.shaderJob.frames() - this.shaderFrames;
                  double went = Shaders.testSeconds() - this.shaderSeconds;
                  this.t
                     .check(
                        "Replay: the pack's time goes on with the video, at the speed of the recording in it",
                        Shaders.active() && frames > 0 && Math.abs(went - frames * speed / fps) < 2.0 * speed / fps,
                        String.format(
                           Locale.ROOT, "%d frames, %.4f s, expected %.4f s, %s %s", frames, went, frames * speed / fps, this.shaderJob.state(), Shaders.status
                        )
                     );
               }
            }
         );
         this.step(
            () -> {
               if (this.shaderJob != null) {
                  if ((this.shaderJob.active() || this.shaderJob.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
                     this.again();
                  } else {
                     this.t
                        .check(
                           "Replay: the export with a shader pack has all of its frames",
                           this.shaderJob.state() == ExportJob.State.DONE && this.shaderJob.frames() == (int)(fps / speed) && Shaders.active(),
                           this.shaderJob.state()
                              + ", "
                              + this.shaderJob.frames()
                              + "/"
                              + this.shaderJob.total()
                              + " frames, "
                              + this.shaderJob.out.length()
                              + " bytes, error "
                              + this.shaderJob.error()
                        );
                     Shaders.select(this.packBefore);
                     this.t.waitMillis(300L);
                  }
               }
            }
         );
      }
   }
}
