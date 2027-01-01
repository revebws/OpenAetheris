package dev.aetheris.mc189.uitest;

import com.sun.net.httpserver.HttpServer;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_22481487;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_80703883;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_89996999;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_02398648.C_53553981;
import net.minecraft.unmapped.C_80703883.C_40300666;
import net.minecraft.unmapped.C_91543234.C_10009344;

final class ServerPackChecks {
   private static final C_22168528 INSIDE = new C_22168528("aetheris_uitest_pack.txt");
   private static final String FIRST = "first";
   private static final String SECOND = "second";
   private static final String OWN = "aetheris-uitest-own";
   private static final Map<String, Integer> GRASS = Map.of("first", 16711680, "second", 255, "aetheris-uitest-own", 16711935);
   private static final String GRASS_FILE = "assets/minecraft/textures/blocks/grass_top.png";
   private static final String MCMETA = "{\"pack\":{\"pack_format\":1,\"description\":\"uitest\"}}";
   private static final String OWN_FOLDER = "aetheris-uitest-server-packs";
   private final UiTestController t;
   private final String world;
   private final String server;
   private final Minecraft mc = Minecraft.m_20213497();
   private final List<String> answers = new CopyOnWriteArrayList<>();
   private final List<Long> times = new CopyOnWriteArrayList<>();
   private Channel channel;
   private HttpServer web;
   private final Map<String, byte[]> packs = new HashMap<>();
   private final Map<String, String> hashes = new HashMap<>();
   private final Map<String, AtomicInteger> downloads = new ConcurrentHashMap<>();
   private File folder;
   private int nobody;
   private List<C_53553981> chosenBefore;
   private String offered;
   private File shot;
   private int shots;
   private long sent;
   private long deadline;
   private boolean joined;

   ServerPackChecks(UiTestController t, String world, String server) {
      this.t = t;
      this.world = world;
      this.server = server;
   }

   private static byte[] zip(String name) throws IOException {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();

      try (ZipOutputStream out = new ZipOutputStream(bytes)) {
         out.putNextEntry(new ZipEntry("pack.mcmeta"));
         out.write("{\"pack\":{\"pack_format\":1,\"description\":\"uitest\"}}".getBytes(StandardCharsets.UTF_8));
         out.putNextEntry(new ZipEntry("assets/minecraft/" + INSIDE.m_88974028()));
         out.write(name.getBytes(StandardCharsets.UTF_8));
         out.putNextEntry(new ZipEntry("assets/minecraft/textures/blocks/grass_top.png"));
         out.write(grass(name));
      }

      return bytes.toByteArray();
   }

   private static byte[] grass(String name) throws IOException {
      BufferedImage image = new BufferedImage(16, 16, 1);

      for (int i = 0; i < 256; i++) {
         image.setRGB(i % 16, i / 16, GRASS.get(name));
      }

      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      ImageIO.write(image, "png", bytes);
      return bytes.toByteArray();
   }

   void build() {
      this.t.steps.add(() -> {
         for (String namex : new String[]{"first", "second"}) {
            byte[] pack = zip(namex);
            this.packs.put("/" + namex + ".zip", pack);
            this.hashes.put(namex, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(pack)));
            this.downloads.put(namex, new AtomicInteger());
         }

         this.web = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
         this.web.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            byte[] packx = this.packs.get(path);
            byte[] page = path.contains("page") ? "no such pack".getBytes(StandardCharsets.UTF_8) : null;
            byte[] body = packx != null ? packx : page;
            exchange.sendResponseHeaders(packx == null ? 404 : 200, body == null ? -1L : body.length);
            if (packx != null) {
               this.downloads.get(path.replaceAll("[/.]|zip", "")).incrementAndGet();
            }

            if (body != null) {
               exchange.getResponseBody().write(body);
            }

            exchange.close();
         });
         this.web.start();

         try (ServerSocket s = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            this.nobody = s.getLocalPort();
         }

         Files.write(new File(this.saves(), this.world + "/resources.zip").toPath(), this.packs.get("/first.zip"));
         this.clearFolders();
         this.chooseOwn();
      });
      this.ask(
         "single player: the pack inside the world",
         null,
         () -> "level://" + this.world + "/resources.zip",
         null,
         "first",
         C_40300666.f_00829102,
         C_40300666.f_26483559
      );
      this.ask("single player: another file of the world", null, () -> "level://" + this.world + "/level.dat", null, "first", C_40300666.f_62351637);
      this.t.steps.add(() -> {
         this.t.tickAction = this::leave;
         this.t.waitTicks(40);
      });
      this.join("joined the bench server");
      this.drawn("before the server sends a pack", "aetheris-uitest-own");
      C_10009344 enabled = C_10009344.f_30721518;
      C_10009344 prompt = C_10009344.f_35823541;
      this.t.steps.add(() -> this.t.check("Server packs: the game folder has none for server packs yet", !this.folder.exists(), this.folder.getName()));
      this.ask("packs allowed, no folder: a pack loads", enabled, () -> this.web("/first.zip"), null, "first", C_40300666.f_00829102, C_40300666.f_26483559);
      this.stored("packs allowed, no folder", 1, 0, "first");
      this.drawn("with the server's pack", "first");
      this.ask(
         "packs allowed: a pack that was downloaded before", enabled, () -> this.web("/first.zip"), null, "first", C_40300666.f_00829102, C_40300666.f_26483559
      );
      this.stored("it is not downloaded again", 1, 0, "first");
      this.ask("packs allowed: another pack", enabled, () -> this.web("/second.zip"), null, "second", C_40300666.f_00829102, C_40300666.f_26483559);
      this.stored("packs allowed, with the folder", 1, 1, "first", "second");
      this.drawn("with the server's other pack", "second");
      this.ask(
         "packs allowed: no server at the address",
         enabled,
         () -> "http://127.0.0.1:" + this.nobody + "/gone.zip",
         null,
         null,
         C_40300666.f_00829102,
         C_40300666.f_62351637
      );
      this.ask("packs allowed: the web has no such pack", enabled, () -> this.web("/gone.zip"), null, null, C_40300666.f_00829102, C_40300666.f_62351637);
      this.ask(
         "packs allowed: the web has no such pack, but a page",
         enabled,
         () -> this.web("/gone-page.zip"),
         null,
         null,
         C_40300666.f_00829102,
         C_40300666.f_26483559
      );
      this.ask("packs switched off", C_10009344.f_24996401, () -> this.web("/first.zip"), null, null, C_40300666.f_64993397);

      for (C_10009344 mode : new C_10009344[]{enabled, prompt}) {
         for (String nothing : new String[]{"", "first.zip", "nothing://127.0.0.1/first.zip"}) {
            this.ask(
               "an address nothing can open, \"" + nothing + "\" (" + mode + "), its pack is stored", mode, () -> nothing, null, null, C_40300666.f_62351637
            );
         }
      }

      this.stored("the pack is still stored", 1, 1, "first", "second");
      this.drawn("without a server's pack", "aetheris-uitest-own");
      this.t.steps.add(() -> {
         this.use(new File(this.mc.f_25803373, "aetheris-uitest-server-packs"));
         this.t.check("Server packs: no folder for the pack the player is asked about", !this.folder.exists(), this.folder.getName());
      });
      this.ask("asked, no folder, and Yes", prompt, () -> this.web("/first.zip"), true, "first", C_40300666.f_00829102, C_40300666.f_26483559);
      this.stored("asked, no folder", 2, 1, "first");
      this.drawn("with the pack the player said Yes to", "first");
      this.ask("asked, and Yes to another pack", prompt, () -> this.web("/second.zip"), true, "second", C_40300666.f_00829102, C_40300666.f_26483559);
      this.stored("asked, with the folder", 2, 2, "first", "second");
      this.ask("asked, and No", prompt, () -> this.web("/first.zip"), false, "second", C_40300666.f_64993397);

      for (C_10009344 mode : new C_10009344[]{enabled, prompt}) {
         for (String name : new String[]{"level.dat", "resources.zip", "gone.dat"}) {
            this.ask("a world's " + name + " (" + mode + ")", mode, () -> "level://" + this.world + "/" + name, null, "second", C_40300666.f_62351637);
            this.ask(
               "a file address, " + name + " (" + mode + ")",
               mode,
               () -> new File(this.saves(), this.world + "/" + name).toURI().toString(),
               null,
               "second",
               C_40300666.f_62351637
            );
         }
      }

      this.t.steps.add(() -> {
         File file = new File(this.mc.f_25803373, "aetheris-uitest-server-packs-file");
         Files.writeString(file.toPath(), "mine");
         this.use(file);
      });
      this.ask("a file in the folder's place", enabled, () -> this.web("/first.zip"), null, null, C_40300666.f_00829102, C_40300666.f_62351637);
      this.t.steps.add(() -> {
         this.t.check("Server packs: the file in the folder's place stays", this.folder.isFile() && Files.readString(this.folder.toPath()).equals("mine"), "");
         this.use(new File(this.mc.f_25803373, "aetheris-uitest-server-packs"));
      });
      this.ask("the last pack", enabled, () -> this.web("/first.zip"), null, "first", C_40300666.f_00829102, C_40300666.f_26483559);
      this.t.steps.add(() -> {
         this.web.stop(0);
         this.t.tickAction = this::leave;
         this.t.waitTicks(40);
      });
      this.t
         .steps
         .add(
            () -> {
               boolean chosen = this.mc.m_21067396().m_23972443().stream().map(C_53553981::m_46157105).toList().equals(List.of("aetheris-uitest-own"));
               this.t
                  .check(
                     "Server packs: the pack goes with the connection, and the player's stays",
                     this.inUse() == null && chosen,
                     this.inUse() + ", " + this.mc.m_21067396().m_23972443()
                  );
               this.use(new File(this.mc.f_25803373, "server-resource-packs"));
            }
         );
      this.join("joined the server again");
      this.drawn("after leaving and joining again", "aetheris-uitest-own");
      this.t.steps.add(() -> {
         this.t.tickAction = this::leave;
         this.t.waitTicks(40);
      });
      this.t.steps.add(() -> {
         this.mc.m_21067396().m_59621098(this.chosenBefore);
         this.mc.m_16950819();
      });
   }

   private void join(String name) {
      this.t.steps.add(() -> {
         this.t.tickAction = () -> this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, new C_91543234("uitest", this.server, false)));
         this.deadline = System.nanoTime() + 90000000000L;
         this.t.waitTicks(20);
      });
      this.t.steps.add(() -> {
         this.joined = this.mc.f_26407825 != null && this.mc.f_28396371 != null && this.mc.f_70816363 == null && !this.mc.m_10057689();
         if (!this.joined && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitTicks(10);
         } else {
            this.t.check("Server packs: " + name, this.joined, String.valueOf(this.mc.f_70816363));
            this.t.waitTicks(20);
         }
      });
   }

   private void chooseOwn() throws IOException {
      File dir = new File(this.mc.f_25803373, "resourcepacks/aetheris-uitest-own");
      File grass = new File(dir, "assets/minecraft/textures/blocks/grass_top.png");
      Files.createDirectories(grass.getParentFile().toPath());
      Files.write(grass.toPath(), grass("aetheris-uitest-own"));
      Files.writeString(new File(dir, "pack.mcmeta").toPath(), "{\"pack\":{\"pack_format\":1,\"description\":\"uitest\"}}");
      C_02398648 all = this.mc.m_21067396();
      this.chosenBefore = new ArrayList<>(all.m_23972443());
      all.m_62580839();
      all.m_59621098(all.m_08797075().stream().filter(e -> e.m_46157105().equals("aetheris-uitest-own")).toList());
      this.mc.m_16950819();
   }

   private void drawn(String name, String pack) {
      this.t.steps.add(() -> {
         if (this.joined) {
            this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 90.0F;
            this.deadline = System.nanoTime() + 15000000000L;
            this.t.waitMillis(1500L);
         }
      });
      this.t.steps.add(() -> {
         if (this.joined) {
            this.shot = new File(this.mc.f_25803373, "screenshots/uitest-serverpacks-" + ++this.shots + "-" + pack + ".png");
            Files.deleteIfExists(this.shot.toPath());
            this.t.shotAfter(this.shot.getName(), 3);
         }
      });
      this.t.steps.add(() -> {
         if (this.joined) {
            BufferedImage image = null;

            try {
               image = this.shot.isFile() ? ImageIO.read(this.shot) : null;
            } catch (IOException var13) {
            }

            if (image == null && System.nanoTime() < this.deadline) {
               this.t.again();
               this.t.waitMillis(50L);
            } else {
               int same = 0;
               StringBuilder seen = new StringBuilder(this.shot.getName());

               for (int i = 0; i < 5 && image != null; i++) {
                  int c = image.getRGB(image.getWidth() * (30 + i * 3) / 100, image.getHeight() * (34 + i * 5) / 100);
                  int r = c >> 16 & 0xFF;
                  int g = c >> 8 & 0xFF;
                  int b = c & 0xFF;
                  int most = Math.max(r, Math.max(g, b));
                  String is = most >= 16 && g * 4 <= most ? (b * 4 < r ? "first" : (r * 4 < b ? "second" : "aetheris-uitest-own")) : "another";
                  same += is.equals(pack) ? 1 : 0;
                  seen.append(String.format(" %06x", c & 16777215));
               }

               this.t.check("Server packs: the world is drawn " + name, same >= 4, seen + ", " + same + " of 5 like " + pack);
            }
         }
      });
   }

   private void use(File dir) throws IllegalAccessException {
      for (Field f : C_02398648.class.getDeclaredFields()) {
         if (f.getType() == File.class && !Modifier.isStatic(f.getModifiers())) {
            f.setAccessible(true);
            if (this.folder == null
               ? ((File)f.get(this.mc.m_21067396())).getName().equals("server-resource-packs")
               : this.folder.equals(f.get(this.mc.m_21067396()))) {
               f.set(this.mc.m_21067396(), dir);
               this.folder = dir;
               return;
            }
         }
      }

      throw new IllegalStateException("the game has no folder for server packs");
   }

   private void clearFolders() throws IllegalAccessException {
      for (String name : new String[]{"aetheris-uitest-server-packs", "aetheris-uitest-server-packs-file", "server-resource-packs"}) {
         File dir = new File(this.mc.f_25803373, name);
         File[] files = dir.listFiles();

         for (File f : files == null ? new File[0] : files) {
            f.delete();
         }

         dir.delete();
      }

      this.use(new File(this.mc.f_25803373, "server-resource-packs"));
   }

   private void stored(String name, int first, int second, String... inFolder) {
      this.t
         .steps
         .add(
            () -> {
               if (this.joined) {
                  Set<String> want = new TreeSet<>();
                  Set<String> got = new TreeSet<>(Arrays.asList(this.folder.list()));

                  for (String pack : inFolder) {
                     want.add(this.hashes.get(pack));
                  }

                  this.t
                     .check(
                        "Server packs: " + name + ": downloads and folder",
                        this.downloads.get("first").get() == first && this.downloads.get("second").get() == second && got.equals(want),
                        this.downloads + ", " + got
                     );
               }
            }
         );
   }

   private File saves() {
      return new File(this.mc.f_25803373, "saves");
   }

   private String web(String path) {
      return "http://127.0.0.1:" + this.web.getAddress().getPort() + path;
   }

   private void leave() {
      if (this.mc.f_26407825 != null) {
         this.mc.f_26407825.m_99760164();
         this.mc.m_85741928(null);
      }

      this.mc.m_52715402(new C_95462098());
   }

   private String inUse() {
      try {
         String var2;
         try (InputStream in = this.mc.m_11332062().m_47960211(INSIDE).m_96038928()) {
            var2 = new String(in.readAllBytes(), StandardCharsets.UTF_8);
         }

         return var2;
      } catch (IOException var6) {
         return null;
      }
   }

   private void ask(String name, C_10009344 mode, ServerPackChecks.Address address, Boolean click, String after, C_40300666... expected) {
      this.t.steps.add(() -> {
         if (mode == null || this.joined) {
            if (mode != null) {
               this.mc.m_73689431().m_92501440(mode);
            }

            C_88014908 handler = this.mc.m_55181026();
            this.listen(handler.m_35397109());
            String at = address.get();
            this.offered = at.contains("/gone") ? "0".repeat(40) : this.hashes.get(at.endsWith("/second.zip") ? "second" : "first");
            C_89996999 packet = new C_89996999(at, this.offered);
            this.answers.clear();
            this.times.clear();
            this.channel.eventLoop().execute(() -> {
               this.sent = System.nanoTime();
               packet.m_37100185(handler);
            });
            this.deadline = System.nanoTime() + 30000000000L;
            this.t.waitMillis(300L);
         }
      });
      if (click != null) {
         this.t
            .steps
            .add(
               () -> {
                  if (this.joined) {
                     if (!(this.mc.f_70816363 instanceof C_22481487) && System.nanoTime() < this.deadline) {
                        this.t.again();
                     } else {
                        this.t
                           .check(
                              "Server packs: " + name + ": the question appears",
                              this.mc.f_70816363 instanceof C_22481487 && this.answers.isEmpty(),
                              this.mc.f_70816363 + ", " + this.answers
                           );
                        if (this.mc.f_70816363 instanceof C_22481487) {
                           GuiScreenAccessor screen = (GuiScreenAccessor)this.mc.f_70816363;
                           C_85125467 b = screen.aetheris$getButtonList().get(click ? 0 : 1);
                           screen.aetheris$mouseClicked(b.f_99054304 + b.m_28570376() / 2, b.f_24716782 + 10, 0);
                        }
                     }
                  }
               }
            );
      }

      this.t.steps.add(() -> {
         if (mode == null || this.joined) {
            if (this.answers.size() < expected.length && System.nanoTime() < this.deadline) {
               this.t.again();
            } else {
               this.t.waitMillis(700L);
            }
         }
      });
      this.t
         .steps
         .add(
            () -> {
               if (mode == null || this.joined) {
                  List<String> want = new ArrayList<>();

                  for (C_40300666 a : expected) {
                     want.add(a + " " + this.offered);
                  }

                  List<String> got = List.copyOf(this.answers);
                  this.t
                     .check(
                        "Server packs: " + name,
                        got.equals(want) && Objects.equals(this.inUse(), after) && this.mc.f_70816363 == null,
                        got + " after " + this.times + " us, in use " + this.inUse() + ", screen " + this.mc.f_70816363
                     );
                  if (this.mc.f_70816363 != null) {
                     this.mc.m_52715402(null);
                  }
               }
            }
         );
   }

   private void listen(C_05587068 manager) throws IllegalAccessException {
      for (Field f : C_05587068.class.getDeclaredFields()) {
         if (f.getType() == Channel.class) {
            f.setAccessible(true);
            this.channel = (Channel)f.get(manager);
         }
      }

      if (this.channel.pipeline().get("aetheris_uitest") == null) {
         this.channel.pipeline().addLast("aetheris_uitest", new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) throws Exception {
               if (message instanceof C_80703883 status) {
                  C_04635774 bytes = new C_04635774(Unpooled.buffer());
                  status.m_17566769(bytes);
                  String of = bytes.m_01360465(40);
                  ServerPackChecks.this.times.add((System.nanoTime() - ServerPackChecks.this.sent) / 1000L);
                  ServerPackChecks.this.answers.add(bytes.m_61859641(C_40300666.class) + " " + of);
               }

               super.write(context, message, promise);
            }
         });
      }
   }

   private interface Address {
      String get();
   }
}
