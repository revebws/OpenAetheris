package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.shaders.Shaders;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_21700931;
import net.minecraft.unmapped.C_28707399;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_62864401;
import net.minecraft.unmapped.C_65583979;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_83194342;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_21700931.C_17072658;
import net.minecraft.unmapped.C_65583979.C_07750259;

final class ShaderPackShots {
   private static final long TIME = 3000L;
   private static final double CLOCK = 100.0;
   private static final long LOAD_NANOS = 75000000000L;
   private static final long TRAVEL_NANOS = 30000000000L;
   private static final long SETTLE_NANOS = 20000000000L;
   private static final int TRIES = 8;
   private static final C_15815210 AIR = C_53524147.f_11276734.m_52891069();
   private static final int BORDER_MILLIS = 3000;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final List<ShaderPackShots.Place> places = new ArrayList<>();
   private List<String> packs;
   private boolean away;
   private boolean off;
   private double[] start;
   private long deadline;
   private long settledBy;
   private int state;
   private int tries;
   private BufferedImage last;
   private C_83194342 spider;

   ShaderPackShots(UiTestController t) {
      this.t = t;
      this.places.add(new ShaderPackShots.Place("land", 0, 100.5, 4.0, 100.5, 0.0F, 8.0F, false, this::land));
      this.places.add(new ShaderPackShots.Place("things", 0, 100.5, 4.0, 96.5, 180.0F, 5.0F, true, this::things));
      this.places.add(new ShaderPackShots.Place("water", 0, 130.5, 5.0, 100.5, 0.0F, -12.0F, false, this::water));
      this.places.add(new ShaderPackShots.Place("nether", -1, 200.5, 64.0, 200.5, 0.0F, 10.0F, false, this::nether));
      this.places.add(new ShaderPackShots.Place("end", 1, 60.5, 72.0, 0.5, 90.0F, 12.0F, false, this::end));
   }

   void build() {
      this.overworld();
      new ResourceReloadChecks(this.t).shaderPack();
      this.others();
   }

   void overworld() {
      this.packs = new ArrayList<>();
      this.packs.add("");
      String[] names = Shaders.folder().toFile().list((folder, name) -> !name.endsWith(".txt"));
      if (names != null && Shaders.supported()) {
         Arrays.sort((Object[])names);
         this.packs.addAll(Arrays.asList(names));
      }

      this.t.steps.add(this::settings);
      this.dimension(0);
   }

   void others() {
      this.dimension(-1);
      this.dimension(1);
      this.t.steps.add(() -> {
         this.mc.f_58088711.f_06955029 = false;
         Shaders.benchFreezeTime(false);
      });
   }

   void back() {
      this.t.steps.add(() -> {
         this.mc.f_58088711.f_06955029 = false;
         this.mc.f_58088711.f_02308280 = 0;
         this.deadline = 0L;
         this.mc.f_26407825.m_03846112().m_77739880(6.0E7);
         this.mc.f_28396371.f_29439708.m_33431716(this.mc.f_28396371.f_29439708.f_13682807, null);
         this.player((server, sp) -> sp.f_70275341.m_40197477(this.start[0], this.start[1], this.start[2], (float)this.start[3], (float)this.start[4]));
         this.t.waitTicks(40);
      });
      this.t.steps.add(() -> this.chunks(this.start[0], this.start[2]));
   }

   private void dimension(int dimension) {
      this.t.steps.add(() -> this.travel(dimension));
      this.t.steps.add(() -> this.arrive(dimension));

      for (ShaderPackShots.Place p : this.places) {
         if (p.dimension == dimension) {
            this.here(() -> this.go(p));
            this.here(() -> this.chunks(p.x, p.z));
            this.here(p.build);
         }
      }

      for (String pack : this.packs) {
         this.here(() -> {
            this.off = false;
            Shaders.select(pack);
            this.deadline = System.nanoTime() + 75000000000L;
         });
         this.here(() -> this.loaded(pack, dimension));

         for (ShaderPackShots.Place px : this.places) {
            if (px.dimension == dimension) {
               this.drawn(() -> this.go(px));
               this.drawn(() -> this.picture(px, pack));
            }
         }

         this.here(() -> {
            Shaders.select("");
            this.deadline = System.nanoTime() + 20000000000L;
         });
         this.here(() -> {
            if (Shaders.active() && System.nanoTime() < this.deadline) {
               this.t.again();
            }
         });
      }
   }

   private void here(Runnable step) {
      this.t.steps.add(() -> {
         if (!this.away) {
            step.run();
         }
      });
   }

   private void drawn(Runnable step) {
      this.here(() -> {
         if (!this.off) {
            step.run();
         }
      });
   }

   private void settings() {
      this.mc.m_52715402(null);
      this.start = new double[]{
         this.mc.f_28396371.f_78826675,
         this.mc.f_28396371.f_31030949,
         this.mc.f_28396371.f_97691941,
         this.mc.f_28396371.f_80130373,
         this.mc.f_28396371.f_03549461
      };
      this.t.core.fpsCounter.setEnabled(false);
      C_76792751 s = this.mc.f_58088711;
      s.f_97289845 = 8;
      s.f_03019041 = 0;
      s.f_76039125 = true;
      s.f_27112824 = 2;
      s.f_38408446 = 0.5F;
      s.f_02308280 = 0;
      s.f_33865429 = 0;
      this.t.core.modules.video.animWater.set(false);
      this.t.core.modules.video.animLava.set(false);
      this.t.core.modules.video.animFire.set(false);
      this.t.core.modules.video.animPortal.set(false);
      this.t.core.modules.video.animOther.set(false);
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> {
         C_28707399 rules = server.f_58488472[0].m_18124683();

         for (String off : new String[]{"doDaylightCycle", "doMobSpawning", "doFireTick"}) {
            rules.m_96008584(off, "false");
         }

         rules.m_96008584("randomTickSpeed", "0");

         for (C_70668269 w : server.f_58488472) {
            w.m_44107872(3000L);
         }
      });
      this.t.tickAction = this.mc::m_16950819;
      this.t.waitTicks(10);
   }

   private void travel(int dimension) {
      this.deadline = System.nanoTime() + 30000000000L;
      if (this.mc.f_26407825.f_00524883.m_94051470() != dimension) {
         this.player((server, p) -> {
            if (dimension == -1) {
               p.f_98707765 = 0;
               p.m_18769871(new C_32594356(p));
            } else {
               server.m_49852985().m_97100336(p, dimension);
            }
         });
      }
   }

   private void arrive(int dimension) {
      boolean here = this.mc.f_26407825 != null
         && this.mc.f_28396371 != null
         && this.mc.f_70816363 == null
         && this.mc.f_26407825.f_00524883.m_94051470() == dimension;
      if (!here && System.nanoTime() < this.deadline) {
         this.t.again();
      } else {
         this.t.check("dimension " + dimension + " is there for the pictures", here, String.valueOf(this.mc.f_70816363));
         this.away = !here;
         this.deadline = 0L;
         this.t.waitTicks(40);
      }
   }

   private void player(ShaderPackShots.ServerWork work) {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> work.run(server, server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921())));
   }

   private void go(ShaderPackShots.Place p) {
      this.player((server, sp) -> {
         sp.f_77844715.f_86452611 = true;
         sp.m_11118191();
         sp.f_70275341.m_40197477(p.x, p.y, p.z, p.yaw, p.pitch);

         for (C_70668269 w : server.f_58488472) {
            for (C_42232651 e : new ArrayList<>(w.f_97717459)) {
               if (!(e instanceof C_40996800)) {
                  e.m_96197347();
               }
            }
         }
      });
      this.t.waitTicks(20);
   }

   private void chunks(double atX, double atZ) {
      if (this.deadline == 0L) {
         this.deadline = System.nanoTime() + 30000000000L;
      }

      for (int x = -48; x <= 48; x += 16) {
         for (int z = -48; z <= 48; z += 16) {
            if (this.mc.f_26407825.m_41814513(new C_32594356(atX + x, 64.0, atZ + z)).m_44951106() && System.nanoTime() < this.deadline) {
               this.t.again();
               return;
            }
         }
      }

      this.deadline = 0L;
   }

   private void hold(ShaderPackShots.Place p) {
      this.mc.f_28396371.f_77844715.f_86452611 = true;
      this.mc.f_28396371.f_24826402 = this.mc.f_28396371.f_35148123 = this.mc.f_28396371.f_21201587 = 0.0;
      this.mc.f_28396371.m_12877971(p.x, p.y, p.z, p.yaw, p.pitch);
      this.mc.f_28396371.f_74900774 = this.mc.f_28396371.f_67908378 = this.mc.f_28396371.f_11999391 = p.yaw;
      this.mc.f_28396371.f_45219594 = this.mc.f_28396371.f_96860657 = this.mc.f_28396371.f_67640190 = p.pitch;
      this.mc.f_58088711.f_06955029 = !p.hand;
      this.mc.f_58088711.f_02308280 = p.hand ? 0 : 2;
      C_88708284 glass = p.hand ? new C_88708284(C_53524147.f_21511884, 1, C_62864401.f_36079712.m_79997521()) : null;
      this.mc.f_28396371.f_29439708.m_33431716(this.mc.f_28396371.f_29439708.f_13682807, glass);
      this.mc.f_26407825.m_03846112().m_14925539(100.5, 100.5);
      this.mc.f_26407825.m_03846112().m_77739880(p.hand ? 44.0 : 6.0E7);
   }

   private void loaded(String pack, int dimension) {
      if (!pack.isEmpty()) {
         boolean failed = Shaders.status.startsWith("Failed") || Shaders.status.startsWith("No") || Shaders.status.startsWith("Not");
         if (!Shaders.active() && !failed && System.nanoTime() < this.deadline) {
            this.t.again();
         } else {
            this.off = !Shaders.active();
            this.t.check(pack + " draws in dimension " + dimension, !this.off, Shaders.status + " " + Shaders.errors);
         }
      }
   }

   private void picture(ShaderPackShots.Place p, String pack) {
      File file = new File(
         new File(this.mc.f_25803373, "screenshots"),
         "uitest-pack-" + p.name + "-" + (pack.isEmpty() ? "none" : pack.replaceAll("[^A-Za-z0-9._-]+", "_")) + ".png"
      );
      switch (this.state) {
         case 0:
            this.hold(p);
            this.last = null;
            this.tries = 0;
            this.settledBy = System.nanoTime() + 20000000000L;
            this.state = 1;
            this.t.waitMillis(2500L);
            break;
         case 1:
            this.hold(p);
            Shaders.benchFreezeTime(100.0);
            this.state = 2;
            this.t.waitMillis(1000L);
            break;
         case 2:
            this.hold(p);
            if (p.hand) {
               this.mc.f_49464910.m_86295162(this.mc.f_26407825);
               this.mc.f_26407825.m_35448615(C_53395757.f_08315701, 98.5, 6.0, 92.5, 0.0, 0.0, 0.0, new int[0]);
            }

            try {
               Files.deleteIfExists(file.toPath());
            } catch (IOException var8) {
            }

            this.state = 3;
            this.t.waitMillis(400L);
            break;
         case 3:
            if (!p.hand || Minecraft.m_55160953() % 3000L <= 8L) {
               this.deadline = System.nanoTime() + 5000000000L;
               this.state = 4;
               this.t.shot(file.getName());
            }
            break;
         default:
            BufferedImage image = null;

            try {
               image = file.isFile() ? ImageIO.read(file) : null;
            } catch (IOException var9) {
            }

            if (image == null && System.nanoTime() < this.deadline) {
               this.t.waitMillis(50L);
            } else {
               double change = this.last != null && image != null ? different(this.last, image) : 1.0;
               this.last = image;
               if (++this.tries >= 8 || !(change > 0.002) || System.nanoTime() >= this.settledBy) {
                  this.state = 0;
                  Shaders.benchFreezeTime(false);
                  int colours = image == null ? 0 : colours(image);
                  this.t
                     .check(
                        "picture " + file.getName(),
                        colours > 60,
                        colours + " colours, " + this.tries + " pictures, the last two differ in " + Math.round(change * 10000.0) / 100.0 + "%"
                     );
                  return;
               }

               this.state = 2;
               this.t.waitMillis(700L);
            }
      }

      this.t.again();
   }

   static double different(BufferedImage a, BufferedImage b) {
      if (a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight()) {
         int n = 0;

         for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
               int p = a.getRGB(x, y);
               int q = b.getRGB(x, y);
               if (Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) > 6
                  || Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) > 6
                  || Math.abs((p & 0xFF) - (q & 0xFF)) > 6) {
                  n++;
               }
            }
         }

         return (double)n / (a.getWidth() * a.getHeight());
      } else {
         return 1.0;
      }
   }

   private static int colours(BufferedImage a) {
      Set<Integer> seen = new HashSet<>();

      for (int y = 0; y < a.getHeight(); y += 2) {
         for (int x = 0; x < a.getWidth(); x += 2) {
            seen.add(a.getRGB(x, y));
         }
      }

      return seen.size();
   }

   private void put(int x, int y, int z, C_15815210 s) {
      this.mc.f_26407825.m_38188749(new C_32594356(x, y, z), s, 2);
   }

   private void put(int x, int y, int z, C_81592558 b) {
      this.put(x, y, z, b.m_52891069());
   }

   private void box(int x0, int y0, int z0, int x1, int y1, int z1, C_15815210 s) {
      for (int y = y0; y <= y1; y++) {
         for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
               this.put(x, y, z, s);
            }
         }
      }
   }

   private void tree(int x, int z, int height) {
      this.box(x - 2, 4 + height - 2, z - 2, x + 2, 4 + height - 1, z + 2, C_53524147.f_47832045.m_52891069());
      this.box(x - 1, 4 + height, z - 1, x + 1, 4 + height + 1, z + 1, C_53524147.f_47832045.m_52891069());
      this.box(x, 4, z, x, 4 + height - 1, z, C_53524147.f_20454299.m_52891069());
   }

   private void land() {
      this.box(80, 4, 70, 140, 12, 140, AIR);
      this.box(80, 3, 70, 140, 3, 140, C_53524147.f_49062041.m_52891069());
      this.box(92, 1, 107, 99, 3, 114, C_53524147.f_21368115.m_52891069());
      this.box(92, 0, 107, 99, 0, 114, C_53524147.f_88657968.m_52891069());
      this.tree(106, 112, 5);
      this.tree(90, 120, 7);
      this.tree(114, 122, 6);
      this.box(101, 4, 115, 101, 7, 121, C_53524147.f_25346866.m_52891069());
      this.box(98, 4, 118, 100, 6, 118, C_53524147.f_21511884.m_28027445(C_62864401.f_31667317.m_79997521()));
      this.put(103, 4, 109, C_53524147.f_54372102);
      this.put(104, 4, 108, C_53524147.f_49757434);
      this.put(108, 4, 107, C_53524147.f_00206270);
      this.box(109, 4, 109, 110, 5, 110, C_53524147.f_44006784.m_52891069());
      this.put(107, 4, 109, C_53524147.f_42547304);

      for (int x = 96; x <= 112; x += 2) {
         for (int z = 103; z <= 125; z += 3) {
            if (this.mc.f_26407825.m_64558657(new C_32594356(x, 4, z))
               && this.mc.f_26407825.m_77852500(new C_32594356(x, 3, z)).m_41958956() == C_53524147.f_49062041) {
               this.put(
                  x,
                  4,
                  z,
                  (x + z) % 5 == 0
                     ? C_53524147.f_60361692.m_52891069()
                     : C_53524147.f_61478976.m_52891069().m_58033855(C_21700931.f_73865582, C_17072658.f_17221609)
               );
            }
         }
      }

      this.put(103, 4, 105, C_53524147.f_47321764.m_52891069());
      this.put(103, 5, 105, C_53524147.f_47321764.m_52891069().m_58033855(C_65583979.f_44933766, C_07750259.f_66113957));
      this.t.waitTicks(20);
   }

   private void things() {
      this.spider = new C_83194342(this.mc.f_26407825);
      this.spider.m_42239683(true);
      this.spider.m_12877971(102.5, 4.0, 90.5, 0.0F, 0.0F);
      this.spider.f_50412996 = this.spider.f_28781883 = this.spider.f_21972499 = this.spider.f_14416847 = 0.0F;
      this.mc.f_26407825.m_34714727(-7300, this.spider);
      this.box(95, 4, 86, 97, 6, 86, C_53524147.f_21511884.m_28027445(C_62864401.f_45212634.m_79997521()));
      this.box(104, 4, 86, 106, 6, 86, C_53524147.f_54372102.m_52891069());
      this.t.waitTicks(10);
   }

   private void water() {
      this.box(122, 4, 96, 139, 9, 118, C_53524147.f_62043790.m_52891069());
      this.box(123, 4, 97, 138, 9, 117, C_53524147.f_21368115.m_52891069());
      this.box(127, 4, 108, 128, 6, 109, C_53524147.f_96355427.m_52891069());
      this.box(133, 4, 106, 134, 5, 107, C_53524147.f_44006784.m_52891069());
      this.box(130, 4, 112, 131, 11, 113, C_53524147.f_20454299.m_52891069());
      this.t.waitTicks(20);
   }

   private void nether() {
      this.box(188, 61, 196, 212, 74, 228, C_53524147.f_27272123.m_52891069());
      this.box(189, 64, 197, 211, 73, 227, AIR);
      this.box(191, 63, 206, 198, 63, 220, C_53524147.f_01150505.m_52891069());
      this.box(203, 74, 208, 205, 74, 210, C_53524147.f_54372102.m_52891069());
      this.box(204, 64, 212, 210, 67, 214, C_53524147.f_62259499.m_52891069());
      this.put(203, 64, 206, C_53524147.f_31212988);
      this.box(200, 63, 214, 202, 63, 218, C_53524147.f_37882916.m_52891069());
      this.box(200, 64, 220, 202, 66, 220, C_53524147.f_21511884.m_28027445(C_62864401.f_06081897.m_79997521()));
      this.t.waitTicks(40);
   }

   private void end() {
      this.box(44, 70, -8, 58, 70, 8, C_53524147.f_97447241.m_52891069());
      this.box(48, 71, -5, 49, 75, -4, C_53524147.f_17954586.m_52891069());
      this.put(50, 71, 3, C_53524147.f_54372102);
      this.box(46, 71, 2, 46, 73, 5, C_53524147.f_21511884.m_28027445(C_62864401.f_53440015.m_79997521()));
      this.t.waitTicks(40);
   }

   private record Place(String name, int dimension, double x, double y, double z, float yaw, float pitch, boolean hand, Runnable build) {
   }

   private interface ServerWork {
      void run(C_29144146 var1, C_49202226 var2);
   }
}
