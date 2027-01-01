package dev.aetheris.mc189.uitest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.core.ClientSettings;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.CellsSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.EntityAbShot;
import dev.aetheris.mc189.features.Ambience;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.HitSound;
import dev.aetheris.mc189.features.Hitboxes;
import dev.aetheris.mc189.features.LowHealth;
import dev.aetheris.mc189.features.SlotLock;
import dev.aetheris.mc189.features.Zoom;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.Widgets;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.hud.HudIcons;
import dev.aetheris.mc189.input.SneakToggle;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.mc189.modules.PvpModules;
import dev.aetheris.module.FpsCounterModule;
import dev.aetheris.module.ToggleSneakModule;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87105418;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.input.Keyboard;

final class FeatureChecks {
   private static final String PROFILE = "uitest features";
   private static final int GREEN = -16711936;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final C_88708284[] inventory = new C_88708284[36];
   private C_57526564 difficulty;
   private int clouds;
   private static final int REGION = 24;
   private static final String SNEAKS = "client true, server true, held true";
   private static final String STANDS = "client false, server false, held false";

   FeatureChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.start();
      this.rainbow();
      this.itemCounter();
      this.lowHealth();
      this.crosshair();
      this.hitSound();
      this.toggleSneak();
      this.smaller();
      this.slots();
      this.iconsTogether();
      this.underTabList();
      this.hitboxes();
      this.search();
      this.menuKeyWhileTyping();
      this.menuSizes();
      this.ambienceAtJoin();
      this.end();
   }

   void buildCost() {
      ModuleChecks cost = new ModuleChecks(this.t);
      cost.costStart();
      this.start();
      if (!"inventory".equals(System.getProperty("aetheris.uitest.cost"))) {
         LowHealth low = Features.LOW_HEALTH;
         FpsCounterModule fps = this.t.core.fpsCounter;
         cost.compare("nothing (the noise)", () -> {}, () -> {});
         cost.compare("Low Health, Hit Sound, Toggle Sneak, Slot Lock and Item Pickups on, nothing shown", () -> this.waiting(true), () -> this.waiting(false));
         cost.compare("FPS counter: rainbow text", () -> {
            fps.setEnabled(true);
            fps.textColor.setRainbow(25);
         }, () -> {
            fps.setEnabled(true);
            fps.textColor.setRainbow(0);
         });
         cost.compare(
            "Crosshair: a drawing instead of the game's own", () -> this.set("crosshair", "\"shape\":\"DRAWN\""), () -> PvpModules.CROSSHAIR.resetSettings()
         );
         this.fillInventory(true);
         this.inventoryCost(cost);
         this.step(() -> this.onServer(() -> this.serverPlayer().m_40441167(3.0F)));
         this.step(() -> this.t.waitTicks(20));
         cost.compare("Low Health shown at 1.5 hearts", () -> low.setEnabled(true), () -> low.setEnabled(false));
         this.fillInventory(false);
         this.step(fps::resetSettings);
         this.end();
      } else {
         this.fillInventory(true);
         long settle = Math.max(1, Integer.getInteger("aetheris.uitest.settle", 20)) * 1000L / 8L;

         for (int i = 0; i < 8; i++) {
            boolean apart = (i & 1) == 0;
            this.step(() -> {
               this.module("inventory").setEnabled(true);
               HudIcons.apart = apart;
               this.t.waitMillis(settle);
            });
         }

         cost.compare("nothing (the noise)", () -> {}, () -> {});

         for (int i = 0; i < 3; i++) {
            this.inventoryCost(cost);
         }

         this.fillInventory(false);
         this.end();
      }
   }

   private void fillInventory(boolean full) {
      this.step(() -> {
         for (int i = 9; i < 36; i++) {
            this.give(i, !full ? null : new C_88708284(i % 3 == 0 ? C_97448347.f_80605201 : (i % 3 == 1 ? C_97448347.f_75193511 : C_97448347.f_33874951), i));
         }

         this.gameMode(full ? C_36868821.f_41548459 : C_36868821.f_11202516);
         this.onServer(() -> this.serverPlayer().m_40441167(20.0F));
         this.t.waitTicks(20);
      });
   }

   private void inventoryCost(ModuleChecks cost) {
      cost.compare("Inventory with 27 stacks", () -> {
         HudIcons.apart = false;
         this.module("inventory").setEnabled(true);
      }, () -> this.module("inventory").setEnabled(false));
      cost.compare("Inventory with 27 stacks: icons in one go, against one by one", () -> HudIcons.apart = false, () -> {
         this.module("inventory").setEnabled(true);
         HudIcons.apart = true;
      });
      this.step(() -> {
         HudIcons.apart = false;
         this.module("inventory").setEnabled(false);
      });
   }

   private void waiting(boolean on) {
      for (Module m : new Module[]{Features.LOW_HEALTH, Features.HIT_SOUND, Features.TOGGLE_SNEAK, Features.SLOT_LOCK, this.module("itempickups")}) {
         m.setEnabled(on);
      }
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private Module module(String id) {
      return this.t.core.modules.get(id);
   }

   private static JsonObject json(String text) {
      return new JsonParser().parse(text).getAsJsonObject();
   }

   private void set(String id, String settings) {
      this.module(id).apply(json("{\"enabled\":true,\"settings\":{" + settings + "}}"));
   }

   private void openModule(Module m) {
      AetherisScreen screen = new AetherisScreen(null);
      this.mc.m_52715402(screen);
      screen.openModule(m);
      this.t.waitMillis(300L);
   }

   private C_49202226 serverPlayer() {
      return this.mc.m_37046522().m_49852985().m_26937057(this.mc.f_28396371.m_90846921());
   }

   private void onServer(Runnable task) {
      this.mc.m_37046522().m_78135006(task);
   }

   private void gameMode(C_36868821 mode) {
      this.onServer(() -> this.serverPlayer().m_51816941(mode));
   }

   private void hold(int slot, C_88708284 stack) {
      this.mc.f_28396371.f_29439708.f_35249023[slot] = stack;
   }

   private void look(float pitch) {
      this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = pitch;
   }

   private int factor() {
      return new C_43718703(this.mc).m_51467571();
   }

   private void shot(String name, FeatureChecks.ImageCheck use) {
      this.step(() -> this.t.postShotNamed(name));
      this.step(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null) {
            use.look(image);
         } else if (System.nanoTime() >= this.t.deadline) {
            this.t.check("screenshot " + name, false, "not written");
         }
      });
   }

   private void start() {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.difficulty = this.mc.f_26407825.m_94969461();
         this.clouds = this.mc.f_58088711.f_03019041;
         this.mc.f_58088711.f_03019041 = 0;

         for (HudModule m : this.t.core.modules.getHudModules()) {
            m.setEnabled(false);
         }

         for (int i = 0; i < this.inventory.length; i++) {
            this.inventory[i] = this.mc.f_28396371.f_29439708.f_35249023[i];
            this.hold(i, null);
         }

         this.onServer(() -> {
            this.mc.m_37046522().m_92698909(C_57526564.f_55214254);
            this.gameRule("naturalRegeneration", "false");
            this.gameRule("doDaylightCycle", "false");
         });
         this.t.waitTicks(10);
      });
   }

   private void gameRule(String name, String value) {
      for (C_70668269 w : this.mc.m_37046522().f_58488472) {
         w.m_18124683().m_96008584(name, value);
      }
   }

   private void end() {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.mc.f_58088711.f_03019041 = this.clouds;

         for (int i = 0; i < this.inventory.length; i++) {
            this.hold(i, this.inventory[i]);
         }

         this.onServer(() -> {
            this.mc.m_37046522().m_92698909(this.difficulty);
            this.gameRule("naturalRegeneration", "true");
            this.gameRule("doDaylightCycle", "true");
         });
         this.look(0.0F);
         this.t.waitTicks(5);
      });
   }

   private Widgets.Colour colorRow(String label) {
      return (Widgets.Colour)this.t.menu().findRow(label);
   }

   private void rainbow() {
      ColorSetting color = this.t.core.fpsCounter.textColor;
      int[] seen = new int[2];
      this.step(() -> {
         this.t.core.fpsCounter.resetSettings();
         this.t.core.fpsCounter.setEnabled(true);
         this.openModule(this.t.core.fpsCounter);
      });
      this.step(() -> {
         this.t.clickUi(this.colorRow("Text color").headerPoint(), 0);
         this.t.waitMillis(600L);
      });
      this.step(() -> {
         this.t.clickUi(this.colorRow("Text color").rainbowPoint(), 0);
         this.t.check("Rainbow: its switch turns it on at the usual speed", color.getRainbow() == 25, color.toJson().toString());
         this.t.waitMillis(400L);
      });
      this.step(() -> {
         Widgets.Colour row = this.colorRow("Text color");
         this.t.dragUi(row.speedPoint(0.24), row.speedPoint(0.5));
         seen[0] = color.get();
         this.t.check("Rainbow: its speed can be dragged", Math.abs(color.getRainbow() - 50) <= 2, color.getRainbow() + "%");
         this.t.waitMillis(500L);
      });
      this.step(() -> this.t.shotAfter("uitest-100-rainbow-row.png", 3));
      this.step(
         () -> {
            seen[1] = color.get();
            this.t
               .check(
                  "Rainbow: the color runs, the chosen one stays", seen[0] != seen[1] && color.base() == -1, String.format("%08X -> %08X", seen[0], seen[1])
               );
            this.t.core.profiles.save("uitest features");
            color.setRainbow(0);
            this.t.core.profiles.load("uitest features");
            boolean back = Math.abs(color.getRainbow() - 50) <= 2;
            this.t.core.profiles.delete("uitest features");
            this.t.check("Rainbow: saved with a profile", back, color.toJson().toString());
            this.mc.m_52715402(null);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-100b-rainbow-hud.png", 3));
      this.step(() -> this.openModule(this.t.core.fpsCounter));
      this.step(() -> {
         this.t.clickUi(this.colorRow("Text color").headerPoint(), 1);
         this.t.check("Rainbow: a right click on the row resets it too", color.isDefault() && !color.isRainbow(), color.toJson().toString());
         boolean none = true;

         for (Setting<?> s : Features.HIT_COLOR.getSettings()) {
            none &= !(s instanceof ColorSetting c && c.canRainbow());
         }

         this.t.check("Rainbow: not offered for the hit color", none, "");
         this.t.core.fpsCounter.resetSettings();
         this.t.core.fpsCounter.setEnabled(false);
         this.mc.m_52715402(null);
      });
   }

   private void itemCounter() {
      this.step(() -> {
         this.hold(0, new C_88708284(C_97448347.f_80605201, 40));
         this.hold(1, new C_88708284(C_53524147.f_62043790, 7));
         this.hold(9, new C_88708284(C_97448347.f_80605201, 24));
         this.hold(10, new C_88708284(C_97448347.f_38743102, 12));
         this.hold(11, new C_88708284(C_97448347.f_74174800, 3));
         this.hold(12, new C_88708284(C_97448347.f_23360342, 2));
         this.hold(13, new C_88708284(C_53524147.f_21795054, 5));
         this.hold(14, new C_88708284(C_97448347.f_46810376, 1));
         this.hold(15, new C_88708284(C_53524147.f_06064716, 30));
         this.mc.f_28396371.f_29439708.f_13682807 = 0;
         this.module("itemcounter").resetSettings();
         this.set("itemcounter", "\"iron\":true,\"gold\":true,\"diamonds\":true,\"emeralds\":true,\"tnt\":true,\"fireCharges\":true");
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            String counts = Arrays.toString(PvpModules.itemCounts());
            this.t
               .check(
                  "Item Counter: blocks without TNT, iron, gold, diamonds, emeralds, TNT, fire charges",
                  counts.equals("[37, 0, 0, 0, 0, 0, 64, 12, 3, 2, 5, 1]"),
                  counts
               );
            this.t
               .check(
                  "Item Counter: the picture is a block you carry",
                  PvpModules.itemCounterBlock() == C_98888256.m_11873116(C_53524147.f_62043790),
                  String.valueOf(PvpModules.itemCounterBlock())
               );
            this.t.shotAfter("uitest-101-item-counter.png", 3);
         }
      );
      this.step(() -> {
         for (int i = 0; i < 16; i++) {
            this.hold(i, null);
         }

         this.module("itemcounter").resetSettings();
         this.t.waitTicks(2);
      });
   }

   private int heartPixels(BufferedImage image) {
      int f = this.factor();
      int left = (image.getWidth() / f / 2 - 91) * f;
      int top = (image.getHeight() / f - 41) * f;
      int n = 0;

      for (int y = top; y < top + 12 * f; y++) {
         for (int x = left; x < left + 81 * f; x++) {
            if ((image.getRGB(x, y) & 16777215) == 16716563) {
               n++;
            }
         }
      }

      return n;
   }

   private static int red(BufferedImage image, int x, int y) {
      int rgb = image.getRGB(x, y);
      return (rgb >> 16 & 0xFF) - (rgb >> 8 & 0xFF);
   }

   private void lowHealth() {
      LowHealth low = Features.LOW_HEALTH;
      int[] plain = new int[3];
      this.step(() -> {
         low.resetSettings();
         low.setEnabled(true);
         low.size.set(80.0);
         this.look(0.0F);
         this.gameMode(C_36868821.f_41548459);
         this.onServer(() -> this.serverPlayer().m_40441167(20.0F));
         this.t.waitTicks(25);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Low Health: nothing at full health",
                  low.shown() == 0.0F && this.mc.f_28396371.m_09697920() == 20.0F,
                  this.mc.f_28396371.m_09697920() + ", " + low.shown()
               );
            low.setEnabled(false);
            this.onServer(() -> this.serverPlayer().m_40441167(3.0F));
            this.t.waitTicks(40);
         }
      );
      this.shot("uitest-102-low-health-off.png", image -> {
         plain[0] = this.heartPixels(image);
         plain[1] = red(image, 2, image.getHeight() / 2);
         plain[2] = red(image, image.getWidth() / 2 + 40, image.getHeight() / 2);
         low.setEnabled(true);
         this.t.waitTicks(25);
      });
      this.shot(
         "uitest-102b-low-health.png",
         image -> {
            int hearts = this.heartPixels(image);
            int edge = red(image, 2, image.getHeight() / 2);
            int middle = red(image, image.getWidth() / 2 + 40, image.getHeight() / 2);
            this.t
               .check(
                  "Low Health: red at the edge, nothing in the middle",
                  low.shown() > 0.6F && edge > plain[1] + 60 && Math.abs(middle - plain[2]) <= 3,
                  "health "
                     + this.mc.f_28396371.m_09697920()
                     + ", strength "
                     + low.shown()
                     + ", edge "
                     + plain[1]
                     + " -> "
                     + edge
                     + ", middle "
                     + plain[2]
                     + " -> "
                     + middle
               );
            this.t.check("Low Health: the hearts lie on top of it", hearts > 0 && hearts == plain[0], plain[0] + " -> " + hearts + " pixels");
            low.hearts.set(1.0);
            this.t.waitTicks(30);
         }
      );
      this.step(() -> {
         this.t.check("Low Health: gone above the chosen number", low.shown() == 0.0F, low.shown() + " at " + this.mc.f_28396371.m_09697920());
         low.hearts.reset();
         this.t.waitTicks(20);
      });
      this.step(() -> {
         this.t.check("Low Health: comes back below it", low.shown() > 0.6F, String.valueOf(low.shown()));
         this.gameMode(C_36868821.f_11202516);
         this.t.waitTicks(30);
      });
      this.step(() -> {
         this.t.check("Low Health: not where the game shows no hearts", low.shown() == 0.0F, String.valueOf(low.shown()));
         this.onServer(() -> this.serverPlayer().m_40441167(20.0F));
         this.openModule(low);
      });
      this.step(() -> this.t.shotAfter("uitest-102c-low-health-page.png", 3));
      this.step(() -> {
         low.resetSettings();
         this.mc.m_52715402(null);
      });
   }

   private int[] middle(BufferedImage image) {
      int r = 24 * this.factor();
      return image.getRGB(image.getWidth() / 2 - r, image.getHeight() / 2 - r, r * 2, r * 2, null, 0, r * 2);
   }

   private static int marked(int[] pixels) {
      int n = 0;

      for (int p : pixels) {
         int far = 0;

         for (int shift = 0; shift < 24; shift += 8) {
            far += Math.abs((p >> shift & 0xFF) - (pixels[0] >> shift & 0xFF));
         }

         n += far > 60 ? 1 : 0;
      }

      return n;
   }

   private static String values(Module m) {
      return m.getSettings().stream().map(s -> s.toJson().toString()).toList().toString();
   }

   private void crosshair() {
      Module cross = PvpModules.CROSSHAIR;
      int[][] vanilla = new int[1][];
      this.step(() -> {
         Features.AMBIENCE.resetSettings();
         this.set("ambience", "\"time\":2000,\"weather\":\"CLEAR\"");
         cross.resetSettings();
         this.look(-90.0F);
         this.t.waitTicks(5);
      });
      this.shot("uitest-103-crosshair-vanilla.png", image -> {
         vanilla[0] = this.middle(image);
         this.set("crosshair", "\"shape\":\"MINECRAFT\",\"invert\":true");
         this.t.waitTicks(2);
      });
      this.shot(
         "uitest-103b-crosshair-minecraft.png",
         image -> {
            int[] now = this.middle(image);
            int different = 0;

            for (int i = 0; i < now.length; i++) {
               different += now[i] != vanilla[0][i] ? 1 : 0;
            }

            this.t
               .check(
                  "Crosshair: Minecraft's own shape with inversion is the game's to the pixel",
                  different == 0 && marked(vanilla[0]) > 0,
                  different + " pixels differ, " + marked(vanilla[0]) + " drawn"
               );
            this.set("crosshair", "\"shape\":\"CROSS\",\"invert\":true,\"gap\":0,\"length\":6,\"thickness\":3,\"dot\":false,\"top\":true");
            this.t.waitTicks(2);
         }
      );
      this.shot("uitest-103c-crosshair-invert.png", image -> {
         int[] now = this.middle(image);
         int want = 63 * this.factor() * this.factor();
         this.t.check("Crosshair: an inverting cross inverts its middle once", marked(now) == want, marked(now) + " pixels of " + want);
         cross.resetSettings();
         this.set("crosshair", "\"shape\":\"DRAWN\",\"outline\":false,\"color\":\"#FFFF0000\"");
         this.openModule(cross);
      });
      this.step(() -> this.t.shotAfter("uitest-103d-crosshair-drawing.png", 3));
      this.step(
         () -> {
            Widgets.Cells row = (Widgets.Cells)this.t.menu().findRow("Drawing");
            CellsSetting cells = null;

            for (Setting<?> s : cross.getSettings()) {
               cells = s instanceof CellsSetting c ? c : cells;
            }

            this.t.clickUi(row.clearPoint(), 0);
            boolean empty = cells.isEmpty();
            this.t.dragUi(row.cellPoint(2, 7), row.cellPoint(12, 7));
            this.t.dragUi(row.cellPoint(7, 2), row.cellPoint(7, 6));
            this.t.clickUi(row.cellPoint(7, 12), 0);
            int whole = cells.row(7);
            this.t.clickUi(row.cellPoint(4, 7), 1);
            this.t.clickUi(row.cellPoint(5, 7), 0);
            this.t
               .check(
                  "Crosshair: draw, erase and clear in the menu",
                  empty
                     && whole == 8188
                     && cells.row(7) == 8140
                     && cells.get(7, 2)
                     && cells.get(7, 6)
                     && !cells.get(7, 1)
                     && cells.get(7, 12)
                     && !cells.isDefault(),
                  cells.toJson().toString()
               );
            this.t.waitMillis(300L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-103e-crosshair-drawn.png", 3));
      this.step(() -> {
         this.set("crosshair", "\"scale\":200");
         this.mc.m_52715402(null);
         this.look(-90.0F);
         this.t.waitTicks(3);
      });
      this.shot("uitest-103f-crosshair-drawn-hud.png", image -> {
         int want = 60 * this.factor() * this.factor();
         int now = marked(this.middle(image));
         this.t.check("Crosshair: the drawing is on the screen, cell by cell", now == want, now + " pixels of " + want);
         this.t.core.profiles.save("uitest features");
         String before = values(cross);
         cross.resetSettings();
         this.t.core.profiles.load("uitest features");
         this.t.core.profiles.delete("uitest features");
         this.t.check("Crosshair: the drawing is saved with a profile", values(cross).equals(before), before);
         cross.resetSettings();
         Features.AMBIENCE.resetSettings();
         this.look(0.0F);
      });
   }

   private void attack(C_87105418 pig) {
      C_42232651 seen = this.mc.f_26407825.m_99124674(pig.m_27036738());
      if (seen != null) {
         this.mc.f_17639899.m_41462154(this.mc.f_28396371, seen);
      }
   }

   private void hitSound() {
      HitSound sound = Features.HIT_SOUND;
      C_87105418[] pig = new C_87105418[1];
      int[] played = new int[4];
      this.step(() -> {
         sound.resetSettings();
         sound.setEnabled(true);
         this.onServer(() -> {
            C_49202226 player = this.serverPlayer();
            C_87105418 p = new C_87105418(player.f_94306729);
            p.m_70517412(player.f_78826675, player.f_31030949, player.f_97691941 + 2.0);
            p.m_42239683(true);
            player.f_94306729.m_09670988(p);
            pig[0] = p;
         });
         this.t.waitTicks(20);
      });
      this.step(() -> {
         played[0] = sound.played();
         this.attack(pig[0]);
         played[1] = sound.played();
         this.t.waitTicks(4);
      });
      this.step(() -> {
         played[2] = sound.played();
         this.attack(pig[0]);
         this.t.waitTicks(4);
      });
      this.step(
         () -> {
            played[3] = sound.played();
            this.t
               .check(
                  "Hit Sound: once per hit, after the server's word and not before",
                  played[1] == played[0] && played[2] == played[0] + 1,
                  played[0] + " / " + played[1] + " / " + played[2]
               );
            this.t.check("Hit Sound: silent when a hit does not land", played[3] == played[2], played[2] + " / " + played[3]);
            sound.playersOnly.set(true);
            this.t.waitTicks(20);
         }
      );
      this.step(() -> {
         this.attack(pig[0]);
         this.t.waitTicks(4);
      });
      this.step(() -> {
         this.t.check("Hit Sound: Only players leaves mobs out", sound.played() == played[3], played[3] + " / " + sound.played());
         this.onServer(() -> pig[0].m_96197347());
         this.openModule(sound);
      });
      this.step(() -> this.t.shotAfter("uitest-104-hit-sound.png", 3));
      this.step(() -> {
         sound.resetSettings();
         this.mc.m_52715402(null);
      });
   }

   private String sneaking() {
      return "client " + this.mc.f_28396371.m_40164672() + ", server " + this.serverPlayer().m_40164672() + ", held " + SneakToggle.isHolding();
   }

   private void toggleSneak() {
      ToggleSneakModule sneak = Features.TOGGLE_SNEAK;
      int[] key = new int[1];
      String[] seen = new String[2];
      this.step(() -> {
         key[0] = this.mc.f_58088711.f_89071996.m_31350030();
         if (!KeyInjector.supports(key[0])) {
            this.mc.f_58088711.f_89071996.m_05281935(42);
            C_23708450.m_95396469();
         }

         sneak.resetSettings();
         this.mc.f_28396371.f_77844715.f_86452611 = false;
         KeyInjector.tap(this.mc.f_58088711.f_89071996.m_31350030());
         this.t.waitTicks(5);
      });
      this.step(() -> {
         sneak.setEnabled(true);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Toggle Sneak: a tap from before it was on does not count",
                  !sneak.isToggled() && this.sneaking().equals("client false, server false, held false"),
                  this.sneaking()
               );
            KeyInjector.tap(this.mc.f_58088711.f_89071996.m_31350030());
            this.t.waitTicks(6);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Toggle Sneak: one tap keeps sneaking, for the server too",
                  this.sneaking().equals("client true, server true, held true") && sneak.lastDrawShowedText(),
                  this.sneaking()
               );
            this.t.shotAfter("uitest-105-toggle-sneak.png", 3);
         }
      );
      this.step(() -> {
         KeyInjector.down(this.mc.f_58088711.f_89071996.m_31350030());
         this.t.waitTicks(6);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Toggle Sneak: the next press lets go, also while the key is still down",
                  this.sneaking().equals("client false, server false, held false"),
                  this.sneaking()
               );
            KeyInjector.up(this.mc.f_58088711.f_89071996.m_31350030());
            this.t.waitTicks(3);
         }
      );

      for (boolean chat : new boolean[]{false, true}) {
         this.step(() -> {
            KeyInjector.tap(this.mc.f_58088711.f_89071996.m_31350030());
            this.t.waitTicks(6);
         });
         this.step(() -> {
            seen[0] = this.sneaking();
            this.mc.m_52715402((C_85740840)(chat ? new C_63704535() : new C_85589673(this.mc.f_28396371)));
            this.t.waitTicks(6);
         });
         this.step(() -> {
            seen[1] = this.sneaking();
            if (chat) {
               this.mc.m_52715402(null);
            } else {
               this.mc.f_28396371.m_13107648();
            }

            this.t.waitTicks(6);
         });
         this.step(
            () -> this.t
               .check(
                  "Toggle Sneak: " + (chat ? "the chat" : "the inventory") + " ends it for good",
                  seen[0].equals("client true, server true, held true")
                     && seen[1].equals("client false, server false, held false")
                     && this.sneaking().equals("client false, server false, held false"),
                  seen[0] + "; " + seen[1] + "; " + this.sneaking()
               )
         );
      }

      this.step(() -> {
         KeyInjector.tap(this.mc.f_58088711.f_89071996.m_31350030());
         this.t.waitTicks(6);
      });
      this.step(() -> {
         seen[0] = this.sneaking();
         sneak.setEnabled(false);
         this.t.waitTicks(6);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Toggle Sneak: turning it off lets go",
                  seen[0].equals("client true, server true, held true") && this.sneaking().equals("client false, server false, held false"),
                  seen[0] + "; " + this.sneaking()
               );
            this.openModule(sneak);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-105b-toggle-sneak-page.png", 3));
      this.step(() -> {
         sneak.resetSettings();
         this.mc.f_58088711.f_89071996.m_05281935(key[0]);
         C_23708450.m_95396469();
         this.mc.m_52715402(null);
      });
   }

   private void smaller() {
      Zoom zoom = Features.ZOOM;
      float[] level = new float[4];
      this.step(() -> {
         zoom.resetSettings();
         zoom.smooth.set(false);
         zoom.toggle.set(true);
         this.t.waitTicks(2);
      });

      for (int i = 0; i < 4; i++) {
         int n = i;
         this.step(() -> {
            if ((n & 1) == 0) {
               KeyInjector.down(zoom.key.get());
            } else {
               KeyInjector.up(zoom.key.get());
            }

            this.t.waitTicks(3);
         });
         this.step(() -> level[n] = zoom.level());
      }

      this.step(() -> {
         this.t.check("Zoom: a press zooms in, the next one out", Arrays.equals(level, new float[]{4.0F, 4.0F, 1.0F, 1.0F}), Arrays.toString(level));
         zoom.resetSettings();
         Features.AMBIENCE.resetSettings();
         Features.AMBIENCE.setEnabled(true);
         Features.AMBIENCE.weather.set(Ambience.Weather.RAIN);
         this.look(-10.0F);
         this.t.waitTicks(30);
      });

      for (Ambience.Weather w : new Ambience.Weather[]{Ambience.Weather.RAIN, Ambience.Weather.SNOW}) {
         this.step(() -> {
            Features.AMBIENCE.weather.set(w);
            this.t.waitTicks(5);
         });
         this.step(
            () -> {
               float server = this.serverPlayer().f_94306729.m_77661568(1.0F);
               this.t
                  .check(
                     "Ambience: " + w + " on your screen only",
                     this.mc.f_26407825.m_77661568(1.0F) == 1.0F && this.mc.f_26407825.m_10970845(1.0F) == 0.0F && server == 0.0F,
                     "server " + server
                  );
               this.t.shotAfter("uitest-106-ambience-" + w.name().toLowerCase(Locale.ROOT) + ".png", 3);
            }
         );
      }

      this.step(() -> {
         Features.AMBIENCE.setTime.set(false);
         this.t.check("Ambience: the weather alone leaves the time", Features.AMBIENCE.time() == -1L, "");
         Features.AMBIENCE.resetSettings();
         Features.BLOCK_OVERLAY.resetSettings();
         Features.BLOCK_OVERLAY.setEnabled(true);
         Features.BLOCK_OVERLAY.side.set(true);
         Features.BLOCK_OVERLAY.fillColor.set(1610678016);
         Features.BLOCK_OVERLAY.outlineColor.set(-16711936);
         this.set("direction", "\"showPitch\":true");
         this.t.core.toggleSprint.resetSettings();
         this.t.core.toggleSprint.setEnabled(true);
         this.t.core.toggleSprint.toggledText.set("Running");
         this.t.core.toggleSprint.setSprintToggled(true);
         this.look(60.0F);
         this.t.waitTicks(5);
      });
      this.step(() -> this.t.shotAfter("uitest-106b-side-pitch-text.png", 3));
      this.step(() -> {
         Features.BLOCK_OVERLAY.resetSettings();
         this.t.core.toggleSprint.resetSettings();
         this.module("direction").resetSettings();
         this.openModule(this.module("direction"));
      });
      this.step(() -> this.t.shotAfter("uitest-106c-direction-page.png", 3));
   }

   private void give(int slot, C_88708284 stack) {
      this.onServer(() -> this.serverPlayer().f_29439708.f_35249023[slot] = stack);
   }

   private String slot(int i) {
      C_88708284 here = this.mc.f_28396371.f_29439708.f_35249023[i];
      C_88708284 there = this.serverPlayer().f_29439708.f_35249023[i];
      return here == null && there == null
         ? "empty"
         : (
            here != null && there != null && C_88708284.m_43197284(here, there)
               ? here.f_60602012 + " " + here.m_33380262()
               : here + " here, " + there + " on the server"
         );
   }

   private void select(int slot) {
      this.mc.f_28396371.f_29439708.f_13682807 = slot;
      this.t.waitTicks(3);
   }

   private void press(int key) {
      KeyInjector.tap(key);
      this.t.waitTicks(6);
   }

   private int hovered() {
      C_12356698 slot = this.mc.f_70816363 instanceof C_87711245 ? ((GuiContainerAccessor)this.mc.f_70816363).aetheris$hoveredSlot() : null;

      for (int i = 0; slot != null && i < 9; i++) {
         if (slot.m_80837470(this.mc.f_28396371.f_29439708, i)) {
            return i + 1;
         }
      }

      return 0;
   }

   private void hover(int index) {
      C_87711245 screen = (C_87711245)this.mc.f_70816363;
      GuiContainerAccessor at = (GuiContainerAccessor)screen;

      for (Object o : screen.f_76651046.f_84566804) {
         C_12356698 slot = (C_12356698)o;
         if (slot.m_80837470(this.mc.f_28396371.f_29439708, index)) {
            this.t.point((at.aetheris$guiLeft() + slot.f_95205544 + 8) * this.factor(), (at.aetheris$guiTop() + slot.f_40293340 + 8) * this.factor());
         }
      }

      this.t.waitTicks(3);
   }

   private void slots() {
      SlotLock lock = Features.SLOT_LOCK;
      int drop = this.mc.f_58088711.f_53542110.m_31350030();
      this.step(() -> {
         this.mc.m_52715402(null);
         this.gameMode(C_36868821.f_41548459);
         this.look(-30.0F);

         for (int i = 0; i < 36; i++) {
            this.give(i, null);
         }

         lock.resetSettings();
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.module("itempickups").resetSettings();
         this.set("itempickups", "\"duration\":10");
         this.t.waitTicks(25);
      });
      this.step(() -> {
         this.give(0, new C_88708284(C_97448347.f_77207181));
         this.give(1, new C_88708284(C_97448347.f_80605201, 10));
         this.give(20, new C_88708284(C_53524147.f_06064716, 32, 14));
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            String log = PvpModules.pickups();
            this.t
               .check(
                  "Item Pickups: a line for each thing that came",
                  log.contains("+1 Diamond Sword") && log.contains("+10 Iron Ingot") && log.contains("+32 Red Wool") && log.split(", ").length == 3,
                  log
               );
            this.onServer(() -> {
               C_88708284[] own = this.serverPlayer().f_29439708.f_35249023;
               own[25] = own[20];
               own[20] = null;
               own[2] = new C_88708284(C_97448347.f_80605201, 4);
               own[1] = new C_88708284(C_97448347.f_80605201, 6);
            });
            this.t.waitTicks(5);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Item Pickups: moving things around says nothing",
                  PvpModules.pickups().split(", ").length == 3 && !PvpModules.pickups().contains("-"),
                  PvpModules.pickups()
               );
            this.set("inventory", "\"hotbar\":true");
            lock.setEnabled(true);
            this.select(0);
         }
      );
      this.step(() -> {
         KeyInjector.tap(drop);
         this.t.waitTicks(6);
      });
      this.step(() -> {
         this.t.check("Slot Lock: the drop key leaves a locked slot alone", this.slot(0).equals("1 Diamond Sword"), this.slot(0));
         KeyInjector.tap(this.mc.f_58088711.f_81621289[2].m_31350030());
         KeyInjector.tap(drop);
         this.t.waitTicks(6);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Slot Lock: nor a drop right after a change to another slot",
                  this.slot(0).equals("1 Diamond Sword") && this.slot(2).equals("4 Iron Ingot") && this.mc.f_28396371.f_29439708.f_13682807 == 2,
                  this.slot(0) + ", " + this.slot(2) + ", in slot " + (this.mc.f_28396371.f_29439708.f_13682807 + 1)
               );
            this.select(1);
         }
      );
      this.step(() -> {
         KeyInjector.tap(drop);
         this.t.waitTicks(6);
      });
      this.step(() -> {
         this.t.check("Slot Lock: other slots drop as before", this.slot(1).equals("5 Iron Ingot"), this.slot(1));
         this.t.check("Item Pickups: what you throw away is a line of its own", PvpModules.pickups().startsWith("-1 Iron Ingot"), PvpModules.pickups());
         this.t.shotAfter("uitest-107-inventory-pickups.png", 3);
      });
      this.step(() -> {
         this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         this.t.waitTicks(3);
      });
      this.step(() -> this.hover(0));
      this.step(() -> this.press(drop));
      this.step(
         () -> {
            this.t
               .check(
                  "Slot Lock: also over the slot in the inventory",
                  this.slot(0).equals("1 Diamond Sword") && this.hovered() == 1,
                  this.slot(0) + ", mouse over slot " + this.hovered()
               );
            this.hover(1);
         }
      );
      this.step(() -> this.press(drop));
      this.step(() -> {
         this.t.check("Slot Lock: other slots drop there as before", this.slot(1).equals("4 Iron Ingot"), this.slot(1) + ", mouse over slot " + this.hovered());
         lock.inventory.set(false);
         this.hover(0);
      });
      this.step(() -> this.press(drop));
      this.step(() -> {
         this.t.check("Slot Lock: In inventories too can be turned off", this.slot(0).equals("empty"), this.slot(0) + ", mouse over slot " + this.hovered());
         lock.resetSettings();
         this.openModule(lock);
      });
      this.step(() -> {
         Widgets.Cells row = (Widgets.Cells)this.t.menu().findRow("Locked slots");
         this.t.clickUi(row.cellPoint(0, 0), 0);
         this.t.dragUi(row.cellPoint(2, 0), row.cellPoint(4, 0));
         this.t.check("Slot Lock: slots are chosen by click and drag", lock.slots.row(0) == 28, lock.slots.toJson().toString());
         this.t.waitMillis(300L);
      });
      this.step(() -> this.t.shotAfter("uitest-107b-slot-lock-page.png", 3));

      for (String id : new String[]{"inventory", "itempickups"}) {
         this.step(() -> this.openModule(this.module(id)));
         this.step(() -> this.t.shotAfter("uitest-107c-" + id + "-page.png", 3));
      }

      this.step(() -> {
         lock.resetSettings();
         this.module("inventory").resetSettings();
         this.module("itempickups").resetSettings();

         for (int i = 0; i < 36; i++) {
            this.give(i, null);
         }

         this.mc.m_52715402(null);
         this.select(0);
      });
   }

   private static C_88708284[] kindsOfIcons() {
      C_88708284 sword = new C_88708284(C_97448347.f_77207181, 1, 700);
      sword.m_46809080(C_24720596.f_73649798, 3);
      C_88708284 bow = new C_88708284(C_97448347.f_09748618, 1, 100);
      bow.m_46809080(C_24720596.f_08820866, 1);
      C_88708284 boots = new C_88708284(C_97448347.f_93923235, 1, 20);
      boots.m_46809080(C_24720596.f_88357557, 1);
      return new C_88708284[]{
         sword,
         new C_88708284(C_53524147.f_06064716, 64, 14),
         new C_88708284(C_97448347.f_75193511, 5, 1),
         bow,
         new C_88708284(C_53524147.f_00206270, 3),
         new C_88708284(C_97448347.f_80605201, 40),
         new C_88708284(C_97448347.f_53685217, 2, 3),
         new C_88708284(C_97448347.f_05572024, 1, 1500),
         new C_88708284(C_53524147.f_29789050, 12),
         new C_88708284(C_97448347.f_04979597, 6, 4),
         sword.m_73216943(),
         new C_88708284(C_53524147.f_49062041, 33),
         boots,
         new C_88708284(C_97448347.f_31382395, 1, 8194),
         new C_88708284(C_97448347.f_31382395, 1, 16421),
         new C_88708284(C_53524147.f_21511884, 16, 3),
         new C_88708284(C_97448347.f_94356010, 7, 90),
         new C_88708284(C_53524147.f_11987800, 8),
         new C_88708284(C_53524147.f_21795054, 9),
         new C_88708284(C_97448347.f_53685217, 1, 1),
         bow.m_73216943(),
         new C_88708284(C_53524147.f_11500421, 48),
         new C_88708284(C_97448347.f_81443292),
         new C_88708284(C_53524147.f_47832045, 20),
         new C_88708284(C_97448347.f_05713967, 2),
         new C_88708284(C_53524147.f_47750925, 21),
         new C_88708284(C_97448347.f_50102960),
         new C_88708284(C_53524147.f_53963839, 4),
         new C_88708284(C_97448347.f_33874951, 64),
         new C_88708284(C_53524147.f_01692748, 11),
         new C_88708284(C_97448347.f_77023302, 16),
         null,
         new C_88708284(C_53524147.f_47302624, 5),
         new C_88708284(C_97448347.f_14704983, 1, 249),
         new C_88708284(C_53524147.f_49757434, 32),
         new C_88708284(C_97448347.f_75193511, 1, 1)
      };
   }

   private void iconsTogether() {
      C_88708284[] icons = kindsOfIcons();
      this.step(() -> {
         for (int ix = 0; ix < icons.length; ix++) {
            this.give(ix, icons[ix]);
         }

         EntityAbShot.glintMillis = 1234L;
         this.t.waitTicks(10);
      });

      for (float scale : new float[]{1.0F, 1.4F}) {
         int[][] seen = new int[3][];
         this.step(() -> {
            this.set("inventory", "\"hotbar\":true,\"backgroundColor\":\"#FF202428\",\"radius\":0");
            ((HudModule)this.module("inventory")).getElement().setScale(scale);
         });

         for (int i = 0; i < 3; i++) {
            int turn = i;
            this.step(() -> HudIcons.apart = turn != 1);
            this.shot(
               "uitest-107d-icons-" + (scale == 1.0F ? "" : "large-") + new String[]{"apart", "together", "apart-again"}[i] + ".png",
               image -> seen[turn] = this.behind(image, ((HudModule)this.module("inventory")).getElement())
            );
         }

         this.step(
            () -> {
               boolean all = seen[0] != null && seen[1] != null && seen[2] != null;
               int still = all ? different(seen[0], seen[2]) : -1;
               int changed = all ? different(seen[0], seen[1]) : -1;
               long colors = all ? Arrays.stream(seen[1]).distinct().count() : 0L;
               this.t
                  .check(
                     "Inventory: icons in one go are the same pixels as one by one, at " + Math.round(scale * 100.0F) + "%",
                     still == 0 && changed == 0 && colors > 500L,
                     changed
                        + " pixels differ, "
                        + still
                        + " between two pictures of the old way, "
                        + colors
                        + " colors in "
                        + (all ? seen[1].length : 0)
                        + " pixels"
                  );
            }
         );
      }

      this.step(() -> {
         HudIcons.apart = false;
         EntityAbShot.glintMillis = -1L;
         ((HudModule)this.module("inventory")).getElement().setScale(1.0F);
         this.module("inventory").resetSettings();

         for (int ix = 0; ix < 36; ix++) {
            this.give(ix, null);
         }

         this.t.waitTicks(5);
      });
   }

   private void underTabList() {
      int[][] seen = new int[2][];
      this.step(() -> {
         for (int i = 0; i < 36; i++) {
            this.give(i, new C_88708284(C_53524147.f_44006784));
         }

         this.set("inventory", "\"hotbar\":true,\"slots\":false,\"backgroundColor\":\"#FFFF00FF\",\"radius\":0");
         this.t.waitTicks(10);
      });
      this.step(() -> {
         C_43718703 screen = new C_43718703(this.mc);
         HudElement e = ((HudModule)this.module("inventory")).getElement();
         e.placeAt((screen.m_39119333() - e.scaledWidth()) / 2.0F, 20.0F, screen.m_39119333(), screen.m_16103615());
         new ModuleChecks(this.t).listed(59, true);
         this.t.waitTicks(3);
      });
      this.shot("uitest-107e-tab-list-closed.png", image -> {
         seen[0] = magentaAndGold(image);
         KeyInjector.down(15);
         this.t.waitTicks(5);
      });
      this.shot(
         "uitest-107e-tab-list-open.png",
         image -> {
            seen[1] = magentaAndGold(image);
            KeyInjector.up(15);
            this.t
               .check(
                  "HUD: the tab list is drawn over our elements and their icons",
                  seen[0] != null && seen[0][0] > 1000 && seen[0][1] > 1000 && seen[1][0] == 0 && seen[1][1] == 0,
                  "magenta and gold pixels: list closed " + Arrays.toString(seen[0]) + ", open " + Arrays.toString(seen[1])
               );
            ((HudModule)this.module("inventory")).getElement().reset();
            this.module("inventory").resetSettings();
            this.give(9, new C_88708284(C_97448347.f_80605201, 40));
            this.give(10, new C_88708284(C_97448347.f_38743102, 12));
            this.give(11, new C_88708284(C_97448347.f_74174800, 3));
            this.give(12, new C_88708284(C_97448347.f_23360342, 2));
            this.set("itemcounter", "\"iron\":true,\"gold\":true,\"diamonds\":true,\"emeralds\":true");
            this.set("direction", "");
         }
      );

      for (boolean before : new boolean[]{true, false}) {
         this.step(() -> {
            AetherisClient.hudOverTabList = before;
            KeyInjector.down(15);
            this.t.waitTicks(5);
         });
         this.shot("uitest-107f-tab-list-" + (before ? "before" : "after") + ".png", image -> {
            KeyInjector.up(15);
            this.t.waitTicks(3);
         });
      }

      this.step(() -> {
         new ModuleChecks(this.t).listed(59, false);
         this.module("itemcounter").resetSettings();
         this.module("direction").resetSettings();

         for (int i = 0; i < 36; i++) {
            this.give(i, null);
         }

         this.t.waitTicks(5);
      });
   }

   private static int[] magentaAndGold(BufferedImage image) {
      int[] n = new int[2];

      for (int y = 0; y < image.getHeight() / 2; y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            int rgb = image.getRGB(x, y);
            int r = rgb >> 16 & 0xFF;
            int g = rgb >> 8 & 0xFF;
            int b = rgb & 0xFF;
            n[0] += r > 240 && g < 15 && b > 240 ? 1 : 0;
            n[1] += r > 200 && g > 180 && b < 130 ? 1 : 0;
         }
      }

      return n;
   }

   private int[] behind(BufferedImage image, HudElement e) {
      C_43718703 screen = new C_43718703(this.mc);
      double unit = image.getWidth() / screen.m_31221441();
      int x = (int)Math.ceil(e.left(screen.m_39119333()) * unit);
      int y = (int)Math.ceil(e.top(screen.m_16103615()) * unit);
      int w = (int)(e.getWidth() * e.getScale() * unit) - 2;
      int h = (int)(e.getHeight() * e.getScale() * unit) - 2;
      return image.getRGB(x, y, w, h, null, 0, w);
   }

   private static int different(int[] a, int[] b) {
      int n = Math.abs(a.length - b.length);

      for (int i = 0; i < Math.min(a.length, b.length); i++) {
         n += a[i] != b[i] ? 1 : 0;
      }

      return n;
   }

   private void menuKeyWhileTyping() {
      int shift = this.t.core.modules.client.openGuiKey.get();
      int held = 157;
      this.step(() -> {
         KeyInjector.tap(shift);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Menu key: letting go after opening the menu leaves it open", this.t.menu() != null, String.valueOf(this.mc.f_70816363));
         KeyInjector.tap(shift);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Menu key: a tap of it closes the menu while the search field is written in",
                  this.mc.f_70816363 == null,
                  Keyboard.getKeyName(shift) + ", " + this.mc.f_70816363
               );
            this.t.core.modules.client.openGuiKey.set(held);
            KeyInjector.down(held);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         KeyInjector.up(held);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Menu key: also when it was held for a while", this.t.menu() != null, String.valueOf(this.mc.f_70816363));
         KeyInjector.down(held);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Menu key: in the empty search field it does nothing while it is down",
                  this.t.menu() != null && Keyboard.isKeyDown(held),
                  this.mc.f_70816363 + ", down " + Keyboard.isKeyDown(held)
               );
            if (this.t.menu() != null) {
               this.t.menu().injectKey('P', 25);
            }

            KeyInjector.up(held);
            this.t.waitTicks(3);
         }
      );
      this.step(
         () -> {
            AetherisScreen m = this.t.menu();
            this.t
               .check(
                  "Menu key: with a letter it leaves the menu open, and the letter is written",
                  m != null && "P".equals(m.searchText()),
                  this.mc.f_70816363 + (m == null ? "" : ", search \"" + m.searchText() + "\"")
               );
            KeyInjector.down(held);
            this.t.waitTicks(3);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Menu key: with text in the search field it does nothing while it is down",
                  this.t.menu() != null && Keyboard.isKeyDown(held),
                  this.mc.f_70816363 + ", down " + Keyboard.isKeyDown(held)
               );
            KeyInjector.up(held);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.t.check("Menu key: by itself it closes the menu when it comes up", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
         this.t.core.modules.client.openGuiKey.set(shift);
         this.mc.m_52715402(null);
      });
   }

   private void menuSizes() {
      ClientSettings.MenuSize[] all = ClientSettings.MenuSize.values();
      StringBuilder counts = new StringBuilder();
      StringBuilder wrong = new StringBuilder();
      int[] atlas = new int[1];
      this.step(() -> {
         this.mc.m_52715402(new AetherisScreen(null));
         atlas[0] = Paint.get().atlasSize();
         this.t.waitTicks(10);
      });

      for (int i = 0; i < all.length * 2 - 1; i++) {
         ClientSettings.MenuSize size = all[i < all.length ? i : all.length * 2 - 2 - i];
         this.step(() -> {
            this.t.core.modules.client.menuSize.set(size);
            this.t.waitTicks(3);
         });
         this.step(() -> {
            Paint p = Paint.get();
            p.begin(this.t.menu().getUiScale());

            for (String name : new String[]{"1.7 Animations", "Ambience", "Armor Status", "Arrow Count", "Auto GG", "Biome"}) {
               Widgets.ModuleCard card = (Widgets.ModuleCard)this.t.menu().findRow(name);
               String[] kept = card.keptLines();
               if (!Arrays.equals((Object[])kept, (Object[])card.freshLines(p))) {
                  wrong.append(size).append(' ').append(name).append(' ').append(Arrays.toString((Object[])kept)).append("; ");
               }

               if (name.equals("1.7 Animations")) {
                  counts.append(size).append(' ').append(kept == null ? 0 : kept.length).append(", ");
               }
            }
         });
         if (i == all.length - 1) {
            this.step(() -> this.t.shotAfter("uitest-110-menu-large.png", 3));
         }
      }

      this.step(
         () -> {
            this.t
               .check(
                  "Menu: the cards' descriptions keep to their room at every menu size",
                  wrong.length() == 0,
                  "lines of 1.7 Animations: "
                     + counts
                     + "texture of the letters "
                     + atlas[0]
                     + " -> "
                     + Paint.get().atlasSize()
                     + (wrong.length() == 0 ? "" : ", wrong: " + wrong)
               );
            this.t.core.modules.client.menuSize.reset();
            this.mc.m_52715402(null);
         }
      );
   }

   private static int[] lines(BufferedImage image) {
      int[] n = new int[2];

      for (int y = image.getHeight() / 4; y < image.getHeight(); y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            int rgb = image.getRGB(x, y);
            int r = rgb >> 16 & 0xFF;
            int g = rgb >> 8 & 0xFF;
            int b = rgb & 0xFF;
            n[0] += r > 90 && b > 90 && g * 2 < Math.min(r, b) ? 1 : 0;
            n[1] += g > 90 && b > 90 && r * 2 < Math.min(g, b) ? 1 : 0;
         }
      }

      return n;
   }

   private void hitboxes() {
      Hitboxes boxes = Features.HITBOXES;
      C_87105418[] pig = new C_87105418[1];
      int[][] seen = new int[1][];
      this.step(() -> {
         boxes.resetSettings();
         boxes.setEnabled(true);
         boxes.eyeLine.set(false);
         boxes.lookLine.set(false);
         boxes.width.set(3.0);
         boxes.perKind.set(true);
         boxes.mobColor.set(-16711681);
         boxes.aimed.set(true);
         boxes.aimedColor.set(-65281);
         this.onServer(() -> {
            C_49202226 player = this.serverPlayer();

            for (Object o : new ArrayList<>(player.f_94306729.f_97717459)) {
               if (o instanceof C_06774341 item && item.m_22973163(player) < 48.0F) {
                  item.m_96197347();
               }
            }

            C_87105418 p = new C_87105418(player.f_94306729);
            p.m_70517412(player.f_78826675, player.f_31030949, player.f_97691941 + 2.2);
            p.m_42239683(true);
            player.f_94306729.m_09670988(p);
            pig[0] = p;
         });
         this.look((float)Math.toDegrees(Math.atan2(this.mc.f_28396371.m_75246573() - 0.45, 2.2)));
         this.t.waitTicks(20);
      });
      this.shot("uitest-108-hitbox-aimed.png", image -> {
         seen[0] = lines(image);
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 35.0F;
         this.t.waitTicks(3);
      });
      this.shot(
         "uitest-108b-hitbox-mob.png",
         image -> {
            int[] away = lines(image);
            this.t
               .check(
                  "Hitboxes: the aim color only under the crosshair, else that of the kind",
                  seen[0][0] > 100 && seen[0][1] == 0 && away[0] == 0 && away[1] > 100,
                  "aimed " + Arrays.toString(seen[0]) + ", beside " + Arrays.toString(away)
               );
            this.onServer(() -> pig[0].m_96197347());
            this.openModule(boxes);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-108c-hitboxes-page.png", 3));
      this.step(() -> {
         boxes.resetSettings();
         this.gameMode(C_36868821.f_11202516);
         this.mc.m_52715402(null);
         this.look(0.0F);
      });
   }

   private void rejoin() {
      this.step(() -> {
         this.t.tickAction = () -> {
            this.mc.f_26407825.m_99760164();
            this.mc.m_85741928(null);
            this.mc.m_52715402(new C_95462098());
         };
         this.t.waitTicks(20);
      });
      this.step(
         () -> {
            this.t.tickAction = () -> this.mc
               .m_16362034("aetheris-uitest", "aetheris-uitest", new C_06007608(4242L, C_36868821.f_11202516, false, false, C_61837504.f_74160535).m_53339308());
            this.t.deadline = System.nanoTime() + 60000000000L;
            this.t.waitTicks(20);
         }
      );
      this.step(() -> {
         if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null) {
            this.look(0.0F);
            this.t.waitTicks(60);
         } else {
            if (System.nanoTime() < this.t.deadline) {
               this.t.stepIndex--;
            }

            this.t.waitTicks(10);
         }
      });
   }

   private void ambienceAtJoin() {
      Ambience ambience = Features.AMBIENCE;
      BufferedImage[] without = new BufferedImage[1];
      int[] dark = new int[1];
      this.step(() -> {
         this.mc.m_52715402(null);
         ambience.resetSettings();
         ambience.setEnabled(false);
         this.onServer(() -> this.mc.m_37046522().m_54705229(0).m_44107872(6000L));
         this.t.waitTicks(10);
      });
      this.rejoin();
      this.shot("uitest-109-join-without-ambience.png", image -> {
         without[0] = image;
         dark[0] = this.mc.f_26407825.m_54526154();
         ambience.time.set(18000.0);
         ambience.setEnabled(true);
      });
      this.rejoin();
      this.step(
         () -> {
            this.t
               .check(
                  "Ambience: at midnight in the world just joined",
                  this.mc.f_26407825.m_15038091(1.0F) == this.mc.f_26407825.f_00524883.m_49698348(18000L, 0.0F),
                  String.valueOf(this.mc.f_26407825.m_15038091(1.0F))
               );
            ambience.resetSettings();
            ambience.setEnabled(false);
            this.t.waitTicks(60);
         }
      );
      this.shot(
         "uitest-109b-join-with-ambience-then-off.png",
         image -> {
            double[] change = difference(without[0], image);
            this.t
               .check(
                  "Ambience: a world joined with it on is as bright as one joined without",
                  this.mc.f_26407825.m_54526154() == dark[0] && change[0] < 2.0 && Math.abs(change[1]) < 1.0,
                  String.format(
                     Locale.ROOT,
                     "sky lowered by %d and %d, pixels %.2f apart, brightness %+.2f",
                     dark[0],
                     this.mc.f_26407825.m_54526154(),
                     change[0],
                     change[1]
                  )
               );
         }
      );
   }

   private static double[] difference(BufferedImage a, BufferedImage b) {
      long apart = 0L;
      long brighter = 0L;
      int n = 0;

      for (int y = 0; y < a.getHeight() * 3 / 4; y += 2) {
         for (int x = 0; x < a.getWidth(); x += 2) {
            int p = a.getRGB(x, y);
            int q = b.getRGB(x, y);

            for (int shift = 0; shift <= 16; shift += 8) {
               int d = (q >> shift & 0xFF) - (p >> shift & 0xFF);
               apart += Math.abs(d);
               brighter += d;
               n++;
            }
         }
      }

      return new double[]{(double)apart / n, (double)brighter / n};
   }

   private void search() {
      this.step(
         () -> {
            AetherisScreen m = new AetherisScreen(null);
            this.mc.m_52715402(m);
            String missing = "";

            for (String[] q : new String[][]{
               {"warning", "Low Health"},
               {"ding", "Hit Sound"},
               {"crouch", "Toggle Sneak"},
               {"resources", "Item Counter"},
               {"snow", "Ambience"},
               {"invert", "Crosshair"},
               {"pitch", "Direction HUD"},
               {"throw", "Slot Lock"},
               {"collected", "Item Pickups"},
               {"slots", "Inventory"}
            }) {
               for (char c : q[0].toCharArray()) {
                  m.injectKey(c, 0);
               }

               if (m.findRow(q[1]) == null) {
                  missing = missing + q[0] + " ";
               }

               m.injectKey('\u0000', 1);
               m.injectKey('/', 53);
            }

            this.t.check("Module search finds the new modules and settings", missing.isEmpty(), missing);
            this.mc.m_52715402(null);
         }
      );
   }

   private interface ImageCheck {
      void look(BufferedImage var1) throws Exception;
   }
}
