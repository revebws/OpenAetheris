package dev.aetheris.mc189.uitest;

import dev.aetheris.core.Module;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudFaults;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.ServersScreen;
import dev.aetheris.mc189.gui.WorldsScreen;
import dev.aetheris.replay.RecordingStore;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_01827895;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_08489468;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_20396934;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_23730550;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_26792765;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_29515286;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_35876374;
import net.minecraft.unmapped.C_37334942;
import net.minecraft.unmapped.C_37565076;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_44722841;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_52156807;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_53729405;
import net.minecraft.unmapped.C_55778845;
import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_64676926;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_75191757;
import net.minecraft.unmapped.C_78776045;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82846635;
import net.minecraft.unmapped.C_84972798;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_86826670;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88375837;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_95807626;
import net.minecraft.unmapped.C_96959155;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class FreezeChecks {
   private static final String NO_ADDRESS = "mc..example.net";
   private static final String DYING = "aetheris-uitest-dies";
   private static final String NAME = "Aetheris UI test";
   private static final int HELMET = 5;
   private static final int WINDOW = 99;
   private static final int SLEEPER = 1900000000;
   private static final int HORSE = 1900000001;
   private final UiTestController t;
   private final String world;
   private final String server;
   private final Minecraft mc = Minecraft.m_20213497();
   private long deadline;
   private String said;
   private int listed;
   private final WaitChecks waits;

   FreezeChecks(UiTestController t, String world, String server) {
      this.t = t;
      this.world = world;
      this.server = server;
      this.waits = new WaitChecks(t, this);
   }

   void tick(long millis, FreezeChecks.Action action) {
      this.t.steps.add(() -> {
         this.t.tickAction = () -> {
            try {
               action.run();
            } catch (RuntimeException var2) {
               throw var2;
            } catch (Exception var3) {
               throw new IllegalStateException(var3);
            }
         };
         this.deadline = System.nanoTime() + 60000000000L;
         this.t.waitTicks(2);
         this.t.waitMillis(millis);
      });
   }

   void until(FreezeChecks.Condition condition) {
      this.t.steps.add(() -> {
         if (!condition.met() && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(100L);
         }
      });
   }

   private void leave() {
      if (this.mc.f_26407825 != null) {
         this.mc.f_26407825.m_99760164();
      }

      this.mc.m_85741928(null);
      this.mc.m_52715402(new C_95462098());
   }

   void build() {
      this.tick(500L, this::leave);
      this.addresses();
      this.description();
      this.recordings();
      this.worldInUse();
      this.worldThatDies();
      this.waits.title();
      this.server();
   }

   private void addresses() {
      this.tick(200L, () -> {
         ServersScreen s = new ServersScreen(new C_95462098());
         this.mc.m_52715402(s);
         this.said = s.testDirect("mc..example.net");
      });
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: Direct connect refuses an address that is none",
                  this.said != null && this.mc.f_70816363 instanceof ServersScreen,
                  this.said + ", screen " + this.mc.f_70816363
               )
         );
      this.tick(200L, () -> this.said = ((ServersScreen)this.mc.f_70816363).testJoin("mc..example.net"));
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: Join on a stored server with such an address says so",
                  this.said != null && this.mc.f_70816363 instanceof ServersScreen,
                  this.said + ", screen " + this.mc.f_70816363
               )
         );
      this.tick(1000L, () -> this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, new C_91543234("Aetheris UI test", "mc..example.net", false))));
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: the game's own connect screen says that there is no such server",
                  this.mc.f_70816363 instanceof C_19869088,
                  String.valueOf(this.mc.f_70816363)
               )
         );
   }

   private void description() {
      this.tick(200L, () -> {
         ServersScreen s = new ServersScreen(new C_95462098());
         this.mc.m_52715402(s);
         s.testAdd("Aetheris UI test", this.server);
         this.listed = s.serverCount() - 1;
         this.t.longestFrame = 0L;
      });
      this.until(() -> this.mc.f_70816363 instanceof ServersScreen s && lines(s.serverText(this.listed)) > 1000);
      this.t.steps.add(() -> this.t.waitFrames(30));
      this.t
         .steps
         .add(
            () -> {
               int lines = this.mc.f_70816363 instanceof ServersScreen s ? lines(s.serverText(this.listed)) : -1;
               this.t
                  .check(
                     "Freezes: the server list shows a description of thousands of lines",
                     lines > 1000,
                     lines + " lines, longest frame " + this.t.longestFrame / 1000000L + " ms"
                  );
               this.t.shotAfter("uitest-freeze-description.png", 3);
            }
         );
      this.tick(200L, () -> {
         this.t.core.modules.client.clientMenus.set(false);
         this.mc.m_52715402(new C_84978437(new C_95462098()));
         this.t.longestFrame = 0L;
      });
      this.t.steps.add(() -> this.t.waitMillis(4000L));
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: the game's own server list shows it too",
                  this.mc.f_70816363 != null && this.mc.f_70816363.getClass() == C_84978437.class,
                  this.mc.f_70816363 + ", longest frame " + this.t.longestFrame / 1000000L + " ms"
               )
         );
      this.tick(200L, () -> {
         this.t.core.modules.client.clientMenus.reset();
         this.mc.m_52715402(new C_95462098());
         C_57884255 list = new C_57884255(this.mc);

         for (int i = list.m_39715249() - 1; i >= 0; i--) {
            if ("Aetheris UI test".equals(list.m_74634226(i).f_20279990)) {
               list.m_32776688(i);
            }
         }

         list.m_50190931();
      });
   }

   private static int lines(String text) {
      return text == null ? 0 : (int)text.chars().filter(c -> c == 10).count();
   }

   private void recordings() {
      this.tick(500L, () -> {
         RecordingSettings rs = this.t.core.modules.recording;
         rs.mode.set(RecordingSettings.Mode.MANUAL);
         rs.key.set(-97);
         this.mc.m_52715402(new AetherisScreen(new C_95462098(), AetherisScreen.Page.RECORDINGS));
      });
      this.t.steps.add(() -> this.t.waitFrames(20));
      this.t
         .steps
         .add(
            () -> {
               int there = RecordingStore.list().size();
               this.t
                  .check(
                     "Freezes: the recordings page opens with a mouse button as the key",
                     this.mc.f_70816363 instanceof AetherisScreen && there == 0,
                     this.mc.f_70816363 + ", " + there + " recordings (the page names the key while there is none)"
                  );
               this.t.shotAfter("uitest-freeze-recordings.png", 3);
            }
         );
      this.tick(200L, () -> {
         this.t.core.modules.recording.mode.reset();
         this.t.core.modules.recording.key.reset();
      });
   }

   private void worldInUse() {
      this.tick(300L, () -> {
         WorldsScreen s = new WorldsScreen(new C_95462098());
         this.mc.m_52715402(s);
         File session = new File(this.mc.f_25803373, "saves/" + this.world + "/session.lock");

         try (
            RandomAccessFile held = new RandomAccessFile(session, "rw");
            FileLock lock = held.getChannel().lock();
         ) {
            this.said = s.testPlay(this.world) + (lock.isValid() ? "" : ", not locked");
         }
      });
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Freezes: a world that another program holds is not opened, and the list says why",
                     "Can't open world".equals(this.said) && this.mc.f_26407825 == null && this.mc.f_70816363 instanceof WorldsScreen,
                     this.said + ", screen " + this.mc.f_70816363
                  );
               this.t.shotAfter("uitest-freeze-world.png", 3);
            }
         );
   }

   private void worldThatDies() {
      this.tick(
         200L,
         () -> {
            this.mc.m_98129977().m_45678673("aetheris-uitest-dies");
            C_08489468 files = this.mc.m_98129977().m_46878601("aetheris-uitest-dies", false);
            files.m_22438379(new C_64676926(new C_06007608(1L, C_36868821.f_11202516, false, false, C_61837504.f_74160535), "aetheris-uitest-dies"));
            files.m_69780808();
            C_79370641 objectives = new C_79370641();

            for (int i = 0; i < 2; i++) {
               C_74087615 o = new C_74087615();
               o.m_91017064("Name", "twice");
               o.m_91017064("CriteriaName", "dummy");
               o.m_91017064("DisplayName", "twice");
               o.m_91017064("RenderType", "integer");
               objectives.m_43125067(o);
            }

            C_74087615 data = new C_74087615();
            data.m_21770494("Objectives", objectives);
            C_74087615 root = new C_74087615();
            root.m_21770494("data", data);
            File folder = new File(this.mc.f_25803373, "saves/aetheris-uitest-dies/data");
            folder.mkdirs();

            try (FileOutputStream out = new FileOutputStream(new File(folder, "scoreboard.dat"))) {
               C_08565163.m_39608025(root, out);
            }

            long var18 = System.nanoTime();
            this.mc.m_16362034("aetheris-uitest-dies", "aetheris-uitest-dies", null);
            long millis = (System.nanoTime() - var18) / 1000000L;
            Field report = Minecraft.class.getDeclaredField("crashReporter");
            report.setAccessible(true);
            C_95807626 left = (C_95807626)report.get(this.mc);
            report.set(this.mc, null);
            Field crashed = Minecraft.class.getDeclaredField("hasCrashed");
            crashed.setAccessible(true);
            crashed.set(this.mc, false);
            Throwable cause = left == null ? null : left.m_85844861();
            this.t
               .check(
                  "Freezes: a world whose server ends while it starts leads to the crash report",
                  cause != null && String.valueOf(cause.getMessage()).contains("already exists"),
                  "after " + millis + " ms: " + cause
               );
            this.leave();
            this.mc.m_98129977().m_45678673("aetheris-uitest-dies");
         }
      );
   }

   private void server() {
      this.tick(500L, () -> this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, new C_91543234("Aetheris UI test", this.server, false))));
      this.until(() -> this.mc.f_26407825 != null && this.mc.f_28396371 != null && this.mc.f_70816363 == null);
      this.faultyElement();
      this.teamColour();
      this.missingBed();
      this.spawnersAndHorse();
      this.villager();
      this.pages();
      this.weather();
      this.heads("without any texture data", "");
      this.heads("with texture data that is none", Base64.getEncoder().encodeToString("{\"textures\":{\"SKIN\":null}}".getBytes(StandardCharsets.UTF_8)));
      this.waits.server();
      this.unknownItems();
      this.numbers();
      this.moreNumbers();
      this.tick(500L, () -> {
         this.mc.f_58088711.f_33865429 = 0;
         this.leave();
      });
   }

   private void faultyElement() {
      final int[] drawn = new int[1];
      final boolean[] over = new boolean[1];
      HudModule faulty = new HudModule("uitest_faulty", "Faulty", "", true, Anchor.TOP_LEFT, 0.3F, 0.3F) {
         @Override
         public void update(HudCanvas canvas) {
            this.getElement().setSize(20.0F, 10.0F);
         }

         @Override
         public void draw(HudCanvas canvas) {
            if (!over[0]) {
               drawn[0]++;
               canvas.beginRects();
               canvas.fillRect(0.0F, 0.0F, 20.0F, 10.0F, -65536);
               throw new IllegalStateException("a fault of the self-test");
            }
         }
      };
      this.tick(1000L, () -> AetherisClient.core().modules.register(faulty));
      this.t.steps.add(() -> this.t.shot("uitest-hud-fault.png"));
      this.t
         .steps
         .add(
            () -> {
               faulty.setEnabled(false);
               this.check(
                  "a HUD element that throws an exception is left out and the others stay",
                  drawn[0] == 1 && HudFaults.names().equals(List.of("Faulty")),
                  "drawn " + drawn[0] + " times, left out " + HudFaults.names()
               );
               HudFaults.clear();
               over[0] = true;
            }
         );
   }

   private void teamColour() {
      this.tick(1000L, () -> this.send(new C_05062620(), b -> {
         b.m_67283893("uitest");
         b.writeByte(0);
         b.m_67283893("uitest");
         b.m_67283893("");
         b.m_67283893("");
         b.writeByte(0);
         b.m_67283893("always");
         b.writeByte(16);
         b.m_33842999(1);
         b.m_67283893(this.mc.f_28396371.m_98997855());
      }));
      this.t
         .steps
         .add(
            () -> {
               C_97595263 team = this.mc.f_26407825 == null ? null : this.mc.f_26407825.m_63054104().m_42132668(this.mc.f_28396371.m_98997855());
               this.check(
                  "the overlay goes on with a team colour the game does not know",
                  team != null && team.m_88062935() == C_49122968.f_97748739,
                  "team " + (team == null ? null : team.m_76154159() + ", " + team.m_88062935())
               );
            }
         );
   }

   private void missingBed() {
      UUID id = UUID.nameUUIDFromBytes("aetheris-uitest-sleeper".getBytes(StandardCharsets.UTF_8));
      C_32594356[] at = new C_32594356[1];
      this.tick(1500L, () -> {
         this.mc.f_58088711.f_33865429 = 0;
         this.mc.f_28396371.f_03549461 = 20.0F;
         at[0] = new C_32594356(this.mc.f_28396371).m_24883721(this.mc.f_28396371.m_84238342(), 3);
         this.send(new C_70759607(), b -> {
            b.m_33842999(0);
            b.m_33842999(1);
            b.m_68229041(id);
            b.m_67283893("uitest_sleeper");
            b.m_33842999(0);
            b.m_33842999(0);
            b.m_33842999(50);
            b.writeBoolean(true);
            b.m_67283893("{\"translate\":\"%d\"}");
         });
         this.send(new C_18608044(), b -> {
            b.m_33842999(1900000000);
            b.m_68229041(id);
            b.writeInt(at[0].m_32364273() * 32 + 16);
            b.writeInt(at[0].m_62825721() * 32);
            b.writeInt(at[0].m_23514936() * 32 + 16);
            b.writeByte(0);
            b.writeByte(0);
            b.writeShort(30000);
            b.writeByte(127);
         });
         this.block(at[0], C_81592558.m_63461719(C_53524147.f_43394770) << 4 | 8);
         C_23708450.m_57566831(this.mc.f_58088711.f_34423269.m_31350030(), true);
      });
      this.t
         .steps
         .add(
            () -> {
               this.t.shotAfter("uitest-freeze-names.png", 3);
               this.check(
                  "a name nobody can read is in the player list",
                  this.mc.m_55181026() != null && this.mc.m_55181026().m_00890679(id) != null && this.mc.f_58088711.f_34423269.m_70603120(),
                  "list held open"
               );
            }
         );
      this.tick(1000L, () -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_34423269.m_31350030(), false);
         this.send(new C_29515286(), b -> {
            b.m_33842999(1900000000);
            b.m_43718714(at[0]);
         });
      });
      this.tick(1500L, () -> this.block(at[0], 0));
      this.t
         .steps
         .add(
            () -> {
               C_40996800 sleeper = this.mc.f_26407825 != null && this.mc.f_26407825.m_99124674(1900000000) instanceof C_40996800 p ? p : null;
               this.check(
                  "a player whose bed is gone is drawn",
                  sleeper != null
                     && sleeper.m_18110524()
                     && sleeper.m_68650840() == null
                     && this.mc.f_26407825.m_77852500(at[0]).m_41958956() == C_53524147.f_11276734,
                  String.valueOf(sleeper)
               );
               this.t.shotAfter("uitest-freeze-bed.png", 3);
            }
         );
      this.tick(500L, () -> {
         this.send(new C_97598839(), b -> {
            b.m_33842999(1);
            b.m_33842999(1900000000);
         });
         this.send(new C_70759607(), b -> {
            b.m_33842999(4);
            b.m_33842999(1);
            b.m_68229041(id);
         });
      });
   }

   private void block(C_32594356 at, int state) throws IOException, IllegalAccessException {
      this.send(new C_92666871(), b -> {
         b.m_43718714(at);
         b.m_33842999(state);
      });
   }

   private void spawnersAndHorse() {
      C_32594356[] at = new C_32594356[2];
      this.tick(1500L, () -> {
         C_28786548 ahead = this.mc.f_28396371.m_84238342();
         at[0] = new C_32594356(this.mc.f_28396371).m_24883721(ahead, 3).m_39481470(ahead.m_30207776());
         at[1] = at[0].m_24883721(ahead.m_85115006(), 2);

         for (int i = 0; i < 2; i++) {
            C_32594356 spawner = at[i];
            C_74087615 tag = new C_74087615();
            tag.m_91017064("EntityId", i == 0 ? "Painting" : "ItemFrame");
            if (i == 1) {
               tag.m_21770494("SpawnData", new C_74087615());
            }

            this.block(spawner, C_81592558.m_63461719(C_53524147.f_07130137) << 4);
            this.send(new C_01827895(), b -> {
               b.m_43718714(spawner);
               b.writeByte(1);
               b.m_71567793(tag);
            });
         }

         this.send(new C_78776045(), b -> {
            b.m_33842999(1900000001);
            b.writeByte(100);
            b.writeInt((int)(this.mc.f_28396371.f_78826675 + ahead.m_48689500() * 5) * 32);
            b.writeInt((int)this.mc.f_28396371.f_31030949 * 32);
            b.writeInt((int)(this.mc.f_28396371.f_97691941 + ahead.m_22521050() * 5) * 32);
            b.writeZero(9);
            b.writeByte(86);
            b.writeInt(-1);
            b.writeByte(127);
         });
      });
      this.t
         .steps
         .add(
            () -> {
               this.check(
                  "spawners of paintings and item frames and a horse with odd armour are drawn",
                  this.mc.f_26407825 != null
                     && this.mc.f_26407825.m_40611090(at[0]) instanceof C_82846635
                     && this.mc.f_26407825.m_40611090(at[1]) instanceof C_82846635
                     && this.mc.f_26407825.m_99124674(1900000001) instanceof C_44722841,
                  "both spawners and the horse are there"
               );
               this.t.shotAfter("uitest-freeze-spawners.png", 3);
            }
         );
      this.tick(300L, () -> {
         this.block(at[0], 0);
         this.block(at[1], 0);
         this.send(new C_97598839(), b -> {
            b.m_33842999(1);
            b.m_33842999(1900000001);
         });
      });
   }

   private void villager() {
      this.tick(1000L, () -> {
         this.window("minecraft:villager", "\"uitest\"", 0);
         this.trades(C_98888256.m_18004261(C_97448347.f_23360342), 3);
      });
      this.tick(1000L, () -> {
         for (int i = 0; i < 2; i++) {
            this.next();
         }
      });
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: the villager's page is at its last trade",
                  this.mc.f_70816363 instanceof C_86826670 && this.trade() == 2,
                  this.mc.f_70816363 + ", trade " + this.trade()
               )
         );
      this.tick(1000L, () -> this.trades(30000, 1));
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Freezes: a shorter list of trades shows its last one",
                     this.mc.f_70816363 instanceof C_86826670 && this.trade() == 0,
                     this.mc.f_70816363 + ", trade " + this.trade()
                  );
               this.t.shotAfter("uitest-freeze-trades.png", 3);
            }
         );
      this.tick(300L, this::closePage);
   }

   private void trades(int item, int count) throws IOException, IllegalAccessException {
      this.send(new C_96959155(), b -> {
         b.m_67283893("MC|TrList");
         b.writeInt(99);
         b.writeByte(count);

         for (int i = 0; i < count; i++) {
            for (int k = 0; k < 2; k++) {
               b.writeShort(item);
               b.writeByte(1 + i);
               b.writeShort(0);
               b.m_71567793(null);
            }

            b.writeBoolean(false);
            b.writeBoolean(false);
            b.writeInt(0);
            b.writeInt(7);
         }
      });
   }

   private void next() throws ReflectiveOperationException {
      if (this.mc.f_70816363 instanceof C_86826670) {
         Field button = C_86826670.class.getDeclaredField("nextButton");
         button.setAccessible(true);
         Method click = C_86826670.class.getDeclaredMethod("actionPerformed", C_85125467.class);
         click.setAccessible(true);
         click.invoke(this.mc.f_70816363, button.get(this.mc.f_70816363));
      }
   }

   private int trade() {
      if (!(this.mc.f_70816363 instanceof C_86826670)) {
         return -1;
      } else {
         try {
            Field trade = C_86826670.class.getDeclaredField("selectedMerchantRecipe");
            trade.setAccessible(true);
            return trade.getInt(this.mc.f_70816363);
         } catch (ReflectiveOperationException var2) {
            throw new IllegalStateException(var2);
         }
      }
   }

   private void pages() {
      this.tick(1000L, () -> {
         this.window("minecraft:beacon", "\"uitest\"", 1);

         for (int[] value : new int[][]{{0, 4}, {1, 200}}) {
            this.send(new C_84972798(), b -> {
               b.writeByte(99);
               b.writeShort(value[0]);
               b.writeShort(value[1]);
            });
         }
      });
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: the page of a beacon with an unknown effect opens", this.mc.f_70816363 instanceof C_55778845, String.valueOf(this.mc.f_70816363)
               )
         );
      this.tick(1000L, () -> {
         this.closePage();
         this.window("minecraft:enchanting_table", "null", 0);
      });
      this.t
         .steps
         .add(
            () -> this.t
               .check("Freezes: the enchanting page opens without a title", this.mc.f_70816363 instanceof C_88375837, String.valueOf(this.mc.f_70816363))
         );
      this.tick(300L, this::closePage);
   }

   private void weather() {
      long[] time = new long[1];
      C_28105876[] biome = new C_28105876[1];
      this.tick(1500L, () -> {
         time[0] = this.mc.f_26407825.m_08839739();
         biome[0] = this.mc.f_26407825.m_25174963(new C_32594356(this.mc.f_28396371));
         field(C_28105876.class, "enableRain").setBoolean(biome[0], false);
         C_32594356 at = this.mc.f_26407825.m_84569052();
         this.mc.f_28396371.m_83442988("/time set 6000");
         this.mc.f_28396371.m_83442988("/tp " + at.m_32364273() + " " + Math.round(this.mc.f_28396371.f_31030949) + " " + at.m_23514936() + " 0 -20");
         this.mc.f_58088711.f_06955029 = true;
      });

      for (float[] w : new float[][]{
         {0.0F, 0.0F}, {2.0F, 0.0F}, {5.0F, 0.0F}, {20.0F, 0.0F}, {1000000.0F, 0.0F}, {2.0F, 2.0F}, {5.0F, 5.0F}, {20.0F, 20.0F}, {1000000.0F, 1000000.0F}
      }) {
         String name = "rain-" + (int)w[0] + "-thunder-" + (int)w[1];
         this.tick(200L, () -> {
            field(C_24384787.class, "cloudTickCounter").setInt(this.mc.f_48619021, 1000);
            this.strength(7, w[0]);
            this.strength(8, w[1]);
         });
         this.t
            .steps
            .add(
               () -> {
                  C_32594356 at = this.mc.f_26407825.m_84569052();
                  this.check(
                     "the sky in weather of a server's strength, " + name,
                     this.mc.f_26407825.m_77661568(1.0F) == w[0]
                        && this.mc.f_26407825.m_10970845(1.0F) == w[1] * w[0]
                        && this.mc.f_26407825.m_08839739() >= 6000L
                        && this.mc.f_28396371.m_84092620(at.m_32364273(), this.mc.f_28396371.f_31030949, at.m_23514936()) < 1.0,
                     "rain "
                        + this.mc.f_26407825.m_77661568(1.0F)
                        + ", thunder x rain "
                        + this.mc.f_26407825.m_10970845(1.0F)
                        + ", time "
                        + this.mc.f_26407825.m_08839739()
                  );
                  this.t.shotAfter("uitest-freeze-weather-" + name + ".png", 3);
               }
            );
      }

      this.tick(300L, () -> {
         this.strength(7, 0.0F);
         this.strength(8, 0.0F);
         field(C_28105876.class, "enableRain").setBoolean(biome[0], true);
         this.mc.f_28396371.m_83442988("/time set " + time[0]);
         this.mc.f_58088711.f_06955029 = false;
      });
      this.tick(100L, () -> this.mc.f_28235293.m_20387035().m_41669221());
   }

   private void strength(int what, float value) throws IOException, IllegalAccessException {
      this.send(new C_35876374(), b -> {
         b.writeByte(what);
         b.writeFloat(value);
      });
   }

   private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
      Field f = owner.getDeclaredField(name);
      f.setAccessible(true);
      return f;
   }

   private void closePage() {
      if (this.mc.f_28396371 != null) {
         this.mc.f_28396371.m_13107648();
      }
   }

   private void window(String page, String title, int slots) throws IOException, IllegalAccessException {
      this.send(new C_37565076(), b -> {
         b.writeByte(99);
         b.m_67283893(page);
         b.m_67283893(title);
         b.writeByte(slots);
      });
   }

   private void heads(String what, String textures) {
      C_32594356[] at = new C_32594356[1];
      String shot = textures.isEmpty() ? "empty" : "broken";
      this.tick(1000L, () -> {
         this.closePage();
         C_74087615 value = new C_74087615();
         value.m_91017064("Value", textures);
         C_79370641 list = new C_79370641();
         list.m_43125067(value);
         C_74087615 properties = new C_74087615();
         properties.m_21770494("textures", list);
         C_74087615 owner = new C_74087615();
         owner.m_91017064("Id", UUID.nameUUIDFromBytes(textures.getBytes(StandardCharsets.UTF_8)).toString());
         owner.m_91017064("Name", "uitest");
         owner.m_21770494("Properties", properties);
         C_74087615 tag = new C_74087615();
         tag.m_21770494("SkullOwner", owner);
         int head = C_98888256.m_18004261(C_97448347.f_53685217);
         this.slot(36 + this.mc.f_28396371.f_29439708.f_13682807, head, 3, tag);
         this.slot(5, head, 3, tag);
         this.mc.f_28396371.f_03549461 = 0.0F;
         at[0] = new C_32594356(this.mc.f_28396371).m_61542932().m_24883721(this.mc.f_28396371.m_84238342(), 2);
         this.send(new C_92666871(), b -> {
            b.m_43718714(at[0]);
            b.m_33842999(C_81592558.m_63461719(C_53524147.f_04109562) << 4 | 1);
         });
         C_74087615 block = new C_74087615();
         block.m_91017064("id", "Skull");
         block.m_20318863("x", at[0].m_32364273());
         block.m_20318863("y", at[0].m_62825721());
         block.m_20318863("z", at[0].m_23514936());
         block.m_41884431("SkullType", (byte)3);
         block.m_21770494("Owner", owner);
         this.send(new C_01827895(), b -> {
            b.m_43718714(at[0]);
            b.writeByte(4);
            b.m_71567793(block);
         });
      });
      this.t
         .steps
         .add(
            () -> {
               C_88708284 held = this.mc.f_28396371 == null ? null : this.mc.f_28396371.m_68650840();
               this.check("a player's head " + what + " is drawn in the hand", isHead(held), String.valueOf(held));
               C_40735137 block = this.mc.f_26407825 == null ? null : this.mc.f_26407825.m_40611090(at[0]);
               this.check(
                  "a player's head " + what + " is drawn as a block",
                  block instanceof C_44755940 skull && skull.m_62884837() != null && skull.m_62884837().getProperties().containsKey("textures"),
                  String.valueOf(block)
               );
               this.t.shotAfter("uitest-freeze-head-" + shot + ".png", 3);
            }
         );
      this.tick(1000L, () -> this.mc.f_58088711.f_33865429 = 2);
      this.t
         .steps
         .add(
            () -> {
               C_88708284 worn = this.mc.f_28396371 == null ? null : this.mc.f_28396371.m_37372558(3);
               this.check(
                  "a player's head " + what + " is drawn on the player who wears it", isHead(worn) && this.mc.f_58088711.f_33865429 == 2, String.valueOf(worn)
               );
               this.t.shotAfter("uitest-freeze-head-" + shot + "-worn.png", 3);
            }
         );
      this.tick(1000L, () -> this.mc.m_52715402(new C_85589673(this.mc.f_28396371)));
      this.tick(200L, () -> {
         this.closePage();
         this.mc.f_58088711.f_33865429 = 0;
      });
      this.t.steps.add(() -> this.check("the inventory opens and closes with a player's head " + what, this.mc.f_28396371 != null, "in the hand and worn"));
   }

   private static boolean isHead(C_88708284 stack) {
      return stack != null && stack.m_23235460() == C_97448347.f_53685217 && stack.m_85981349();
   }

   private void unknownItems() {
      Module armour = this.t.core.modules.get("armor_hud");
      Module heldItem = this.t.core.modules.get("held_item");
      boolean[] there = new boolean[2];
      this.tick(500L, () -> {
         this.closePage();
         armour.setEnabled(true);
         heldItem.setEnabled(true);
         int known = C_98888256.m_18004261(C_97448347.f_53685217);

         for (int slot = 5; slot < 9; slot++) {
            this.slot(slot, known, 0, null);
         }

         this.slot(36 + this.mc.f_28396371.f_29439708.f_13682807, known, 0, null);
         this.slot(20, known, 0, null);
      });
      this.tick(1000L, () -> {
         there[0] = this.mc.f_28396371.m_68650840() != null && this.mc.f_28396371.f_29439708.f_35249023[20] != null;
         there[1] = this.worn() == 4;

         for (int slot = 5; slot < 9; slot++) {
            this.slot(slot, 4000 + slot, 0, null);
         }

         this.slot(36 + this.mc.f_28396371.f_29439708.f_13682807, 30000, 0, null);
         this.slot(20, 32767, 0, null);
      });
      this.t
         .steps
         .add(
            () -> {
               this.check(
                  "items the game does not know are empty slots",
                  there[0] && this.mc.f_28396371 != null && this.mc.f_28396371.m_68650840() == null && this.mc.f_28396371.f_29439708.f_35249023[20] == null,
                  "known items there before: " + there[0]
               );
               this.check(
                  "armour the game does not know is an empty slot",
                  there[1] && this.mc.f_28396371 != null && this.worn() == 0,
                  "known items there before: " + there[1] + ", worn now " + (this.mc.f_28396371 == null ? "?" : this.worn())
               );
            }
         );
      this.tick(1000L, () -> {
         for (int i = 0; i < 4; i++) {
            this.mc.f_28396371.f_29439708.f_52412003[i] = new C_88708284((C_98888256)null, 1, 0);
         }
      });
      this.t
         .steps
         .add(
            () -> {
               this.check(
                  "Armor Status leaves out armour without an item",
                  armour.isEnabled() && this.mc.f_28396371 != null && this.mc.f_28396371.m_37372558(0) != null,
                  "worn while the overlay was drawn"
               );
               this.t.shotAfter("uitest-freeze-armour.png", 3);
            }
         );
      this.tick(500L, () -> {
         for (int i = 0; i < 4; i++) {
            this.mc.f_28396371.f_29439708.f_52412003[i] = null;
         }

         armour.resetSettings();
         armour.setEnabled(false);
         heldItem.setEnabled(false);
      });
   }

   private int worn() {
      int n = 0;

      for (C_88708284 stack : this.mc.f_28396371.f_29439708.f_52412003) {
         n += stack == null ? 0 : 1;
      }

      return n;
   }

   private void numbers() {
      double[] from = new double[1];
      this.tick(3000L, () -> {
         from[0] = this.mc.f_28396371.f_78826675;
         this.t.longestFrame = 0L;
         int self = this.mc.f_28396371.m_27036738();
         this.send(new C_26792765(), b -> {
            b.m_33842999(self);
            b.writeByte(25);
            b.writeByte(0);
            b.m_33842999(200);
            b.writeByte(1);
         });
         this.send(new C_37334942(), b -> {
            b.writeInt(self);
            b.writeInt(self);
            b.writeByte(0);
         });
         this.send(new C_53729405(), b -> {
            b.writeInt(C_53395757.f_08297449.m_95688027());
            b.writeBoolean(false);
            b.writeFloat((float)this.mc.f_28396371.f_78826675);
            b.writeFloat((float)this.mc.f_28396371.f_31030949 + 3.0F);
            b.writeFloat((float)this.mc.f_28396371.f_97691941);

            for (int i = 0; i < 4; i++) {
               b.writeFloat(0.5F);
            }

            b.writeInt(Integer.MAX_VALUE);
         });
         this.send(new C_35876374(), b -> {
            b.writeByte(7);
            b.writeFloat(1000000.0F);
         });
         this.send(new C_04411667(), b -> {
            b.writeFloat((float)this.mc.f_28396371.f_78826675);
            b.writeFloat((float)this.mc.f_28396371.f_31030949);
            b.writeFloat((float)this.mc.f_28396371.f_97691941);
            b.writeFloat(0.0F);
            b.writeInt(0);
            b.writeFloat(1.0E30F);
            b.writeFloat(0.0F);
            b.writeFloat(0.0F);
         });
      });
      this.t
         .steps
         .add(
            () -> this.check(
               "huge numbers, an unknown effect and a player riding himself do not hold the game",
               this.mc.f_28396371 != null
                  && this.mc.f_28396371.m_90679760().isEmpty()
                  && this.mc.f_28396371.f_03824457 == null
                  && this.t.longestFrame < 3000000000L,
               "longest frame "
                  + this.t.longestFrame / 1000000L
                  + " ms, moved "
                  + (this.mc.f_28396371 == null ? 0L : Math.round(this.mc.f_28396371.f_78826675 - from[0]))
                  + " blocks"
            )
         );
   }

   private void moreNumbers() {
      this.tick(3000L, () -> {
         this.t.longestFrame = 0L;
         this.send(new C_35876374(), b -> {
            b.writeByte(3);
            b.writeFloat(0.0F);
         });
         this.absorption(1.0E9F);
         C_32594356 below = new C_32594356(this.mc.f_28396371).m_23145905();
         this.block(below, C_81592558.m_63461719(C_53524147.f_55862445) << 4);
         this.send(new C_20396934(), b -> {
            b.writeInt(2005);
            b.m_43718714(below);
            b.writeInt(Integer.MAX_VALUE);
            b.writeBoolean(false);
         });
         this.send(new C_47185453(), b -> {
            b.m_67283893("{\"translate\":\"%1$s%1$s\",\"with\":[".repeat(40) + "\"a\"" + "]}".repeat(40));
            b.writeByte(0);
         });
      });
      this.t
         .steps
         .add(
            () -> {
               this.check(
                  "a huge absorption, bone meal and a text that never ends do not hold the game",
                  this.mc.f_28396371 != null && this.mc.f_28396371.m_25185826() == 1.0E9F && this.t.longestFrame < 3000000000L,
                  "longest frame " + this.t.longestFrame / 1000000L + " ms"
               );
               this.t.shotAfter("uitest-freeze-hearts.png", 3);
            }
         );
      this.tick(300L, () -> {
         this.absorption(0.0F);
         this.t.longestFrame = 0L;
         this.send(new C_52156807(), b -> {
            b.writeByte(6);
            b.writeFloat(1.0E30F);
            b.writeFloat(0.1F);
         });
      });
      this.tick(150L, () -> C_23708450.m_57566831(this.mc.f_58088711.f_15607202.m_31350030(), true));
      this.tick(1000L, () -> C_23708450.m_57566831(this.mc.f_58088711.f_15607202.m_31350030(), false));
      this.t
         .steps
         .add(
            () -> this.check(
               "a huge flying speed does not hold the game",
               this.mc.f_28396371 != null && this.mc.f_28396371.f_77844715.m_70538752() <= 10.0F && this.t.longestFrame < 3000000000L,
               "longest frame " + this.t.longestFrame / 1000000L + " ms"
            )
         );
   }

   private void absorption(float health) throws IOException, IllegalAccessException {
      this.send(new C_42699272(), b -> {
         b.m_33842999(this.mc.f_28396371.m_27036738());
         b.writeByte(113);
         b.writeFloat(health);
         b.writeByte(127);
      });
   }

   void check(String name, boolean ok, String detail) {
      this.t.check("Freezes: " + name, ok && this.mc.f_26407825 != null && this.mc.f_70816363 == null, detail + ", screen " + this.mc.f_70816363);
   }

   void slot(int slot, int item, int data, C_74087615 tag) throws IOException, IllegalAccessException {
      this.send(new C_75191757(), b -> {
         b.writeByte(0);
         b.writeShort(slot);
         b.writeShort(item);
         b.writeByte(1);
         b.writeShort(data);
         b.m_71567793(tag);
      });
   }

   void send(C_03562565<C_23730550> packet, FreezeChecks.Content content) throws IOException, IllegalAccessException {
      C_04635774 bytes = new C_04635774(Unpooled.buffer());
      content.write(bytes);
      packet.m_13296744(bytes);
      C_88014908 handler = this.mc.m_55181026();
      channel(handler.m_35397109()).eventLoop().execute(() -> packet.m_04853589(handler));
   }

   private static Channel channel(C_05587068 manager) throws IllegalAccessException {
      for (Field f : C_05587068.class.getDeclaredFields()) {
         if (f.getType() == Channel.class) {
            f.setAccessible(true);
            return (Channel)f.get(manager);
         }
      }

      throw new IllegalStateException("no channel");
   }

   interface Action {
      void run() throws Exception;
   }

   interface Condition {
      boolean met();
   }

   interface Content {
      void write(C_04635774 var1) throws IOException;
   }
}
