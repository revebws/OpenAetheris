package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ClientSettings;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.PauseScreen;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;

final class WalkChecks {
   private static final int PEEK = 47;
   private static final String LONG = "A title that a server wrote for a much wider window than this one";
   private final UiTestController t;
   private final String server;
   private final Minecraft mc = Minecraft.m_20213497();
   private boolean bobbing;
   private C_30593188 sidebar;
   private int slot;
   private long written;

   WalkChecks(UiTestController t, String server) {
      this.t = t;
      this.server = server;
   }

   void build() {
      this.viewBobbing();
      this.zoom();
      this.scoreboard();
      this.titles();
      this.peek();
      this.leave();
   }

   private void step(UiTestController.Step r) {
      this.t.steps.add(r);
   }

   private void viewBobbing() {
      this.step(() -> {
         this.bobbing = this.mc.f_58088711.f_16743685;
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = new C_88708284(C_97448347.f_77207181);
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 30.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 25.0F;
         this.t.waitTicks(30);
      });
      this.step(() -> {
         this.mc.m_52715402(new WalkChecks.Still());
         this.t.waitMillis(300L);
      });
      this.step(() -> {
         C_57778754 p = this.mc.f_28396371;
         p.f_47980428 = p.f_37851489 = 0.35F;
         p.f_50213638 = p.f_03780072 = 0.1F;
         p.f_13958226 = p.f_66910494 = 3.0F;
         p.f_11999391 = p.f_67908378 = p.f_80130373 - 40.0F;
         p.f_67640190 = p.f_96860657 = p.f_03549461 - 20.0F;
      });
      this.bob("vanilla", true, null);
      this.bob("vanilla-off", false, null);
      this.bob("full", true, new int[]{100, 100, 100, 100});
      this.bob("hand-only", true, new int[]{0, 100, 100, 100});
      this.bob("camera-only", true, new int[]{100, 0, 100, 100});
      this.bob("not-sideways", true, new int[]{100, 100, 0, 100});
      this.bob("no-sway", true, new int[]{0, 0, 100, 0});
      this.step(() -> {
         this.same("View Bobbing: at 100% it is the game's own", "vanilla", "full", 0, 0);
         this.different("View Bobbing: the game moves the world and the hand", "vanilla", "vanilla-off", 1000, 1000);
         this.same("View Bobbing: with the hand only, the world stands as with the game's option off", "vanilla-off", "hand-only", 0, -1);
         this.different("View Bobbing: and the hand moves", "vanilla-off", "hand-only", -1, 1000);
         this.same("View Bobbing: with the camera only, the world moves as in the game", "vanilla", "camera-only", 0, -1);
         this.different("View Bobbing: and the hand stands", "vanilla", "camera-only", -1, 1000);
         this.different("View Bobbing: without the way from side to side the picture is another one", "vanilla", "not-sideways", 1000, 1000);
         this.same("View Bobbing: the sway of the hand leaves the world alone", "vanilla-off", "no-sway", 0, -1);
         this.different("View Bobbing: without sway the hand is in its place", "vanilla-off", "no-sway", -1, 1000);
         this.mc.f_58088711.f_16743685 = this.bobbing;
         Features.VIEW_BOBBING.resetSettings();
         Features.VIEW_BOBBING.setEnabled(false);
         this.mc.m_52715402(null);
         this.t.waitTicks(3);
      });
   }

   private void bob(String name, boolean on, int[] parts) {
      this.step(() -> {
         this.mc.f_58088711.f_16743685 = on;
         Features.VIEW_BOBBING.setEnabled(parts != null);
         if (parts != null) {
            Features.VIEW_BOBBING.camera.set(parts[0]);
            Features.VIEW_BOBBING.hand.set(parts[1]);
            Features.VIEW_BOBBING.sideways.set(parts[2]);
            Features.VIEW_BOBBING.sway.set(parts[3]);
         }

         this.t.waitFrames(6);
      });
      this.step(() -> {
         Files.deleteIfExists(this.picture(name).toPath());
         this.t.shot(this.picture(name).getName());
         this.written = System.nanoTime() + 5000000000L;
      });
      this.step(() -> {
         if (!readable(this.picture(name)) && System.nanoTime() < this.written) {
            this.t.again();
            this.t.waitMillis(50L);
         }
      });
   }

   private File picture(String name) {
      return new File(new File(this.mc.f_25803373, "screenshots"), "uitest-120-bob-" + name + ".png");
   }

   private static boolean readable(File picture) {
      try {
         return picture.isFile() && ImageIO.read(picture) != null;
      } catch (RuntimeException | IOException var2) {
         return false;
      }
   }

   private void same(String what, String a, String b, int world, int hand) {
      int[] n = this.differing(a, b);
      this.t.check(what, n[2] > 0 && (world < 0 || n[0] == 0) && (hand < 0 || n[1] == 0), told(n));
   }

   private void different(String what, String a, String b, int world, int hand) {
      int[] n = this.differing(a, b);
      this.t.check(what, n[2] > 0 && n[0] >= world && n[1] >= hand, told(n));
   }

   private static String told(int[] n) {
      return n[0] + " pixels of the world and " + n[1] + " around the hand differ, of " + n[2];
   }

   private int[] differing(String a, String b) {
      int[] n = new int[3];

      try {
         BufferedImage one = ImageIO.read(this.picture(a));
         BufferedImage two = ImageIO.read(this.picture(b));
         int w = one.getWidth();
         int h = one.getHeight();

         for (int y = h / 8; y < h && w == two.getWidth() && h == two.getHeight(); y++) {
            for (int x = 0; x < w; x++) {
               n[2]++;
               if ((one.getRGB(x, y) & 16777215) != (two.getRGB(x, y) & 16777215)) {
                  n[x > w / 2 && y > h / 4 ? 1 : 0]++;
               }
            }
         }
      } catch (IOException var10) {
         this.t.check("the pictures can be read", false, var10.toString());
      }

      return n;
   }

   private void zoom() {
      this.step(() -> {
         this.t.check("Zoom: without it the view bobs as always", Features.ZOOM.bobbing() == 1.0F, Features.ZOOM.bobbing() + "");
         KeyInjector.down(46);
         this.t.waitMillis(700L);
      });
      this.step(() -> {
         float left = Features.ZOOM.bobbing();
         this.t.check("Zoom: at 4x a quarter of the bobbing is left", Math.abs(left - 0.25F) < 0.01F, left + "");
         Features.ZOOM.steady.set(false);
         this.t.check("Zoom: all of it with Steady view off", Features.ZOOM.bobbing() == 1.0F, Features.ZOOM.bobbing() + "");
         Features.ZOOM.steady.reset();
         KeyInjector.up(46);
         this.t.waitMillis(700L);
      });
   }

   private void scoreboard() {
      this.step(() -> {
         C_73166169 board = this.mc.f_26407825.m_63054104();
         this.sidebar = board.m_33408372("uitest_real", C_66561723.f_36934639);
         this.sidebar.m_54775007("Real scores");
         this.points("Red team", 3, "Blue team", 2, "Green team", 1);
         board.m_17466462(1, this.sidebar);
         Features.SCOREBOARD.resetSettings();
         Features.SCOREBOARD.setEnabled(true);
         Features.SCOREBOARD.keepScores.set(true);
         this.t.shotAfter("uitest-121-sidebar-lines.png", 4);
      });
      this.step(() -> {
         this.t.check("Scoreboard: numbers that count the lines are hidden", !Overlay.sidebarNumbers(this.sidebar), "");
         this.points("Red team", 12, "Blue team", 3, "Green team", 0);
         this.t.shotAfter("uitest-121b-sidebar-scores.png", 4);
      });
      this.step(() -> {
         this.t.check("Scoreboard: real scores stay", Overlay.sidebarNumbers(this.sidebar), "");
         Features.SCOREBOARD.keepScores.set(false);
         this.t.check("Scoreboard: and are hidden without the setting", !Overlay.sidebarNumbers(this.sidebar), "");
         this.mc.f_26407825.m_63054104().m_17466462(1, null);
         this.mc.f_26407825.m_63054104().m_03546530(this.sidebar);
         Features.SCOREBOARD.resetSettings();
         Features.SCOREBOARD.setEnabled(false);
      });
   }

   private void points(Object... lines) {
      for (int i = 0; i < lines.length; i += 2) {
         this.mc.f_26407825.m_63054104().m_82461954((String)lines[i], this.sidebar).m_75787907((Integer)lines[i + 1]);
      }
   }

   private void titles() {
      this.step(() -> {
         Features.TITLES.resetSettings();
         Features.TITLES.setEnabled(true);
         Features.TITLES.scale.set(100.0);
         this.mc.f_28235293.m_80802341(null, null, 0, 400, 0);
         this.mc.f_28235293.m_80802341(null, "and a second line below it", -1, -1, -1);
         this.mc.f_28235293.m_80802341("A title that a server wrote for a much wider window than this one", null, -1, -1, -1);
         this.t.shotAfter("uitest-122-title-cut.png", 4);
      });
      this.step(
         () -> {
            float wide = this.titleWidth();
            Features.TITLES.fit.set(true);
            float fits = this.titleWidth();
            int screen = new C_43718703(this.mc).m_39119333();
            this.t
               .check(
                  "Title: a long one is wider than the screen, and fits with the setting",
                  wide > screen && fits <= screen && fits > screen * 0.9F,
                  wide + " and " + fits + " of " + screen
               );
            this.t.shotAfter("uitest-122b-title-fits.png", 4);
         }
      );
      this.step(() -> {
         this.mc.f_28235293.m_80802341(null, null, -1, -1, -1);
         this.mc.f_28235293.m_78505560();
         Features.TITLES.resetSettings();
         Features.TITLES.setEnabled(false);
      });
   }

   private float titleWidth() {
      int text = this.mc.f_21497584.m_09235706("A title that a server wrote for a much wider window than this one");
      return text * Features.TITLES.scale(4.0F, text, new C_43718703(this.mc).m_39119333());
   }

   private void peek() {
      this.step(() -> {
         Features.CHAT.peek.set(47);
         this.slot = this.mc.f_28396371.f_29439708.f_13682807;

         for (int i = 1; i <= 80; i++) {
            this.say("Line " + i);
         }

         this.t.waitTicks(8);
      });
      this.step(() -> {
         this.t.check("Chat: closed before the key", !this.chat().m_96530659() && !Features.CHAT.scrolled(1), "");
         KeyInjector.down(47);
         this.t.waitTicks(4);
      });
      this.step(() -> {
         this.t.check("Chat: the peek key shows all of it, without a screen", this.chat().m_96530659() && this.mc.f_70816363 == null, "");
         this.t.shotAfter("uitest-123-peek.png", 3);
      });
      this.step(() -> {
         KeyInjector.wheel(1);
         this.t.waitTicks(4);
      });
      this.step(
         () -> {
            int at = this.scrollPos();
            this.t
               .check(
                  "Chat: the wheel scrolls it by seven lines, the hotbar slot stays",
                  at == 7 && this.mc.f_28396371.f_29439708.f_13682807 == this.slot,
                  "line " + at + ", slot " + this.mc.f_28396371.f_29439708.f_13682807
               );
            this.say("A new line");
            this.t.check("Chat: a new message does not move what is being read", this.scrollPos() == at + 1, "line " + this.scrollPos());
            this.t.shotAfter("uitest-123b-peek-scrolled.png", 3);
         }
      );
      this.step(() -> {
         KeyInjector.up(47);
         this.t.waitTicks(4);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Chat: without the key it is as before, at the newest line", !this.chat().m_96530659() && this.scrollPos() == 0, "line " + this.scrollPos()
               );
            Features.CHAT.peekToggle.set(true);
            KeyInjector.tap(47);
            this.t.waitTicks(6);
         }
      );
      this.step(() -> {
         this.t.check("Chat: one press shows it", this.chat().m_96530659(), "");
         KeyInjector.tap(47);
         this.t.waitTicks(6);
      });
      this.step(() -> {
         this.t.check("Chat: the next one hides it", !this.chat().m_96530659(), "");
         Features.CHAT.peekToggle.reset();
         Features.CHAT.peek.reset();
         this.chat().m_41669221();
      });
   }

   private C_51094326 chat() {
      return this.mc.f_28235293.m_20387035();
   }

   private void say(String text) {
      this.chat().m_01836522(new C_69136080(text));
   }

   private int scrollPos() {
      try {
         Field f = C_51094326.class.getDeclaredField("scrollPos");
         f.setAccessible(true);
         return f.getInt(this.chat());
      } catch (ReflectiveOperationException var2) {
         throw new IllegalStateException(var2);
      }
   }

   private void leave() {
      ClientSettings settings = AetherisCore.get().modules.client;
      this.step(() -> {
         settings.askToLeave.set(true);
         this.t.check("Disconnect: a world of one's own is left without a question", !PauseScreen.asks(this.mc), "");
      });
      if (this.server.isEmpty()) {
         this.step(() -> {
            settings.askToLeave.reset();
            this.t.skipped("Disconnect: the question on a server", "no -Daetheris.uitest.server=host:port");
         });
      } else {
         this.step(() -> {
            this.t.tickAction = () -> {
               this.mc.f_26407825.m_99760164();
               this.mc.m_85741928((C_34399650)null);
               this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, new C_91543234("uitest", this.server, false)));
            };
            this.t.waitTicks(40);
         });
         long[] until = new long[1];
         this.step(() -> until[0] = System.nanoTime() + 60000000000L);
         this.step(() -> {
            if ((this.mc.f_26407825 == null || this.mc.f_28396371 == null || this.mc.f_70816363 != null) && System.nanoTime() < until[0]) {
               this.t.again();
               this.t.waitMillis(100L);
            }
         });
         this.step(() -> {
            this.mc.m_52715402(new PauseScreen());
            this.t.waitMillis(400L);
         });
         this.press("Disconnect", "uitest-124-disconnect-asks.png");
         this.step(() -> {
            this.t.check("Disconnect: the first press asks", this.mc.f_26407825 != null && this.at("Click again to disconnect") != null, "");
            this.click("Click again to disconnect");
            this.click("Click again to disconnect");
            this.t.waitMillis(3300L);
         });
         this.step(() -> {
            this.t.check("Disconnect: the second one leaves", this.mc.f_26407825 == null, "screen " + this.mc.f_70816363);
            settings.clientMenus.set(false);
            this.t.tickAction = () -> this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, new C_91543234("uitest", this.server, false)));
            this.t.waitTicks(40);
         });
         this.step(() -> until[0] = System.nanoTime() + 60000000000L);
         this.step(() -> {
            if ((this.mc.f_26407825 == null || this.mc.f_28396371 == null || this.mc.f_70816363 != null) && System.nanoTime() < until[0]) {
               this.t.again();
               this.t.waitMillis(100L);
            }
         });
         this.step(() -> {
            this.mc.m_52715402(new C_55401126());
            this.t.waitTicks(3);
         });
         this.step(
            () -> {
               this.gameButton();
               this.gameButton();
               this.t
                  .check(
                     "Disconnect: a double click in the game's own menu only asks",
                     this.mc.f_26407825 != null && "Click again to disconnect".equals(this.gameLabel()),
                     this.gameLabel()
                  );
               this.t.shotAfter("uitest-124b-disconnect-asks-game.png", 3);
            }
         );
         this.step(() -> this.t.waitMillis(3300L));
         this.step(
            () -> {
               this.t
                  .check(
                     "Disconnect: the question goes away by itself",
                     this.mc.f_26407825 != null && !"Click again to disconnect".equals(this.gameLabel()),
                     this.gameLabel()
                  );
               this.gameButton();
               this.t.waitMillis(500L);
            }
         );
         this.step(() -> {
            this.gameButton();
            this.t.check("Disconnect: the second press in the game's own menu leaves", this.mc.f_26407825 == null, "screen " + this.mc.f_70816363);
            settings.clientMenus.reset();
            settings.askToLeave.reset();
            this.mc.m_52715402(new C_95462098());
         });
      }
   }

   private int[] at(String label) {
      return this.mc.f_70816363 instanceof PauseScreen p ? p.buttonPoint(label) : null;
   }

   private void click(String label) {
      int[] at = this.at(label);
      if (at != null) {
         this.t.clickUi(at, 0);
      }
   }

   private void press(String label, String picture) {
      this.step(() -> {
         this.click(label);
         this.t.shotAfter(picture, 3);
      });
   }

   private void gameButton() {
      C_85125467 b = this.gameLeave();
      if (b != null) {
         ((GuiScreenAccessor)this.mc.f_70816363).aetheris$mouseClicked(b.f_99054304 + 5, b.f_24716782 + 5, 0);
      }
   }

   private String gameLabel() {
      C_85125467 b = this.gameLeave();
      return b == null ? null : b.f_35112386;
   }

   private C_85125467 gameLeave() {
      if (this.mc.f_70816363 instanceof C_55401126 menu) {
         for (C_85125467 b : List.copyOf(((GuiScreenAccessor)menu).aetheris$getButtonList())) {
            if (b.f_92999450 == 1) {
               return b;
            }
         }
      }

      return null;
   }

   private static final class Still extends C_85740840 {
      @Override
      public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      }
   }
}
