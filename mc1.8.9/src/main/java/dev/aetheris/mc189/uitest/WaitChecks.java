package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.aetheris.core.NameServerAccess;
import dev.aetheris.mc189.fixes.Outside;
import dev.aetheris.mc189.gui.MenuScreen;
import dev.aetheris.mc189.gui.ServersScreen;
import dev.aetheris.mc189.gui.WorldsScreen;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.BindException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import javax.naming.spi.NamingManager;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_08489468;
import net.minecraft.unmapped.C_09211509;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_44659182;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_51593360;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_64676926;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_70802293.C_70214551;

final class WaitChecks {
   private static final String NAME = "Aetheris UI test";
   private static final String GOING = "aetheris-uitest-delete";
   private static final String LINK = "https://127.0.0.1/aetheris-uitest";
   private static final String HOST = "127.0.0.1";
   private static final int PORT = 25565;
   private static final String RECORD = "localhost.:";
   private static final String LOOKUP = "Aetheris server lookup";
   private static final long FRAME = 500000000L;
   private static final int HELMET = 5;
   private final UiTestController t;
   private final FreezeChecks f;
   private final Minecraft mc = Minecraft.m_20213497();
   private long since;
   private long framesBefore;
   private StandIns.Names names;
   private StandIns.OldServer there;
   private StandIns.OldServer here;
   private File serverList;
   private byte[] serversBefore;
   private RandomAccessFile held;
   private MinecraftServer cacheOf;
   private Object cacheBefore;

   WaitChecks(UiTestController t, FreezeChecks f) {
      this.t = t;
      this.f = f;
   }

   private static boolean inPlace() {
      return StandIns.inPlace(C_85740840.class) && StandIns.inPlace(Outside.class) && StandIns.inPlace(C_44659182.class) && StandIns.inPlace(C_70214551.class);
   }

   void title() {
      if (!inPlace()) {
         this.t
            .steps
            .add(
               () -> this.t
                  .check("Freezes: the stand-ins for browser, file manager, name servers and LAN are there", false, "the checks that need them did not run")
            );
      } else {
         this.t.steps.add(() -> this.t.atFinish = this::putBack);
         this.deleteWorld();
         this.folder();
         this.serverList();
         this.cancel();
         this.record();
      }
   }

   private void deleteWorld() {
      File folder = new File(this.mc.f_25803373, "saves/aetheris-uitest-delete");
      boolean[] on = new boolean[1];
      int[] worlds = new int[1];
      String[] chosen = new String[1];
      this.f.tick(500L, () -> {
         this.mc.m_98129977().m_45678673("aetheris-uitest-delete");
         C_08489468 files = this.mc.m_98129977().m_46878601("aetheris-uitest-delete", false);
         files.m_92317641(new C_64676926(new C_06007608(1L, C_36868821.f_11202516, false, false, C_61837504.f_74160535), "aetheris-uitest-delete"), null);
         files.m_69780808();
         File region = new File(folder, "region");
         region.mkdirs();

         for (int i = 0; i < 3; i++) {
            Files.write(new File(region, "r." + i + ".0.mca").toPath(), new byte[8192]);
         }

         this.mc.m_52715402(new WorldsScreen(new C_95462098()));
      });
      this.t.steps.add(() -> {
         worlds[0] = this.worlds().worldCount();
         this.press(this.worlds().testWorld("aetheris-uitest-delete"));
         this.t.waitFrames(5);
      });
      this.t.steps.add(() -> {
         chosen[0] = this.worlds().selectedWorld();
         if ("aetheris-uitest-delete".equals(chosen[0])) {
            this.press(this.worlds().testFind("Delete"));
         }

         this.t.waitFrames(5);
      });
      this.t.steps.add(() -> {
         on[0] = "aetheris-uitest-delete".equals(this.worlds().selectedWorld()) && "Delete world".equals(this.worlds().testDialog());
         if (on[0]) {
            this.held = new RandomAccessFile(new File(folder, "region/r.1.0.mca"), "rw");
            this.watch();
            this.press(this.worlds().testFind("Delete world"));
            this.t.waitMillis(900L);
         }
      });
      this.t
         .steps
         .add(
            () -> {
               boolean elsewhere = inside("Aetheris delete world", "deleteWorldDirectory");
               this.t
                  .check(
                     "Freezes: the worlds page goes on while a world with an open file is deleted",
                     on[0] && elsewhere && "Delete world".equals(this.worlds().testDialog()) && folder.exists() && this.drew(),
                     "chosen " + chosen[0] + ", on its own thread: " + elsewhere + ", dialog " + this.worlds().testDialog() + ", " + this.timing()
                  );
               this.release();
            }
         );
      this.f.until(() -> this.worlds().testDialog() == null);
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: then the world is gone and the dialog closes",
                  on[0]
                     && !folder.exists()
                     && this.worlds().testDialog() == null
                     && this.worlds().testWorld("aetheris-uitest-delete") == null
                     && this.worlds().worldCount() == worlds[0] - 1
                     && this.drew(),
                  "folder there: "
                     + folder.exists()
                     + ", dialog "
                     + this.worlds().testDialog()
                     + ", worlds "
                     + worlds[0]
                     + " to "
                     + this.worlds().worldCount()
                     + ", "
                     + this.timing()
               )
         );
   }

   private WorldsScreen worlds() {
      return (WorldsScreen)this.mc.f_70816363;
   }

   private void folder() {
      StandIns.Slow program = new StandIns.Slow(false);
      this.t.steps.add(() -> {
         StandIns.open(program);
         this.watch();
         this.press(((MenuScreen)this.mc.f_70816363).testFind("Open saves folder"));
         this.t.waitMillis(1000L);
      });
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Freezes: the menu goes on while the file manager does not answer",
                     program.calls.equals(List.of("Aetheris open outside: open saves")) && this.mc.f_70816363 instanceof WorldsScreen && this.drew(),
                     program.calls + ", " + this.timing()
                  );
               program.answer();
            }
         );
   }

   private void serverList() {
      long[] asking = new long[2];
      this.f.tick(200L, () -> {
         this.names = new StandIns.Names();
         this.there = new StandIns.OldServer(0);
         this.names.answer(this.there.port);

         try {
            this.here = new StandIns.OldServer(25565);
         } catch (BindException var2) {
            this.here = null;
         }

         this.serverList = new File(this.mc.f_25803373, "servers.dat");
         this.serversBefore = this.serverList.exists() ? Files.readAllBytes(this.serverList.toPath()) : null;
         Files.deleteIfExists(this.serverList.toPath());
         ServersScreen s = new ServersScreen(new C_95462098());
         this.mc.m_52715402(s);
         s.testAdd("Aetheris UI test", "127.0.0.1");
         s.testAdd("Aetheris UI test", "127.0.0.1:" + StandIns.closedPort());
      });
      this.t.steps.add(() -> this.t.waitFrames(5));
      this.t.steps.add(this::watch);
      this.f.until(() -> {
         if (inside("Aetheris server lookup", "tryCompatibilityPing")) {
            asking[0] = System.nanoTime();
         }

         return asking[0] != 0L || "Aetheris old server".equals(this.says(0));
      });
      this.f.until(() -> "Aetheris old server".equals(this.says(0)));
      this.t.steps.add(() -> asking[1] = System.nanoTime());
      this.f.until(() -> String.valueOf(this.says(1)).contains("Can't connect"));
      this.t
         .steps
         .add(
            () -> {
               long waited = asking[0] == 0L ? 0L : (asking[1] - asking[0]) / 1000000L;
               this.t
                  .check(
                     "Freezes: the server list goes on while a name server does not answer",
                     waited >= 900L && this.drew(),
                     "the old ping waited " + waited + " ms on its own thread, " + this.timing()
                  );
               this.t
                  .check(
                     "Freezes: both pings of the list go where the server's record says",
                     "Aetheris old server".equals(this.says(0))
                        && this.onlyOurs()
                        && this.there.got.equals(List.of("ping to localhost.:" + this.there.port, "old ping")),
                     "the server got " + this.there.got + " and says \"" + this.says(0) + "\", asked for " + this.names.asked
                  );
               this.t
                  .check(
                     "Freezes: the server list says that nobody listens at a closed port",
                     String.valueOf(this.says(1)).contains("Can't connect"),
                     String.valueOf(this.says(1))
                  );
            }
         );
   }

   private String says(int server) {
      return this.mc.f_70816363 instanceof ServersScreen s && s.serverCount() == 2 ? s.serverText(server) : null;
   }

   private boolean onlyOurs() {
      return !this.names.asked.isEmpty() && Set.of("_minecraft._tcp.127.0.0.1").containsAll(this.names.asked);
   }

   private void cancel() {
      this.f.tick(1000L, () -> {
         this.forget();
         this.names.beSilent();
         this.watch();
         this.join();
      });
      this.t
         .steps
         .add(
            () -> {
               boolean elsewhere = inside("Aetheris server lookup", "getServerAddress");
               this.t
                  .check(
                     "Freezes: the connect screen is there while no name server answers",
                     elsewhere && this.onlyOurs() && this.mc.f_70816363 instanceof C_43496149 && this.drew(),
                     "asked on its own thread: " + elsewhere + ", screen " + this.mc.f_70816363 + ", " + this.timing()
                  );
               this.click(0);
            }
         );
      this.f.until(() -> !inside("Aetheris server lookup", ""));
      this.t.steps.add(() -> this.t.waitMillis(500L));
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: after Cancel the game does not connect",
                  this.mc.f_70816363 instanceof ServersScreen && this.there.got.isEmpty() && (this.here == null || this.here.got.isEmpty()),
                  "screen " + this.mc.f_70816363 + ", the servers got " + this.got()
               )
         );
   }

   private void record() {
      boolean[] library = new boolean[1];
      this.f.tick(500L, () -> {
         library[0] = NamingManager.hasInitialContextFactoryBuilder();
         this.forget();
         this.names.answer(this.there.port);
         this.watch();
         this.join();
      });
      this.f.until(() -> !this.there.got.isEmpty() || this.mc.f_70816363 instanceof C_19869088);
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: Join goes where the server's record says",
                  library[0]
                     && this.onlyOurs()
                     && this.drew()
                     && this.there.got.equals(List.of("join to localhost.:" + this.there.port))
                     && (this.here == null || this.here.got.isEmpty()),
                  "the servers got " + this.got() + ", asked for " + this.names.asked + ", network library in the way: " + library[0] + ", " + this.timing()
               )
         );
      this.f.tick(500L, () -> {
         this.forget();
         if (this.here != null) {
            NameServerAccess.repaired = false;
            this.join();
         }
      });
      this.f.until(() -> this.here == null || !this.here.got.isEmpty() || !this.there.got.isEmpty());
      this.t
         .steps
         .add(
            () -> {
               NameServerAccess.repaired = true;
               String name = "Freezes: without the repair the same Join does not get there";
               if (this.here == null) {
                  this.t.skipped(name, "a server on this computer has the port 25565");
               } else {
                  this.t
                     .check(
                        name,
                        this.there.got.isEmpty() && this.here.got.equals(List.of("join to 127.0.0.1:25565")) && this.names.asked.isEmpty(),
                        "the servers got " + this.got() + ", asked for " + this.names.asked
                     );
               }
            }
         );
      Object[] started = new Object[1];
      this.f.tick(500L, () -> {
         this.forget();
         Field start = Minecraft.class.getDeclaredField("serverName");
         start.setAccessible(true);
         started[0] = start.get(this.mc);
         start.set(this.mc, "127.0.0.1");
         this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, "127.0.0.1", 25565));
         start.set(this.mc, started[0]);
      });
      this.f.until(() -> !this.there.got.isEmpty() || this.here != null && !this.here.got.isEmpty() || this.mc.f_70816363 instanceof C_19869088);
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Freezes: a start with a server goes where its record says",
                  this.onlyOurs() && this.there.got.equals(List.of("join to localhost.:" + this.there.port)) && (this.here == null || this.here.got.isEmpty()),
                  "the servers got " + this.got() + ", asked for " + this.names.asked
               )
         );
      this.f.tick(300L, () -> {
         this.putBack();
         this.mc.m_23936764(null);
         this.mc.m_52715402(new C_95462098());
      });
   }

   private void join() throws IOException {
      Files.deleteIfExists(this.serverList.toPath());
      ServersScreen s = new ServersScreen(new C_95462098());
      this.mc.m_52715402(s);
      s.testJoin("127.0.0.1");
   }

   private void forget() {
      this.names.asked.clear();
      this.there.got.clear();
      if (this.here != null) {
         this.here.got.clear();
      }
   }

   private String got() {
      return this.there.got + " at the record's port, " + (this.here == null ? "?" : this.here.got) + " at 25565";
   }

   void server() {
      if (inPlace()) {
         this.t.steps.add(() -> this.t.atFinish = this::putBack);
         this.link();
         this.heads();
      }
   }

   private void link() {
      StandIns.Slow browser = new StandIns.Slow(false);
      boolean[] before = new boolean[2];
      this.f.tick(500L, () -> {
         before[0] = this.mc.f_58088711.f_71927390;
         before[1] = this.mc.f_58088711.f_10761681;
         this.mc.f_58088711.f_71927390 = true;
         this.mc.f_58088711.f_10761681 = true;
         this.mc.f_28235293.m_20387035().m_41669221();
         this.mc.m_52715402(new C_63704535());
         this.f.send(new C_47185453(), b -> {
            b.m_67283893("{\"text\":\"a link\",\"clickEvent\":{\"action\":\"open_url\",\"value\":\"https://127.0.0.1/aetheris-uitest\"}}");
            b.writeByte(0);
         });
      });
      this.f.tick(300L, () -> {
         List<C_46155730> lines = ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$lines();
         Method click = C_85740840.class.getDeclaredMethod("handleComponentClick", C_95231345.class);
         click.setAccessible(true);
         if (!lines.isEmpty()) {
            click.invoke(this.mc.f_70816363, lines.get(0).m_15183391());
         }
      });
      this.t.steps.add(() -> {
         StandIns.open(browser);
         if (this.mc.f_70816363 instanceof C_51593360) {
            this.watch();
            this.click(0);
         }

         this.t.waitMillis(1000L);
      });
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Freezes: the chat goes on while the browser does not answer",
                     browser.calls.equals(List.of("Aetheris open outside: browse https://127.0.0.1/aetheris-uitest"))
                        && this.mc.f_70816363 instanceof C_63704535
                        && this.drew(),
                     browser.calls + ", screen " + this.mc.f_70816363 + ", " + this.timing()
                  );
               browser.answer();
            }
         );
      this.f.tick(200L, () -> {
         this.mc.f_58088711.f_71927390 = before[0];
         this.mc.f_58088711.f_10761681 = before[1];
         this.mc.f_28235293.m_20387035().m_41669221();
         this.mc.m_52715402(null);
      });
   }

   private void heads() {
      StandIns.Slow slow = new StandIns.Slow(false);
      StandIns.Slow fast = new StandIns.Slow(true);
      String asker = "Aetheris head names: ";
      this.f.tick(1500L, () -> {
         this.cacheOf = MinecraftServer.m_45643387();
         Field cache = MinecraftServer.class.getDeclaredField("profileCache");
         cache.setAccessible(true);
         this.cacheBefore = cache.get(this.cacheOf);
         cache.set(this.cacheOf, new WaitChecks.Players(this.cacheOf, new File(this.mc.f_25803373, "aetheris/uitest-players.json"), slow));
         this.mc.f_58088711.f_33865429 = 2;
         this.watch();
         this.give("uitest_held", "uitest_worn");
      });
      this.t
         .steps
         .add(
            () -> {
               List<String> asked = List.copyOf(slow.calls);
               this.f
                  .check(
                     "a head with only a name is drawn while nobody says whose it is",
                     asked.size() == 1
                        && asked.get(0).startsWith(asker)
                        && "uitest_held".equals(this.owner(true))
                        && "uitest_worn".equals(this.owner(false))
                        && this.drew(),
                     asked + ", owners " + this.owner(true) + " and " + this.owner(false) + ", " + this.timing()
                  );
               this.t.shotAfter("uitest-freeze-names-asked.png", 3);
            }
         );
      this.t.steps.add(() -> {
         this.watch();
         slow.answer();
      });
      this.f.until(() -> id("uitest_held").equals(this.owner(true)) && id("uitest_worn").equals(this.owner(false)));
      this.t
         .steps
         .add(
            () -> {
               this.f
                  .check(
                     "the heads get their owners when the answer is there",
                     id("uitest_held").equals(this.owner(true))
                        && id("uitest_worn").equals(this.owner(false))
                        && slow.calls.size() == 2
                        && new HashSet<>(slow.calls).equals(Set.of(asker + "uitest_held", asker + "uitest_worn"))
                        && this.t.longestFrame < 500000000L,
                     slow.calls + ", owners " + this.owner(true) + " and " + this.owner(false) + ", " + this.timing()
                  );
               this.t.shotAfter("uitest-freeze-names-known.png", 3);
            }
         );
      this.f.tick(1500L, () -> {
         Field cache = MinecraftServer.class.getDeclaredField("profileCache");
         cache.setAccessible(true);
         cache.set(this.cacheOf, new WaitChecks.Players(this.cacheOf, new File(this.mc.f_25803373, "aetheris/uitest-players.json"), fast));
         this.watch();
         this.give("uitest_nobody_held", "uitest_nobody_worn");
      });
      this.t
         .steps
         .add(
            () -> this.f
               .check(
                  "a name nobody has is asked for once, not with every frame",
                  fast.calls.size() == 2
                     && new HashSet<>(fast.calls).equals(Set.of(asker + "uitest_nobody_held", asker + "uitest_nobody_worn"))
                     && "nobody".equals(this.owner(true))
                     && "nobody".equals(this.owner(false))
                     && this.drew(),
                  fast.calls + ", owners " + this.owner(true) + " and " + this.owner(false) + ", " + this.timing()
               )
         );
      this.f.tick(300L, () -> {
         this.putBack();
         this.mc.f_58088711.f_33865429 = 0;
         this.f.slot(36 + this.mc.f_28396371.f_29439708.f_13682807, -1, 0, null);
         this.f.slot(5, -1, 0, null);
      });
   }

   private void give(String held, String worn) throws IOException, IllegalAccessException {
      int head = C_98888256.m_18004261(C_97448347.f_53685217);
      this.f.slot(36 + this.mc.f_28396371.f_29439708.f_13682807, head, 3, named(held));
      this.f.slot(5, head, 3, named(worn));
   }

   private static C_74087615 named(String owner) {
      C_74087615 tag = new C_74087615();
      tag.m_91017064("SkullOwner", owner);
      return tag;
   }

   private static String id(String player) {
      return UUID.nameUUIDFromBytes(player.getBytes(StandardCharsets.UTF_8)).toString();
   }

   private String owner(boolean held) {
      C_88708284 head = this.mc.f_28396371 == null ? null : (held ? this.mc.f_28396371.m_68650840() : this.mc.f_28396371.m_37372558(3));
      if (head != null && head.m_85981349()) {
         C_74087615 tag = head.m_26390291();
         if (tag.m_14958915("SkullOwner", 8)) {
            return tag.m_47517355("SkullOwner");
         } else {
            C_74087615 owner = tag.m_81819352("SkullOwner");
            return owner.m_14958915("Id", 8) ? owner.m_47517355("Id") : "nobody";
         }
      } else {
         return "no head";
      }
   }

   private void watch() {
      this.t.longestFrame = 0L;
      this.framesBefore = this.t.frameCounter;
      this.since = System.nanoTime();
   }

   private boolean drew() {
      return this.t.longestFrame < 500000000L && this.t.frameCounter - this.framesBefore >= 10L;
   }

   private String timing() {
      return this.t.frameCounter
         - this.framesBefore
         + " frames in "
         + (System.nanoTime() - this.since) / 1000000L
         + " ms, longest "
         + this.t.longestFrame / 1000000L
         + " ms";
   }

   private static boolean inside(String thread, String method) {
      for (Entry<Thread, StackTraceElement[]> e : Thread.getAllStackTraces().entrySet()) {
         if (e.getKey().getName().equals(thread)) {
            for (StackTraceElement at : e.getValue()) {
               if (at.getMethodName().contains(method)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private void press(int[] at) {
      if (at != null) {
         this.t.clickUi(at, 0);
      }
   }

   private void click(int id) {
      GuiScreenAccessor screen = (GuiScreenAccessor)this.mc.f_70816363;

      for (C_85125467 b : List.copyOf(screen.aetheris$getButtonList())) {
         if (b.f_92999450 == id) {
            screen.aetheris$mouseClicked(b.f_99054304 + 5, b.f_24716782 + 5, 0);
            return;
         }
      }
   }

   private void release() throws IOException {
      if (this.held != null) {
         this.held.close();
         this.held = null;
      }
   }

   private void putBack() {
      try {
         this.release();
         StandIns.open(new StandIns.Slow(true));
         if (this.names != null) {
            this.names.close();
            this.names = null;
         }

         for (StandIns.OldServer server : new StandIns.OldServer[]{this.there, this.here}) {
            if (server != null) {
               server.close();
            }
         }

         this.there = null;
         this.here = null;
         NameServerAccess.repaired = true;
         if (this.serverList != null) {
            if (this.serversBefore == null) {
               Files.deleteIfExists(this.serverList.toPath());
            } else {
               Files.write(this.serverList.toPath(), this.serversBefore);
            }

            this.serverList = null;
         }

         if (this.cacheOf != null) {
            Field cache = MinecraftServer.class.getDeclaredField("profileCache");
            cache.setAccessible(true);
            cache.set(this.cacheOf, this.cacheBefore);
            this.cacheOf = null;
         }
      } catch (ReflectiveOperationException | IOException var5) {
         throw new IllegalStateException(var5);
      }
   }

   private static final class Players extends C_09211509 {
      private final StandIns.Slow asked;

      Players(MinecraftServer server, File none, StandIns.Slow asked) {
         super(server, none);
         this.asked = asked;
      }

      @Override
      public GameProfile m_39489004(String name) {
         this.asked.call(name);
         if (name.contains("nobody")) {
            return null;
         } else {
            GameProfile player = new GameProfile(UUID.fromString(WaitChecks.id(name)), name);
            player.getProperties()
               .put("textures", new Property("textures", Base64.getEncoder().encodeToString("{\"textures\":{}}".getBytes(StandardCharsets.UTF_8))));
            return player;
         }
      }
   }
}
