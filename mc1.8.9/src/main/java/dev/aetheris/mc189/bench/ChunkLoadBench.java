package dev.aetheris.mc189.bench;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import dev.aetheris.mc189.AetherisClient;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_02949887;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_06229858;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_71940803;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_02398648.C_53553981;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_28786548.C_08529626;
import net.minecraft.unmapped.C_76792751.C_92207510;

public final class ChunkLoadBench {
   static final long SEED = -1203489103L;
   static final int PREGEN_RADIUS = 35;
   static final int AREA_OFFSET = 160;
   static final double POSE_Y = 110.0;
   static final float POSE_YAW = 0.0F;
   static final float POSE_PITCH = 10.0F;
   private static final String GEN_WORLD = "aetheris-chunkload-gen";
   private static final String RUN_WORLD = "aetheris-chunkload";
   private final Minecraft mc;
   private final File template;
   private final int teleports;
   private final boolean pregenOnly;
   private ChunkLoadBench.State state = ChunkLoadBench.State.WAIT_TITLE;
   private int ticks;
   private int savedRenderDistance;
   private int stopWaitTicks;
   private volatile ChunkLoadBench.Pregen pregen;
   private JsonObject layout;
   private int teleportsDone;
   private boolean frozen;
   private static final boolean FREEZE = Boolean.getBoolean("aetheris.chunkbench.freeze");
   private static final long SOUP = Long.getLong("aetheris.chunkbench.soup", 0L);
   private static final String SOUP_BLOCKS = System.getProperty("aetheris.chunkbench.soupBlocks", "");
   private boolean souped;
   private int waitEvents;
   private static final boolean ROBUST = Boolean.getBoolean("aetheris.chunkbench.robust");
   private static final String ROBUST_PACK = System.getProperty("aetheris.chunkbench.robust.pack", "");
   private static final String[] ROBUST_STEPS = System.getProperty(
         "aetheris.chunkbench.robust.steps", "rd6,rd12,rd10,fast,flat,noalt,alt,smooth,fancy,f3a,reload,pack,nopack,nether,overworld"
      )
      .split(",");
   private int robustStep;
   private float fovBefore = 70.0F;
   private static final boolean LEAVE_PORTAL = !"false".equals(System.getProperty("aetheris.chunkbench.leavePortal"));
   private int portalTarget = Integer.MIN_VALUE;
   private static final int NO_PORTAL = Integer.MIN_VALUE;

   private ChunkLoadBench(Minecraft mc, File template, int teleports, boolean pregenOnly) {
      this.mc = mc;
      this.template = template;
      this.teleports = teleports;
      this.pregenOnly = pregenOnly;
   }

   public static ChunkLoadBench createIfRequested(Minecraft mc) {
      String dir = System.getProperty("aetheris.chunkbench");
      if (dir == null || dir.trim().isEmpty() || "false".equalsIgnoreCase(dir.trim())) {
         return null;
      } else if (!ChunkLoadProbe.ON && !Boolean.getBoolean("aetheris.chunkbench.pregenOnly")) {
         AetherisClient.LOGGER.error("[chunkbench] needs -Daetheris.chunkprobe=<out.jsonl>");
         return null;
      } else {
         int tp = Integer.getInteger("aetheris.chunkbench.teleports", 2);
         return new ChunkLoadBench(mc, new File(dir.trim()), Math.max(0, Math.min(2, tp)), Boolean.getBoolean("aetheris.chunkbench.pregenOnly"));
      }
   }

   private void enter(ChunkLoadBench.State s) {
      AetherisClient.LOGGER.info("[chunkbench] {} -> {}", this.state, s);
      this.state = s;
      this.ticks = 0;
   }

   public void onTick() {
      this.ticks++;
      if (this.ticks % 20 == 0 && this.mc.f_62768796 != null) {
         this.mc.f_62768796.m_82000274();
      }

      try {
         switch (this.state) {
            case WAIT_TITLE:
               if (this.mc.f_70816363 instanceof C_95462098 && this.ticks >= 20) {
                  if (this.templateReady()) {
                     this.openRunWorld();
                  } else {
                     this.startPregen();
                  }
               }
               break;
            case PREGEN_JOIN:
               if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null && this.ticks >= 40) {
                  this.pregen = new ChunkLoadBench.Pregen(this.mc.m_37046522());
                  this.enter(ChunkLoadBench.State.PREGEN_RUN);
               }
               break;
            case PREGEN_RUN:
               this.pregenTick();
               break;
            case PREGEN_WAIT_STOP:
               if (serverThreadAlive()) {
                  this.ticks = Math.min(this.ticks, 0);
                  if (++this.stopWaitTicks > 6000) {
                     throw new IllegalStateException("the pre-generation server did not stop");
                  }
               } else if (this.ticks >= 20) {
                  this.finishTemplate();
               }
               break;
            case JOIN:
            case MEASURE:
               this.measureTick();
         }
      } catch (Exception var2) {
         AetherisClient.LOGGER.error("[chunkbench] failed in state {}", this.state, var2);
         this.state = ChunkLoadBench.State.DONE;
         this.mc.m_12353564();
      }
   }

   private static boolean serverThreadAlive() {
      for (Thread t : Thread.getAllStackTraces().keySet()) {
         if ("Server thread".equals(t.getName()) && t.isAlive()) {
            return true;
         }
      }

      return false;
   }

   private boolean templateReady() {
      return new File(this.template, "chunkload.json").isFile() && new File(this.template, "world/level.dat").isFile();
   }

   private void startPregen() {
      AetherisClient.LOGGER.info("[chunkbench] no template in {}: pre-generating (once)", this.template);
      ChunkLoadProbe.setPaused(true);
      this.savedRenderDistance = this.mc.f_58088711.f_97289845;
      this.mc.f_58088711.f_97289845 = 3;
      this.mc.m_98129977().m_45678673("aetheris-chunkload-gen");
      C_06007608 ws = new C_06007608(-1203489103L, C_36868821.f_11202516, false, false, C_61837504.f_99408143).m_53339308();
      this.enter(ChunkLoadBench.State.PREGEN_JOIN);
      this.mc.m_16362034("aetheris-chunkload-gen", "aetheris-chunkload-gen", ws);
   }

   private void pregenTick() {
      ChunkLoadBench.Pregen p = this.pregen;
      forceFlying(this.mc.m_37046522());
      if (p.failed != null) {
         throw new IllegalStateException("pre-generation failed", p.failed);
      } else if (p.done) {
         if (this.layout == null) {
            this.layout = p.layout();
            p.doneTick = this.ticks;
            JsonArray a = this.layout.getAsJsonArray("areas").get(0).getAsJsonObject().getAsJsonArray("pose");
            this.runServerCommand(teleport(a));
         }

         if (this.ticks >= p.doneTick + 40) {
            AetherisClient.LOGGER.info("[chunkbench] pre-generation done; saving the world");
            this.mc.f_26407825.m_99760164();
            this.mc.m_85741928(null);
            this.mc.m_52715402(new C_95462098());
            this.enter(ChunkLoadBench.State.PREGEN_WAIT_STOP);
         }
      } else {
         if (!p.batchQueued) {
            p.batchQueued = true;
            p.tick = this.ticks;
            this.mc.m_37046522().m_78135006(p);
         }
      }
   }

   private void finishTemplate() throws IOException {
      File saves = new File(this.mc.f_25803373, "saves");
      Path src = new File(saves, "aetheris-chunkload-gen").toPath();
      Path dst = new File(this.template, "world").toPath();
      deleteTree(dst);
      Files.createDirectories(this.template.toPath());
      copyTree(src, dst);
      Files.deleteIfExists(dst.resolve("session.lock"));

      try (Writer w = Files.newBufferedWriter(new File(this.template, "chunkload.json").toPath(), StandardCharsets.UTF_8)) {
         new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)this.layout, w);
      }

      this.mc.m_98129977().m_45678673("aetheris-chunkload-gen");
      this.mc.f_58088711.f_97289845 = this.savedRenderDistance;
      ChunkLoadProbe.setPaused(false);
      AetherisClient.LOGGER.info("[chunkbench] template written to {}", this.template);
      if (this.pregenOnly) {
         this.state = ChunkLoadBench.State.DONE;
         this.mc.m_12353564();
      } else {
         this.enter(ChunkLoadBench.State.WAIT_TITLE);
      }
   }

   private void openRunWorld() throws IOException {
      if (this.pregenOnly) {
         AetherisClient.LOGGER.info("[chunkbench] template already present: {}", this.template);
         this.state = ChunkLoadBench.State.DONE;
         this.mc.m_12353564();
      } else {
         try (Reader r = Files.newBufferedReader(new File(this.template, "chunkload.json").toPath(), StandardCharsets.UTF_8)) {
            this.layout = new JsonParser().parse(r).getAsJsonObject();
         }

         File saves = new File(this.mc.f_25803373, "saves");
         Path dst = new File(saves, "aetheris-chunkload").toPath();
         deleteTree(dst);
         copyTree(new File(this.template, "world").toPath(), dst);
         placePlayer(dst.resolve("level.dat").toFile(), this.layout.getAsJsonArray("areas").get(0).getAsJsonObject().getAsJsonArray("pose"));
         this.waitEvents = ChunkLoadProbe.written() + 1;
         this.teleportsDone = 0;
         this.enter(ChunkLoadBench.State.JOIN);
         AetherisClient.LOGGER.info("[chunkbench] opening the pre-generated world (render distance {})", this.mc.f_58088711.f_97289845);
         this.mc.m_16362034("aetheris-chunkload", "aetheris-chunkload", null);
      }
   }

   private static void placePlayer(File levelDat, JsonArray pose) throws IOException {
      C_74087615 root;
      try (InputStream in = new FileInputStream(levelDat)) {
         root = C_08565163.m_38706312(in);
      }

      C_74087615 var15 = root.m_81819352("Data").m_81819352("Player");
      C_79370641 pos = new C_79370641();
      C_79370641 motion = new C_79370641();

      for (int rotation = 0; rotation < 3; rotation++) {
         pos.m_43125067(new C_06229858(pose.get(rotation).getAsDouble()));
         motion.m_43125067(new C_06229858(0.0));
      }

      C_79370641 rotation = new C_79370641();
      rotation.m_43125067(new C_02949887(pose.get(3).getAsFloat()));
      rotation.m_43125067(new C_02949887(pose.get(4).getAsFloat()));
      var15.m_21770494("Pos", pos);
      var15.m_21770494("Motion", motion);
      var15.m_21770494("Rotation", rotation);
      var15.m_11270099("OnGround", false);
      var15.m_72136054("FallDistance", 0.0F);
      C_74087615 abilities = var15.m_81819352("abilities");
      abilities.m_11270099("flying", true);
      abilities.m_11270099("mayfly", true);
      var15.m_21770494("abilities", abilities);

      try (OutputStream out = new FileOutputStream(levelDat)) {
         C_08565163.m_39608025(root, out);
      }
   }

   private void measureTick() {
      C_29144146 server = this.mc.m_37046522();
      if (this.ticks % 20 == 0) {
         forceFlying(server);
      }

      if (FREEZE && !this.frozen && this.mc.f_28396371 != null) {
         this.frozen = true;
         this.runServerCommand("gamerule doDaylightCycle false");
         this.runServerCommand("time set 6000");
         this.runServerCommand("gamerule randomTickSpeed 0");
         this.runServerCommand("weather clear 100000");
         this.runServerCommand("gamerule doMobSpawning false");
      }

      if (FREEZE && this.ticks % 20 == 0) {
         this.runServerCommand("tp @e[type=!Player] ~ -100 ~");
      }

      if (this.portalTarget != Integer.MIN_VALUE) {
         this.portalTick(server);
      }

      if (ChunkLoadProbe.written() >= this.waitEvents && !ChunkLoadProbe.busy()) {
         if (this.teleportsDone >= this.teleports && ROBUST && this.robustStep < ROBUST_STEPS.length) {
            if (this.ticks >= 20) {
               String step = ROBUST_STEPS[this.robustStep++];
               this.waitEvents = ChunkLoadProbe.written() + 1;
               this.ticks = 0;
               AetherisClient.LOGGER.info("[chunkbench] step {}", step);
               this.robustStep(step);
            }
         } else if (this.teleportsDone >= this.teleports) {
            AetherisClient.LOGGER.info("[chunkbench] done ({} events)", ChunkLoadProbe.written());
            this.state = ChunkLoadBench.State.DONE;
            this.mc.m_12353564();
         } else {
            if (this.state == ChunkLoadBench.State.JOIN) {
               this.enter(ChunkLoadBench.State.MEASURE);
            }

            if (SOUP != 0L && !this.souped) {
               this.souped = true;
               JsonArray b = this.layout.getAsJsonArray("areas").get(1).getAsJsonObject().getAsJsonArray("pose");
               placeSoup(this.mc.m_37046522(), SOUP, (int)Math.floor(b.get(0).getAsDouble()), (int)Math.floor(b.get(2).getAsDouble()));
               this.ticks = 0;
            } else if (this.ticks >= 20) {
               JsonArray pose = this.layout.getAsJsonArray("areas").get(1 + this.teleportsDone).getAsJsonObject().getAsJsonArray("pose");
               this.teleportsDone++;
               this.waitEvents = ChunkLoadProbe.written() + 1;
               this.ticks = 0;
               this.runServerCommand(teleport(pose));
            }
         }
      } else if (this.robustStep > 0 && this.ticks > 2400) {
         AetherisClient.LOGGER.warn("[chunkbench] step {}: no chunk-load event in 120 s, stopping", ROBUST_STEPS[this.robustStep - 1]);
         this.state = ChunkLoadBench.State.DONE;
         this.mc.m_12353564();
      } else if (this.ticks > 12000) {
         throw new IllegalStateException("no chunk-load event after 600 s");
      }
   }

   private static void placeSoup(C_29144146 server, long seed, int cx, int cz) {
      if (server != null) {
         server.m_78135006(new Runnable() {
            @Override
            public void run() {
               C_70668269 ws = server.m_54705229(0);
               ws.m_18124683().m_96008584("randomTickSpeed", "0");
               List<C_81592558> only = new ArrayList<>();

               for (String name : ChunkLoadBench.SOUP_BLOCKS.split(",")) {
                  if (!name.isBlank()) {
                     C_81592558 b = C_81592558.m_58693857(name.trim());
                     if (b != null && b != C_53524147.f_11276734) {
                        only.add(b);
                     } else {
                        AetherisClient.LOGGER.warn("[chunkbench] soup: no block {}", name.trim());
                     }
                  }
               }

               List<C_15815210> palette = new ArrayList<>();

               for (C_15815210 st : C_81592558.f_04547090) {
                  if (st != null) {
                     C_81592558 b = st.m_41958956();
                     if (only.isEmpty() ? b != C_53524147.f_11276734 && b != C_53524147.f_31212988 && !b.m_48193954() : only.contains(b)) {
                        palette.add(st);
                     }
                  }
               }

               for (int x = cx - 24 - 17 >> 4; x <= cx + 23 + 17 >> 4; x++) {
                  for (int z = cz + 16 - 17 >> 4; z <= cz + 63 + 17 >> 4; z++) {
                     ws.f_55499904.m_90100239(x, z);
                  }
               }

               Random r = new Random(seed);
               C_15815210 air = C_53524147.f_11276734.m_52891069();
               int n = 0;

               for (int y = 72; y < 104; y++) {
                  for (int z = cz + 16; z < cz + 64; z++) {
                     for (int x = cx - 24; x < cx + 24; x++) {
                        C_15815210 stx = r.nextInt(5) < 2 ? air : palette.get(r.nextInt(palette.size()));
                        C_14917579 c = ws.f_55499904.m_90100239(x >> 4, z >> 4);
                        C_56057114[] sections = c.m_38475086();
                        if (sections[y >> 4] == null) {
                           C_56057114 e = new C_56057114(y >> 4 << 4, true);

                           for (int i = 0; i < 4096; i++) {
                              e.m_57267220(i & 15, i >> 8, i >> 4 & 15, 15);
                           }

                           sections[y >> 4] = e;
                        }

                        sections[y >> 4].m_30778245(x & 15, y & 15, z & 15, stx);
                        c.m_97440002();
                        n++;
                     }
                  }
               }

               long t0 = System.nanoTime();

               for (int y = 72; y < 104; y++) {
                  for (int z = cz + 16; z < cz + 64; z++) {
                     for (int x = cx - 24; x < cx + 24; x++) {
                        ws.m_85064200(new C_32594356(x, y, z));
                     }
                  }
               }

               AetherisClient.LOGGER.info("[chunkbench] soup lit in {} ms", (System.nanoTime() - t0) / 1000000L);
               AetherisClient.LOGGER.info("[chunkbench] soup {}: {} blocks from {} block states", seed, n, palette.size());
            }
         });
      }
   }

   private void robustStep(String step) {
      C_76792751 g = this.mc.f_58088711;
      switch (step) {
         case "rd6":
            g.m_87206674(C_92207510.f_03132100, 6.0F);
            break;
         case "rd12":
            g.m_87206674(C_92207510.f_03132100, 12.0F);
            break;
         case "rd10":
            g.m_87206674(C_92207510.f_03132100, 10.0F);
            break;
         case "fast":
         case "fancy":
            g.m_71501666(C_92207510.f_51881161, 1);
            break;
         case "flat":
         case "smooth":
            g.m_71501666(C_92207510.f_29288621, "flat".equals(step) ? 1 : 2);
            break;
         case "noalt":
         case "alt":
            g.m_87206674(C_92207510.f_03850807, 0.0F);
            break;
         case "f3a":
            this.mc.f_48619021.m_12518137();
            break;
         case "fov":
            this.fovBefore = g.f_24379561;
            g.m_87206674(C_92207510.f_03048628, 110.0F);
            break;
         case "fovback":
            g.m_87206674(C_92207510.f_03048628, this.fovBefore);
            break;
         case "reload":
            this.mc.m_16950819();
            break;
         case "pack":
         case "nopack":
            C_02398648 repo = this.mc.m_21067396();
            repo.m_62580839();
            List<C_53553981> chosen = new ArrayList<>();
            if ("pack".equals(step)) {
               for (C_53553981 e : repo.m_08797075()) {
                  if (e.m_46157105().equals(ROBUST_PACK)) {
                     chosen.add(e);
                  }
               }

               if (chosen.isEmpty()) {
                  AetherisClient.LOGGER.warn("[chunkbench] resource pack {} not found", ROBUST_PACK);
               }
            }

            repo.m_59621098(chosen);
            g.f_07752680.clear();

            for (C_53553981 ex : chosen) {
               g.f_07752680.add(ex.m_46157105());
            }

            this.mc.m_16950819();
            break;
         case "nether":
         case "overworld":
            this.portalTarget = "nether".equals(step) ? -1 : 0;
            return;
         default:
            throw new IllegalArgumentException(step);
      }

      AetherisClient.LOGGER
         .info(
            "[chunkbench] step {}: render distance {}, fancy {}, smooth lighting {}, alternate models {}, packs {}, fov {}",
            step,
            g.f_97289845,
            g.f_76039125,
            g.f_27112824,
            g.f_14375393,
            g.f_07752680,
            g.f_24379561
         );
      ChunkLoadProbe.startManual(step);
   }

   private void portalTick(C_29144146 server) {
      if (this.mc.f_28396371 != null && this.mc.f_28396371.f_11819711 == this.portalTarget) {
         this.portalTarget = Integer.MIN_VALUE;
         if (server != null && LEAVE_PORTAL) {
            this.leavePortal(server);
         }
      } else if (server != null) {
         final int dim = this.portalTarget;
         server.m_78135006(new Runnable() {
            @Override
            public void run() {
               List<C_49202226> players = server.m_49852985().m_90939046();
               if (!players.isEmpty() && players.get(0).f_11819711 != dim) {
                  C_49202226 p = players.get(0);
                  p.f_98707765 = 0;
                  p.m_18769871(new C_32594356(p));
               }
            }
         });
      }
   }

   private void leavePortal(C_29144146 server) {
      server.m_78135006(new Runnable() {
         @Override
         public void run() {
            List<C_49202226> players = server.m_49852985().m_90939046();
            if (!players.isEmpty()) {
               C_49202226 p = players.get(0);
               C_32594356 at = new C_32594356(p);
               C_15815210 state = p.f_94306729.m_77852500(at);
               if (state.m_41958956() != C_53524147.f_30578792) {
                  AetherisClient.LOGGER.info("[chunkbench] not in a portal after the trip ({} at {})", state, at);
               } else {
                  boolean alongX = state.m_55588988(C_71940803.f_88341778) == C_08529626.f_01109032;

                  for (int d : new int[]{2, -2, 3, -3}) {
                     C_32594356 to = alongX ? at.m_05458247(d) : at.m_17686175(d);
                     if (p.f_94306729.m_64558657(to) && p.f_94306729.m_64558657(to.m_61542932())) {
                        String cmd = alongX ? "tp @p ~ ~ ~" + d : "tp @p ~" + d + " ~ ~";
                        server.m_27636421().m_64252524(p, cmd);
                        AetherisClient.LOGGER.info("[chunkbench] left the portal at {}: {}", at, cmd);
                        return;
                     }
                  }

                  AetherisClient.LOGGER.warn("[chunkbench] no room next to the portal at {}", at);
               }
            }
         }
      });
   }

   private static String teleport(JsonArray pose) {
      return String.format(
         Locale.ROOT,
         "tp @p %s %s %s %s %s",
         pose.get(0).getAsDouble(),
         pose.get(1).getAsDouble(),
         pose.get(2).getAsDouble(),
         pose.get(3).getAsFloat(),
         pose.get(4).getAsFloat()
      );
   }

   private void runServerCommand(String cmd) {
      final C_29144146 server = this.mc.m_37046522();
      if (server != null) {
         server.m_78135006(new Runnable() {
            @Override
            public void run() {
               List<C_49202226> players = server.m_49852985().m_90939046();
               if (!players.isEmpty()) {
                  server.m_27636421().m_64252524(players.get(0), cmd);
               }
            }
         });
      }
   }

   private static void forceFlying(C_29144146 server) {
      if (server != null) {
         server.m_78135006(new Runnable() {
            @Override
            public void run() {
               List<C_49202226> players = server.m_49852985().m_90939046();
               if (!players.isEmpty()) {
                  C_49202226 p = players.get(0);
                  if (!p.f_77844715.f_86452611) {
                     p.f_77844715.f_77637162 = true;
                     p.f_77844715.f_86452611 = true;
                     p.m_11118191();
                  }
               }
            }
         });
      }
   }

   private static void copyTree(Path src, Path dst) throws IOException {
      Files.walkFileTree(src, new SimpleFileVisitor<Path>() {
         public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
            Files.createDirectories(dst.resolve(src.relativize(dir).toString()));
            return FileVisitResult.CONTINUE;
         }

         public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
            if (!"session.lock".equals(file.getFileName().toString())) {
               Files.copy(file, dst.resolve(src.relativize(file).toString()), StandardCopyOption.REPLACE_EXISTING);
            }

            return FileVisitResult.CONTINUE;
         }
      });
   }

   private static void deleteTree(Path root) throws IOException {
      if (Files.exists(root)) {
         Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
               Files.delete(file);
               return FileVisitResult.CONTINUE;
            }

            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
               Files.delete(dir);
               return FileVisitResult.CONTINUE;
            }
         });
      }
   }

   private static final class Pregen implements Runnable {
      private final C_29144146 server;
      private int[][] centers;
      private int area;
      private int phase;
      private int cursor;
      private int incomplete;
      private int passes;
      volatile boolean batchQueued;
      volatile boolean done;
      volatile Throwable failed;
      int tick;
      int doneTick;
      private C_32594356 spawn;

      Pregen(C_29144146 server) {
         this.server = server;
      }

      @Override
      public void run() {
         try {
            C_70668269 ws = this.server.m_54705229(0);
            if (this.centers == null) {
               this.spawn = ws.m_84569052();
               int sx = this.spawn.m_32364273() >> 4;
               int sz = this.spawn.m_23514936() >> 4;
               this.centers = new int[][]{{sx, sz}, {sx + 160, sz}, {sx + 160, sz + 160}};
               AetherisClient.LOGGER
                  .info(
                     "[chunkbench] spawn {}; areas at chunks {},{} / {},{} / {},{}",
                     this.spawn,
                     this.centers[0][0],
                     this.centers[0][1],
                     this.centers[1][0],
                     this.centers[1][1],
                     this.centers[2][0],
                     this.centers[2][1]
                  );
            }

            long deadline = System.nanoTime() + 40000000L;
            int side = 71;

            while (!this.done && System.nanoTime() < deadline) {
               int[] c = this.centers[this.area];
               int x = c[0] - 35 + this.cursor / side;
               int z = c[1] - 35 + this.cursor % side;
               int ring = Math.max(Math.abs(x - c[0]), Math.abs(z - c[1]));
               if (this.phase == 0) {
                  ws.f_55499904.m_90100239(x, z);
               } else if (this.phase == 1) {
                  if (ring < 35) {
                     for (int nx = x - 2; nx <= x + 2; nx++) {
                        for (int nz = z - 2; nz <= z + 2; nz++) {
                           ws.f_55499904.m_90100239(nx, nz);
                        }
                     }

                     C_14917579 ch = ws.m_27928573(x, z);
                     ch.m_32497923(false);
                     if (!ch.m_39619905() || !ch.m_90894135()) {
                        this.incomplete++;
                     }
                  }
               } else if (this.area != 0 || ring > 6) {
                  ws.f_55499904.m_26325251(x, z);
               }

               if (++this.cursor == side * side) {
                  this.cursor = 0;
                  if (this.phase == 1 && this.incomplete > 0) {
                     if (++this.passes > 4) {
                        throw new IllegalStateException(this.incomplete + " chunks of area " + this.area + " cannot be populated / lit");
                     }

                     AetherisClient.LOGGER.info("[chunkbench] area {}: {} chunks not populated + lit yet, again", this.area, this.incomplete);
                     this.incomplete = 0;
                  } else {
                     this.passes = 0;
                     if (++this.phase == 3) {
                        AetherisClient.LOGGER.info("[chunkbench] area {} generated ({} chunks loaded)", this.area, ws.f_55499904.m_33045149());
                        this.phase = 0;
                        if (++this.area == this.centers.length) {
                           this.done = true;
                        }
                        break;
                     }
                  }
               }
            }
         } catch (Throwable var14) {
            this.failed = var14;
         } finally {
            this.batchQueued = false;
         }
      }

      JsonObject layout() {
         JsonObject o = new JsonObject();
         o.addProperty("seed", -1203489103L);
         o.addProperty("radius", 35);
         o.addProperty("generate_structures", false);
         JsonArray sp = new JsonArray();
         sp.add(new JsonPrimitive(this.spawn.m_32364273()));
         sp.add(new JsonPrimitive(this.spawn.m_62825721()));
         sp.add(new JsonPrimitive(this.spawn.m_23514936()));
         o.add("spawn", sp);
         JsonArray areas = new JsonArray();
         String[] names = new String[]{"A", "B", "C"};

         for (int i = 0; i < this.centers.length; i++) {
            JsonObject a = new JsonObject();
            a.addProperty("name", names[i]);
            JsonArray ch = new JsonArray();
            ch.add(new JsonPrimitive(this.centers[i][0]));
            ch.add(new JsonPrimitive(this.centers[i][1]));
            a.add("chunk", ch);
            JsonArray pose = new JsonArray();
            pose.add(new JsonPrimitive(this.centers[i][0] * 16 + 8.5));
            pose.add(new JsonPrimitive(110.0));
            pose.add(new JsonPrimitive(this.centers[i][1] * 16 + 8.5));
            pose.add(new JsonPrimitive(0.0F));
            pose.add(new JsonPrimitive(10.0F));
            a.add("pose", pose);
            areas.add(a);
         }

         o.add("areas", areas);
         return o;
      }
   }

   private static enum State {
      WAIT_TITLE,
      PREGEN_JOIN,
      PREGEN_RUN,
      PREGEN_WAIT_STOP,
      JOIN,
      MEASURE,
      DONE;
   }
}
