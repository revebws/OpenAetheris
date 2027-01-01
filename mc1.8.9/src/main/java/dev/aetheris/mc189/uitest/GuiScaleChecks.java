package dev.aetheris.mc189.uitest;

import dev.aetheris.core.Module;
import dev.aetheris.hud.GuiScales;
import dev.aetheris.hud.HudElement;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.module.GuiScaleModule;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_17156571;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_21951175;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_43616774;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_44132200;
import net.minecraft.unmapped.C_44722841;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_55778845;
import net.minecraft.unmapped.C_56964626;
import net.minecraft.unmapped.C_57383223;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_65562518;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_78055853;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_84475892;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_86826670;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88375837;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_41649100.C_23425966;
import net.minecraft.unmapped.C_70629407.C_68543320;

final class GuiScaleChecks {
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final GuiScaleModule scales = Features.GUI_SCALE;
   private final List<GuiScaleChecks.Kind> kinds = new ArrayList<>();
   private final C_22967193 chest = new C_22967193("Chest", false, 54);
   private final int[] before = new int[3];
   private final C_88708284[] inventory = new C_88708284[40];
   private final List<Module> switchedOff = new ArrayList<>();
   private C_32594356 at;
   private C_15815210 ground;
   private long time;
   private C_57526564 difficulty;
   private C_44722841 horse;
   private C_56964626 villager;
   private long deadline;
   private float yaw;
   private float pitch;

   GuiScaleChecks(UiTestController t) {
      this.t = t;
      this.kinds.add(new GuiScaleChecks.Kind("inventory", C_85589673.class, null, null));
      this.kinds.add(new GuiScaleChecks.Kind("chest", C_80147496.class, null, (w, p, b) -> p.m_28772528(this.chest)));
      this.kinds.add(new GuiScaleChecks.Kind("crafting table", C_28000924.class, C_53524147.f_99351527, (w, p, b) -> p.m_41975485(new C_68543320(w, b))));
      this.container("furnace", C_21951175.class, C_53524147.f_59963875);
      this.kinds.add(new GuiScaleChecks.Kind("anvil", C_44132200.class, C_53524147.f_05879042, (w, p, b) -> p.m_41975485(new C_23425966(w, b))));
      this.kinds
         .add(new GuiScaleChecks.Kind("enchanting table", C_88375837.class, C_53524147.f_87574582, (w, p, b) -> p.m_41975485((C_57383223)w.m_40611090(b))));
      this.container("brewing stand", C_17156571.class, C_53524147.f_51068321);
      this.container("beacon", C_55778845.class, C_53524147.f_61406304);
      this.container("hopper", C_78055853.class, C_53524147.f_61541155);
      this.container("dispenser", C_65562518.class, C_53524147.f_05158665);
      this.kinds.add(new GuiScaleChecks.Kind("villager", C_86826670.class, null, (w, p, b) -> {
         this.villager.m_29342702(p);
         p.m_83573048(this.villager);
      }));
      this.kinds.add(new GuiScaleChecks.Kind("horse", C_84475892.class, null, (w, p, b) -> this.horse.m_31529820(p)));
      this.kinds.add(new GuiScaleChecks.Kind("creative inventory", C_70699216.class, null, null));
   }

   private void container(String name, Class<? extends C_87711245> screen, C_81592558 block) {
      this.kinds.add(new GuiScaleChecks.Kind(name, screen, block, (w, p, b) -> p.m_28772528((C_43616774)w.m_40611090(b))));
   }

   void build(boolean all) {
      List<String> some = List.of("chest", "inventory", "enchanting table");
      this.prepare();
      if (all) {
         this.pictures();
      }

      this.likeTheGame(all ? List.of("chest", "crafting table", "furnace", "dispenser") : List.of("chest"));

      for (GuiScaleChecks.Kind k : this.kinds) {
         if (all || some.contains(k.name)) {
            this.slots(
               k,
               new GuiScaleChecks.Choice(0, GuiScales.Size.SMALL, 0.0),
               new GuiScaleChecks.Choice(0, GuiScales.Size.MEDIUM, 0.13),
               new GuiScaleChecks.Choice(1, GuiScales.Size.LARGE, 0.0),
               new GuiScaleChecks.Choice(1, GuiScales.Size.AUTO, -0.21)
            );
         }
      }

      this.clicksReachTheServer();
      this.window(701, 503);

      for (GuiScaleChecks.Kind kx : this.kinds) {
         if (some.contains(kx.name)) {
            this.slots(
               kx,
               new GuiScaleChecks.Choice(0, GuiScales.Size.AUTO, -0.5),
               new GuiScaleChecks.Choice(0, GuiScales.Size.MEDIUM, 0.1),
               new GuiScaleChecks.Choice(1, GuiScales.Size.LARGE, 0.0),
               new GuiScaleChecks.Choice(0, GuiScales.Size.AUTO, 0.5)
            );
         }
      }

      this.window(0, 0);
      this.whileOpen();
      this.editor();
      this.spectator();
      this.restore();
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private void server(Consumer<C_49202226> what) {
      C_29144146 server = this.mc.m_37046522();
      UUID id = this.mc.f_28396371.m_90846921();
      server.m_78135006(() -> what.accept(server.m_49852985().m_26937057(id)));
   }

   private void gameMode(C_36868821 mode) {
      this.server(p -> p.m_51816941(mode));
   }

   private boolean waited(boolean holds) {
      if (this.deadline == 0L) {
         this.deadline = System.nanoTime() + 3000000000L;
      }

      if (!holds && System.nanoTime() < this.deadline) {
         this.t.again();
         this.t.waitMillis(50L);
         return false;
      } else {
         this.deadline = 0L;
         return true;
      }
   }

   private static void set(GuiScaleModule.Target target, GuiScales.Size size, double adjust) {
      target.size.set(size);
      target.adjust.set(adjust);
   }

   private GuiScaleModule.Target target(GuiScaleChecks.Kind k) {
      String var2 = k.name;

      return switch (var2) {
         case "inventory" -> this.scales.inventory;
         case "creative inventory", "horse" -> this.scales.miscInventory;
         case "chest" -> this.scales.chest;
         case "crafting table" -> this.scales.craftingTable;
         default -> this.scales.miscContainer;
      };
   }

   private GuiScaleChecks.Kind kind(String name) {
      return this.kinds.stream().filter(k -> k.name.equals(name)).findFirst().orElseThrow();
   }

   private void prepare() {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.before[0] = this.mc.f_31800787;
         this.before[1] = this.mc.f_74192110;
         this.before[2] = this.mc.f_58088711.f_16434998;
         this.yaw = this.mc.f_28396371.f_80130373;
         this.pitch = this.mc.f_28396371.f_03549461;

         for (Module m : this.t.core.modules.getHudModules()) {
            if (m.isEnabled()) {
               m.setEnabled(false);
               this.switchedOff.add(m);
            }
         }

         this.t.core.modules.overlay.reset();
         this.scales.resetSettings();
         this.at = new C_32594356(this.mc.f_28396371).m_78204897(-3, -1, 3);
         this.difficulty = this.mc.f_26407825.m_94969461();
         this.server(p -> {
            C_64041439 w = p.f_94306729;
            this.ground = w.m_77852500(this.at);
            this.time = w.m_08839739();
            w.m_44107872(6000L);
            this.mc.m_37046522().m_92698909(C_57526564.f_55214254);

            for (int i = 0; i < this.inventory.length; i++) {
               this.inventory[i] = p.f_29439708.m_87969967(i);
               p.f_29439708.m_33431716(i, null);
            }

            p.f_29439708.m_33431716(0, new C_88708284(C_97448347.f_77207181));
            p.f_29439708.m_33431716(1, new C_88708284(C_97448347.f_09748618));
            p.f_29439708.m_33431716(2, new C_88708284(C_53524147.f_06064716, 64, 14));
            p.f_29439708.m_33431716(3, new C_88708284(C_97448347.f_75193511, 5));
            p.f_29439708.m_33431716(7, new C_88708284(C_53524147.f_99351527, 3));
            p.f_29439708.m_33431716(20, new C_88708284(C_97448347.f_33874951, 32));
            p.f_29439708.m_33431716(38, new C_88708284(C_97448347.f_58688586));
            p.f_67740326.m_00582195();

            for (int i = 0; i < this.chest.m_54518913(); i++) {
               this.chest.m_33431716(i, new C_88708284(C_53524147.f_06064716, i + 1, i % 16));
            }

            this.horse = new C_44722841(w);
            this.horse.m_78853498(true);
            spawn(w, this.horse, p, 2);
            this.villager = new C_56964626(w);
            spawn(w, this.villager, p, -2);
         });
         this.t.waitTicks(20);
      });
   }

   private static void spawn(C_64041439 w, C_21461336 e, C_49202226 p, int aside) {
      e.m_42239683(true);
      e.m_70517412(p.f_78826675 + aside, p.f_31030949, p.f_97691941 - 3.0);
      w.m_09670988(e);
   }

   private void restore() {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.server(p -> {
            this.horse.m_96197347();
            this.villager.m_96197347();

            for (C_06774341 e : p.f_94306729.m_11058721(C_06774341.class, p.m_41837471().m_76425512(16.0, 16.0, 16.0))) {
               e.m_96197347();
            }

            p.f_94306729.m_19433688(this.at, this.ground);
            p.f_94306729.m_44107872(this.time);
            this.mc.m_37046522().m_92698909(this.difficulty);

            for (int i = 0; i < this.inventory.length; i++) {
               p.f_29439708.m_33431716(i, this.inventory[i]);
            }

            p.f_67740326.m_00582195();
         });
         this.gameMode(C_36868821.f_11202516);
         this.server(p -> p.f_70275341.m_40197477(p.f_78826675, Math.round(p.f_31030949), p.f_97691941, this.yaw, this.pitch));
         this.scales.resetSettings();
         this.t.core.modules.overlay.reset();
         this.mc.f_58088711.f_16434998 = this.before[2];
         this.mc.f_28396371.f_29439708.f_13682807 = 0;
         this.mc.f_28396371.f_80130373 = this.yaw;
         this.mc.f_28396371.f_03549461 = this.pitch;
         this.mc.f_28235293.m_20387035().m_41669221();

         for (Module m : this.switchedOff) {
            m.setEnabled(true);
         }

         this.t.waitTicks(10);
      });
   }

   private void window(int w, int h) {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.t.changeResolution(w == 0 ? this.before[0] : w, h == 0 ? this.before[1] : h);
         this.t.waitTicks(5);
      });
   }

   private void open(GuiScaleChecks.Kind k) {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.gameMode(k.name.startsWith("creative") ? C_36868821.f_11202516 : C_36868821.f_41548459);
         if (k.block != null) {
            this.server(p -> p.f_94306729.m_19433688(this.at, k.block.m_52891069()));
         }

         this.t.waitTicks(4);
      });
      this.step(() -> {
         if (k.open != null) {
            this.server(p -> k.open.run(p.f_94306729, p, this.at));
         } else if (k.screen == C_85589673.class) {
            this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         } else {
            this.mc.m_52715402(new C_70699216(this.mc.f_28396371));
         }
      });
      this.step(() -> {
         boolean there = k.screen.isInstance(this.mc.f_70816363);
         if (this.waited(there)) {
            if (!there) {
               this.t.check("GUI Scale: the " + k.name + " opens", false, String.valueOf(this.mc.f_70816363));
            }

            this.t.waitTicks(2);
         }
      });
   }

   private void close() {
      this.step(() -> {
         if (this.mc.f_70816363 instanceof C_87711245) {
            this.mc.f_28396371.m_13107648();
         }

         this.t.waitTicks(3);
      });
   }

   private double wanted(GuiScaleChecks.Kind k, GuiScaleChecks.Choice c) {
      int most = c.size == GuiScales.Size.SMALL ? 1 : (c.size == GuiScales.Size.MEDIUM ? 2 : (c.size == GuiScales.Size.LARGE ? 3 : 1000));
      int f = 1;

      while (f < most && this.mc.f_31800787 / (f + 1) >= 320 && this.mc.f_74192110 / (f + 1) >= 240) {
         f++;
      }

      String h = k.name;

      int w = switch (h) {
         case "beacon" -> 230;
         case "creative inventory" -> 195;
         default -> 176;
      };
      String var10 = k.name;

      int h_364 = switch (var10) {
         case "beacon" -> 219;
         case "chest" -> 222;
         case "creative inventory" -> 192;
         case "hopper" -> 133;
         default -> 166;
      };
      if (k.name.endsWith("inventory") && !this.t.core.modules.client.centredInventory.get()) {
         w += 128;
      }

      double fits = Math.min((double)this.mc.f_31800787 / w, (double)this.mc.f_74192110 / h_364);
      return Math.min(f * Math.pow(4.0, c.adjust), Math.max((double)f, fits));
   }

   private static int pixel(double units, double scale) {
      return (int)Math.ceil(units * scale - 0.5);
   }

   private void slots(GuiScaleChecks.Kind k, GuiScaleChecks.Choice... choices) {
      this.open(k);

      for (GuiScaleChecks.Choice c : choices) {
         double[] s = new double[1];
         List<String> wrong = new ArrayList<>();
         int[] tried = new int[2];
         this.step(() -> {
            this.mc.f_58088711.f_16434998 = c.game;
            set(this.target(k), c.size, c.adjust);
            this.scales.setEnabled(true);
            s[0] = this.wanted(k, c);
            this.t.point(0, 0);
            this.t.waitTicks(2);
         });

         for (int corner = 0; corner < 4; corner++) {
            this.corner(corner % 2 == 0 ? -1 : 1, corner < 2 ? -1 : 1, s, tried, wrong);
         }

         this.step(
            () -> {
               C_85740840 g = this.mc.f_70816363;
               boolean laid = g != null
                  && g.f_05230747 == (int)Math.ceil(this.mc.f_31800787 / s[0] - 1.0E-6)
                  && g.f_07021018 == (int)Math.ceil(this.mc.f_74192110 / s[0] - 1.0E-6);
               this.t
                  .check(
                     "GUI Scale: "
                        + k.name
                        + " at "
                        + c
                        + ", "
                        + this.mc.f_31800787
                        + "x"
                        + this.mc.f_74192110
                        + ": what is under the pointer is clicked, to the pixel, and all four corners are in the window",
                     laid && wrong.isEmpty() && tried[0] == 4,
                     String.format(Locale.ROOT, "%.3f pixels per unit, %d slots clicked, %d pixels beside one", s[0], tried[0], tried[1])
                        + (laid ? "" : ", laid out for " + (g == null ? "nothing" : g.f_05230747 + "x" + g.f_07021018))
                        + (wrong.isEmpty() ? "" : ": " + wrong)
                  );
               if (k.screen == C_70699216.class) {
                  this.mc.f_28396371.f_29439708.m_74385138(null);
               }

               if (c == choices[1]) {
                  this.t.point(0, 0);
                  this.t.shotAfter("uitest-97-guiscale-" + k.name.replace(' ', '-') + (this.mc.f_31800787 < 1000 ? "-small-window" : "") + ".png", 3);
               }
            }
         );
      }

      this.close();
   }

   private void corner(int dx, int dy, double[] scale, int[] tried, List<String> wrong) {
      C_12356698[] slot = new C_12356698[1];
      this.step(() -> {
         if (this.mc.f_70816363 instanceof C_87711245 g) {
            slot[0] = furthest(g, dx, dy);
            int[] var9 = point(g, slot[0], dx, dy, scale[0], 0);
            if (this.inside(var9)) {
               tried[0]++;
               this.t.point(var9[0], var9[1]);
               KeyInjector.leftClick();
            }

            this.t.waitTicks(2);
         } else {
            wrong.add("no screen");
         }
      });
      this.step(() -> {
         if (this.mc.f_70816363 instanceof C_87711245 g && slot[0] != null) {
            int[] p = point(g, slot[0], dx, dy, scale[0], 0);
            if (this.inside(p)) {
               C_12356698 hit = ((GuiContainerAccessor)g).aetheris$clickedSlot();
               C_12356698 over = ((GuiContainerAccessor)g).aetheris$hoveredSlot();
               if (hit != slot[0] || over != slot[0]) {
                  wrong.add(dx + "/" + dy + ": slot " + slot[0].f_00184299 + ", clicked " + number(hit) + ", pointed at " + number(over));
               }
            }

            int[] q = point(g, slot[0], dx, dy, scale[0], 1);
            if (this.inside(q)) {
               tried[1]++;
               this.t.point(q[0], q[1]);
            }

            this.t.waitTicks(2);
         }
      });
      this.step(
         () -> {
            if (this.mc.f_70816363 instanceof C_87711245 g
               && slot[0] != null
               && this.inside(point(g, slot[0], dx, dy, scale[0], 1))
               && ((GuiContainerAccessor)g).aetheris$hoveredSlot() == slot[0]) {
               wrong.add(dx + "/" + dy + ": still slot " + slot[0].f_00184299 + " one pixel further out");
            }
         }
      );
   }

   private static String number(C_12356698 s) {
      return s == null ? "none" : String.valueOf(s.f_00184299);
   }

   private boolean inside(int[] p) {
      return p[0] >= 0 && p[1] >= 0 && p[0] < this.mc.f_31800787 && p[1] < this.mc.f_74192110;
   }

   private static C_12356698 furthest(C_87711245 g, int dx, int dy) {
      C_12356698 best = null;

      for (C_12356698 s : g.f_76651046.f_84566804) {
         if (s.f_95205544 >= 0 && s.f_40293340 >= 0 && (best == null || dx * (s.f_95205544 - best.f_95205544) + dy * (s.f_40293340 - best.f_40293340) > 0)) {
            best = s;
         }
      }

      return best;
   }

   private static int[] point(C_87711245 g, C_12356698 s, int dx, int dy, double scale, int beyond) {
      GuiContainerAccessor c = (GuiContainerAccessor)g;
      int x = c.aetheris$guiLeft() + s.f_95205544 - 1;
      int y = c.aetheris$guiTop() + s.f_40293340 - 1;
      return new int[]{
         (dx < 0 ? pixel(x, scale) : pixel(x + 18, scale) - 1) + dx * beyond, (dy < 0 ? pixel(y, scale) : pixel(y + 18, scale) - 1) + dy * beyond
      };
   }

   private void clicksReachTheServer() {
      C_88708284[] held = new C_88708284[2];
      GuiScaleChecks.Choice c = new GuiScaleChecks.Choice(0, GuiScales.Size.MEDIUM, -0.17);
      this.open(this.kind("chest"));
      this.step(() -> {
         this.mc.f_58088711.f_16434998 = c.game;
         set(this.scales.chest, c.size, c.adjust);
         this.scales.setEnabled(true);
         this.t.waitTicks(2);
      });

      for (int click = 0; click < 2; click++) {
         int d = click == 0 ? 1 : -1;
         this.step(() -> {
            C_87711245 g = (C_87711245)this.mc.f_70816363;
            int[] p = point(g, g.f_76651046.m_89372629(52), d, d, this.wanted(this.kind("chest"), c), 0);
            this.t.point(p[0], p[1]);
            KeyInjector.leftClick();
            this.t.waitTicks(10);
         });
         this.step(() -> {
            held[0] = this.mc.f_28396371.f_29439708.m_54140007();
            this.server(p -> held[1] = p.f_29439708.m_54140007());
            this.t.waitTicks(3);
         });
         this.step(
            () -> {
               C_88708284 left = this.chest.m_87969967(52);
               boolean ok = d > 0 ? held[0] != null && held[0].f_60602012 == 53 && left == null : held[0] == null && left != null && left.f_60602012 == 53;
               this.t
                  .check(
                     d > 0 ? "GUI Scale: the server has the item that was clicked" : "GUI Scale: and has it back in the slot where it was let go",
                     ok && C_88708284.m_43197284(held[0], held[1]),
                     held[0] + ", server " + held[1] + ", slot " + left
                  );
            }
         );
      }

      this.close();
   }

   private File file(String name) {
      return new File(new File(this.mc.f_25803373, "screenshots"), name);
   }

   private void shot(String name) {
      this.file(name).delete();
      this.t.shotAfter(name, 3);
   }

   private static BufferedImage read(File f) {
      try {
         return f.isFile() ? ImageIO.read(f) : null;
      } catch (Exception var2) {
         return null;
      }
   }

   private void compare(String what, String a, String b, BiPredicate<Integer, Integer> counts) {
      this.step(
         () -> {
            BufferedImage one = read(this.file(a));
            BufferedImage two = read(this.file(b));
            if (this.waited(one != null && two != null)) {
               if (one != null && two != null) {
                  int other = 0;
                  int all = 0;
                  int minX = 99999;
                  int minY = 99999;
                  int maxX = -1;
                  int maxY = -1;
                  int most = 0;

                  for (int y = 0; y < one.getHeight(); y++) {
                     for (int x = 0; x < one.getWidth(); x++) {
                        if (counts.test(x, y)) {
                           all++;
                           int p = one.getRGB(x, y);
                           int q = two.getRGB(x, y);
                           if ((p & 16777215) != (q & 16777215)) {
                              other++;
                              minX = Math.min(minX, x);
                              minY = Math.min(minY, y);
                              maxX = Math.max(maxX, x);
                              maxY = Math.max(maxY, y);

                              for (int shift = 0; shift < 24; shift += 8) {
                                 most = Math.max(most, Math.abs((p >> shift & 0xFF) - (q >> shift & 0xFF)));
                              }
                           }
                        }
                     }
                  }

                  this.t
                     .check(
                        what,
                        all > 0 && other == 0,
                        other
                           + " of "
                           + all
                           + " pixels differ"
                           + (other == 0 ? "" : ", by up to " + most + " of 255, between " + minX + "," + minY + " and " + maxX + "," + maxY)
                     );
               } else {
                  this.t.check(what, false, "no pictures");
               }
            }
         }
      );
   }

   private void likeTheGame(List<String> containers) {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.gameMode(C_36868821.f_41548459);
         this.server(p -> p.m_78327552().m_69802183(20, 1.0F));
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 90.0F;
         this.t.waitTicks(60);
      });

      for (int[] pair : new int[][]{{1, 2}, {1, 3}, {1, 0}, {3, 1}, {3, 2}}) {
         int game = pair[0];
         int own = pair[1];
         String name = "uitest-97-guiscale-hud-" + game + "-" + own;
         this.step(() -> {
            this.scales.setEnabled(false);
            this.mc.f_58088711.f_16434998 = own;
            this.t.waitTicks(2);
         });
         this.step(() -> this.shot(name + "-game.png"));
         this.step(() -> {
            this.mc.f_58088711.f_16434998 = game;
            this.scales.resetSettings();
            set(this.scales.hotbar, GuiScales.Size.of(own), 0.0);
            set(this.scales.crosshair, GuiScales.Size.of(own), 0.0);
            this.scales.setEnabled(true);
            this.t.waitTicks(2);
         });
         this.step(() -> this.shot(name + ".png"));
         this.compare(
            "GUI Scale: hotbar, bars and crosshair at " + GuiScales.Size.of(own) + " in GUI scale " + GuiScales.Size.of(game) + " are the game's own picture",
            name + "-game.png",
            name + ".png",
            (x, y) -> true
         );
      }

      for (String kind : containers) {
         for (int own : new int[]{1, 3}) {
            this.likeTheGame(this.kind(kind), own);
         }
      }
   }

   private void likeTheGame(GuiScaleChecks.Kind k, int own) {
      String name = "uitest-97-guiscale-like-" + k.name.replace(' ', '-') + "-" + own;
      int[] panel = new int[2];
      this.step(() -> {
         this.scales.setEnabled(false);
         this.mc.f_58088711.f_16434998 = own;
      });
      this.open(k);
      this.step(() -> {
         this.t.point(0, 0);
         this.t.waitTicks(2);
      });
      this.step(() -> this.shot(name + "-game.png"));
      this.step(() -> {
         this.mc.f_58088711.f_16434998 = 2;
         this.scales.resetSettings();

         for (GuiScaleModule.Target target : List.of(this.scales.hotbar, this.scales.crosshair, this.target(k))) {
            set(target, GuiScales.Size.of(own), 0.0);
         }

         this.scales.setEnabled(true);
         C_43718703 game = new C_43718703(this.mc);
         this.mc.f_70816363.m_95528742(this.mc, game.m_39119333(), game.m_16103615());
         this.t.waitTicks(2);
      });
      this.step(() -> this.shot(name + ".png"));
      this.step(() -> {
         if (this.mc.f_70816363 instanceof GuiContainerAccessor c) {
            panel[0] = (c.aetheris$guiLeft() + c.aetheris$xSize()) * own;
            panel[1] = (c.aetheris$guiTop() + c.aetheris$ySize()) * own;
         }
      });
      this.compare(
         "GUI Scale: the " + k.name + " at " + GuiScales.Size.of(own) + " is the game's own picture",
         name + "-game.png",
         name + ".png",
         (x, y) -> x < this.mc.f_31800787 / 2 || y < this.mc.f_74192110 / 2 || x < panel[0] && y < panel[1]
      );
      this.close();
   }

   private void pictures() {
      this.step(() -> {
         this.gameMode(C_36868821.f_41548459);
         this.mc.f_58088711.f_16434998 = 2;
         AetherisScreen menu = new AetherisScreen(null);
         this.mc.m_52715402(menu);
         menu.openModule(this.scales);
         this.t.waitTicks(10);
      });
      this.step(() -> this.t.shotAfter("uitest-97-guiscale-page.png", 4));
      this.step(() -> {
         this.t.menu().scrollToEnd();
         this.t.waitTicks(10);
      });
      this.step(() -> this.t.shotAfter("uitest-97-guiscale-page-end.png", 4));
      this.step(() -> {
         this.mc.m_52715402(null);
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 8.0F;
         this.scales.resetSettings();
         this.scales.setEnabled(true);
      });

      for (GuiScales.Size s : new GuiScales.Size[]{GuiScales.Size.SMALL, GuiScales.Size.MEDIUM, GuiScales.Size.LARGE}) {
         String end = "-" + s.name().toLowerCase(Locale.ROOT) + ".png";

         for (String kind : new String[]{"inventory", "chest"}) {
            this.open(this.kind(kind));
            this.step(() -> {
               this.t.point(0, 0);

               for (GuiScaleModule.Target target : List.of(this.scales.inventory, this.scales.chest, this.scales.hotbar, this.scales.crosshair)) {
                  set(target, s, 0.0);
               }

               this.t.shotAfter("uitest-97-guiscale-" + kind + end, 3);
            });
            this.close();
         }

         this.step(this::talk);
         this.step(() -> this.t.shotAfter("uitest-97-guiscale-hotbar" + end, 1));
      }

      this.step(() -> {
         this.mc.f_58088711.f_16434998 = 0;
         set(this.scales.hotbar, GuiScales.Size.AUTO, 0.25);
         this.talk();
      });
      this.step(() -> this.t.shotAfter("uitest-97-guiscale-hotbar-over-chat.png", 1));
      this.step(
         () -> {
            this.t
               .check(
                  "GUI Scale: the chat and the action bar go up with a hotbar that reaches them",
                  Overlay.chatLift(this.mc) > 0.0F && Overlay.actionBarLift(this.mc) > 0.0F,
                  Overlay.chatLift(this.mc) + " / " + Overlay.actionBarLift(this.mc)
               );
            this.mc.f_28235293.m_20387035().m_41669221();
            this.scales.resetSettings();
         }
      );
   }

   private void talk() {
      for (int i = 1; i <= 4; i++) {
         this.mc.f_28235293.m_20387035().m_01836522(new C_69136080("Chat message " + i + " is long enough to reach the hotbar"));
      }

      this.mc.f_28235293.m_62518566("Action bar text", false);
      this.mc.f_28396371.f_29439708.f_13682807 = (this.mc.f_28396371.f_29439708.f_13682807 + 1) % 3;
      this.t.waitTicks(4);
   }

   private void whileOpen() {
      int[] width = new int[3];
      this.step(() -> {
         this.mc.f_58088711.f_16434998 = 2;
         this.scales.resetSettings();
      });
      this.open(this.kind("chest"));
      this.step(() -> {
         width[0] = this.mc.f_70816363.f_05230747;
         set(this.scales.chest, GuiScales.Size.LARGE, 0.0);
         this.scales.setEnabled(true);
         this.t.waitTicks(1);
      });
      this.step(() -> {
         width[1] = this.mc.f_70816363.f_05230747;
         this.scales.setEnabled(false);
         this.t.waitTicks(1);
      });
      this.step(
         () -> {
            width[2] = this.mc.f_70816363.f_05230747;
            this.t
               .check(
                  "GUI Scale: an open chest changes at once, and back when the module goes off",
                  width[1] < width[0] && width[2] == width[0],
                  width[0] + " -> " + width[1] + " -> " + width[2]
               );
         }
      );
      this.close();
   }

   private void editor() {
      HudEditorScreen[] editor = new HudEditorScreen[1];
      float[] was = new float[2];
      this.step(() -> {
         this.gameMode(C_36868821.f_41548459);
         this.mc.f_58088711.f_16434998 = 2;
         this.scales.resetSettings();
         this.t.waitTicks(4);
      });
      this.step(() -> {
         editor[0] = new HudEditorScreen(null);
         this.mc.m_52715402(editor[0]);
         this.t.waitTicks(4);
      });
      this.step(() -> {
         HudElement e = Overlay.HOTBAR.getElement();
         float right = e.left(editor[0].getHudWidth()) + e.scaledWidth();
         was[0] = e.top(editor[0].getHudHeight());
         this.t.dragHud(editor[0], right, was[0], right + 45.0F, was[0] - 24.0F);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            HudElement e = Overlay.HOTBAR.getElement();
            was[1] = e.getScale();
            boolean others = this.scales.chest.scale() == 2.0 && this.scales.inventory.scale() == 2.0 && this.scales.crosshair.scale() == 2.0;
            this.t
               .check(
                  "HUD editor: a corner of the hotbar changes its adjustment in GUI Scale and nothing else",
                  this.scales.isEnabled()
                     && !Overlay.HOTBAR.isMoved()
                     && others
                     && was[1] > 1.4F
                     && was[1] < 1.6F
                     && Math.abs(this.scales.hotbarRatio() - was[1]) < 1.0E-4F
                     && e.top(editor[0].getHudHeight()) < was[0],
                  "x " + was[1] + ", adjustment " + this.scales.hotbar.adjust.get() + ", others " + others
               );
            this.t.shotAfter("uitest-97-guiscale-editor.png", 3);
         }
      );
      this.step(() -> {
         KeyInjector.down(29);
         this.t.waitTicks(2);
      });
      this.step(
         () -> {
            editor[0].injectKey('\u0000', 44);
            boolean off = !this.scales.isEnabled();
            editor[0].injectKey('\u0000', 21);
            KeyInjector.up(29);
            this.t.waitTicks(2);
            this.t
               .check(
                  "HUD editor: Ctrl+Z takes the hotbar's size back, Ctrl+Y gives it again",
                  off && this.scales.isEnabled() && this.scales.hotbarRatio() == was[1],
                  off + ", x " + this.scales.hotbarRatio()
               );
         }
      );
      this.step(() -> {
         Overlay.HOTBAR.resetLayout();
         this.t.waitTicks(2);
      });
      this.step(
         () -> {
            float scale = Overlay.HOTBAR.getElement().getScale();
            this.t
               .check(
                  "HUD editor: a reset hotbar has the game's size, and the module is off again with its first values",
                  !this.scales.isEnabled() && scale == 1.0F && this.scales.getSettings().stream().allMatch(s -> s.isDefault()),
                  "x " + scale
               );
            this.mc.m_52715402(null);
         }
      );
   }

   private void spectator() {
      this.step(() -> {
         this.gameMode(C_36868821.f_72834269);
         this.mc.f_58088711.f_16434998 = 2;
         this.scales.resetSettings();
         set(this.scales.hotbar, GuiScales.Size.LARGE, 0.0);
         this.scales.setEnabled(true);
         this.t.waitTicks(6);
      });
      this.step(() -> {
         KeyInjector.tap(2);
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.shotAfter("uitest-97-guiscale-spectator.png", 2));
   }

   private record Choice(int game, GuiScales.Size size, double adjust) {
      @Override
      public String toString() {
         return this.size + String.format(Locale.ROOT, " %+.2f", this.adjust) + " in GUI scale " + GuiScales.Size.of(this.game);
      }
   }

   private record Kind(String name, Class<? extends C_87711245> screen, C_81592558 block, GuiScaleChecks.Open open) {
   }

   private interface Open {
      void run(C_64041439 var1, C_49202226 var2, C_32594356 var3);
   }
}
