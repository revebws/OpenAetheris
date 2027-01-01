package dev.aetheris.mc189.uitest;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Chat;
import dev.aetheris.mc189.features.ChatView;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.LightLevels;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.worldhud.MinimapHud;
import dev.aetheris.mc189.worldhud.WorldModules;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.unmapped.C_13378080;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_92766678;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class SuggestedChecks extends PartChecks {
   private static final int AWAY = 9;
   private final Map<C_32594356, C_15815210> before = new LinkedHashMap<>();
   private boolean hidden;
   private float fov;
   private C_32594356 feet;

   SuggestedChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_11202516);
      this.step(() -> {
         this.hidden = this.mc.f_58088711.f_06955029;
         this.fov = this.mc.f_58088711.f_24379561;
         this.mc.f_58088711.f_24379561 = 70.0F;
         this.feet = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.m_41837471().f_80314167 + 0.01, this.mc.f_28396371.f_97691941);
      });
      this.t.withoutMobs();
      this.lightLevels();
      this.behindAWall();
      this.minimap();
      this.menu();
      this.t.mobsAgain();
      this.chat();
      this.pause();
      new GameStatsChecks(this.t).build();
      new RequestChecks(this.t).build();
      this.step(() -> {
         this.putBack();
         this.mc.f_58088711.f_06955029 = this.hidden;
         this.mc.f_58088711.f_24379561 = this.fov;
         this.t.waitTicks(10);
      });
      this.restore();
   }

   private void shot(String name, Consumer<BufferedImage> use) {
      this.step(() -> this.t.postShotNamed(name));
      this.step(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null) {
            use.accept(image);
         } else if (System.nanoTime() >= this.t.deadline) {
            this.t.check("screenshot " + name, false, "not written");
         }
      });
   }

   private void look(double yaw, double pitch) {
      this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = (float)yaw;
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = (float)pitch;
   }

   private void set(C_32594356 at, C_15815210 state) {
      this.before.putIfAbsent(at, this.mc.f_26407825.m_77852500(at));
      this.server(p -> p.f_94306729.m_19433688(at, state));
   }

   private void putBack() {
      Map<C_32594356, C_15815210> was = new LinkedHashMap<>(this.before);
      this.before.clear();
      this.server(p -> was.forEach(p.f_94306729::m_19433688));
   }

   private C_32594356 top(int x, int z) {
      return this.mc.f_26407825.m_90348200(new C_32594356(x, 0, z)).m_23145905();
   }

   private void lightLevels() {
      LightLevels levels = Features.LIGHT_LEVELS;
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = true;
         levels.resetSettings();
         levels.setEnabled(true);
         this.look(0.0, 35.0);
         this.set(this.feet.m_78204897(0, 0, 5), C_53524147.f_49757434.m_52891069());
         this.t.waitTicks(20);
      });
      this.step(
         () -> {
            int right = 0;
            int wrong = 0;
            int dark = 0;
            int bright = 0;
            StringBuilder what = new StringBuilder();

            for (int x = -12; x <= 12; x++) {
               for (int z = -12; z <= 12; z++) {
                  C_32594356 at = this.top(this.feet.m_32364273() + x, this.feet.m_23514936() + z).m_61542932();
                  if (Math.abs(at.m_62825721() - this.feet.m_62825721()) <= 8
                     && C_64041439.m_20835865(this.mc.f_26407825, at.m_23145905())
                     && this.mc.f_26407825.m_77852500(at.m_23145905()).m_41958956() != C_53524147.f_00815087) {
                     int shown = levels.shown(at);
                     int is = this.mc.f_26407825.m_15475075(C_92766678.f_19924308, at);
                     if (shown == is) {
                        right++;
                        dark += is == 0 ? 1 : 0;
                        bright += is >= 12 ? 1 : 0;
                     } else if (wrong++ < 4) {
                        what.append(at).append(" shows ").append(shown).append(", is ").append(is).append("; ");
                     }
                  }
               }
            }

            this.t
               .check(
                  "Light levels: every block around has the number of its light",
                  wrong == 0 && right > 200 && dark > 20 && bright >= 5,
                  right + " right, " + wrong + " wrong, " + dark + " without light, " + bright + " bright; " + what
               );
            this.t.check("Light levels: none in the air", levels.shown(this.feet.m_64154259(3)) == -1, String.valueOf(levels.shown(this.feet.m_64154259(3))));
            this.t.shotAfter("uitest-150-light-levels.png", 3);
         }
      );
      this.step(() -> {
         this.putBack();
         this.t.waitTicks(20);
      });
      this.step(
         () -> this.t
            .check(
               "Light levels: they follow when the torch goes",
               levels.shown(this.feet.m_78204897(0, 0, 4)) <= 0,
               String.valueOf(levels.shown(this.feet.m_78204897(0, 0, 4)))
            )
      );
   }

   private void chat() {
      Chat chat = Features.CHAT;
      C_51094326 lines = this.mc.f_28235293.m_20387035();
      ChatView view = (ChatView)lines;
      boolean[] on = new boolean[1];
      BufferedImage[] half = new BufferedImage[1];
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = false;
         on[0] = chat.isEnabled();
         chat.resetSettings();
         chat.setEnabled(true);
         lines.m_41669221();

         for (int n = 1; n <= 60; n++) {
            lines.m_01836522(new C_69136080("Line " + n + " of the chat"));
         }

         this.mc.m_52715402(new C_63704535());
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            lines.m_43105399(7);
            this.t.check("Smooth chat: off, the chat jumps", view.aetheris$gliding() == 0.0F, String.valueOf(view.aetheris$gliding()));
            chat.smooth.set(true);
            lines.m_43105399(7);
            float first = view.aetheris$gliding();
            lines.m_01836522(new C_69136080("A line that comes meanwhile"));
            float then = view.aetheris$gliding();
            this.t
               .check(
                  "Smooth chat: it starts at the old place, and a new line does not push it",
                  first < -4.0F && first >= -7.0F && then <= 0.0F && then - first < 3.0F,
                  first + " and " + then
               );
            view.aetheris$holdGlide(-2.5F);
         }
      );
      this.shot("uitest-158-chat-between-lines.png", image -> half[0] = image);
      this.step(() -> view.aetheris$holdGlide(-3.0F));
      this.shot("uitest-158b-chat-on-a-line.png", image -> {
         int line = Math.round(9 * new C_43718703(this.mc).m_51467571() * lines.m_22474860());
         int bottom = image.getHeight() - 28 * new C_43718703(this.mc).m_51467571();
         int same = 0;
         int all = 0;

         for (int y = bottom - 15 * line; y < bottom - 3 * line; y++) {
            for (int x = 6; x < 200; x++) {
               boolean text = (image.getRGB(x, y) >> 16 & 0xFF) > 200;
               all += text ? 1 : 0;
               same += text && (half[0].getRGB(x, y + (line - line / 2)) >> 16 & 0xFF) > 200 ? 1 : 0;
            }
         }

         this.t.check("Smooth chat: between two lines all of them are half a line lower", all > 1000 && same > all * 9 / 10, same + " of " + all);
         view.aetheris$holdGlide(0.0F);
         lines.m_43105399(3);
         this.t.waitMillis(300L);
      });
      this.step(() -> {
         this.t.check("Smooth chat: it arrives", view.aetheris$gliding() == 0.0F, String.valueOf(view.aetheris$gliding()));
         this.t.shotAfter("uitest-159-chat-arrived.png", 2);
      });
      this.step(() -> {
         lines.m_43105399(-3);
         lines.m_72776213();
         this.t.check("Smooth chat: closing the chat ends it", view.aetheris$gliding() == 0.0F, "");
         this.mc.m_52715402(null);
         chat.resetSettings();
         chat.setEnabled(on[0]);
         lines.m_41669221();
         this.t.waitTicks(2);
      });
   }

   private void pause() {
      BooleanSetting ours = AetherisClient.core().modules.client.pauseUnfocused;
      boolean[] was = new boolean[1];
      this.step(() -> {
         was[0] = this.mc.f_58088711.f_30564865;
         ours.set(!was[0]);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Pause when unfocused: the game's option follows the setting", this.mc.f_58088711.f_30564865 == !was[0], "");
         this.mc.f_58088711.f_30564865 = was[0];
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.check("Pause when unfocused: the setting follows F3+P", ours.get() == was[0] && this.mc.f_58088711.f_30564865 == was[0], ""));
   }

   private void behindAWall() {
      LightLevels levels = Features.LIGHT_LEVELS;
      BufferedImage[] with = new BufferedImage[1];
      this.step(() -> {
         this.look(0.0, 0.0);
         this.mc.f_28396371.m_70517412(this.feet.m_32364273() + 0.5, this.mc.f_28396371.f_31030949, this.feet.m_23514936() + 0.5);

         for (int x = -4; x <= 4; x++) {
            for (int y = 0; y < 5; y++) {
               this.set(this.feet.m_78204897(x, y, 2), C_53524147.f_55862445.m_52891069());
            }
         }

         this.t.waitTicks(30);
      });
      this.shot("uitest-151-light-levels-wall.png", image -> {
         with[0] = image;
         levels.setEnabled(false);
         this.t.waitTicks(5);
      });
      this.shot("uitest-151-light-levels-wall-off.png", image -> {
         int different = 0;

         for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
               different += far(image.getRGB(x, y), with[0].getRGB(x, y)) ? 1 : 0;
            }
         }

         with[0] = null;
         this.t.check("Light levels: nothing is seen through a wall", different == 0, different + " pixels different");
         this.putBack();
         this.mc.f_58088711.f_06955029 = false;
         this.t.waitTicks(20);
      });
   }

   private static boolean far(int a, int b) {
      return Math.abs((a >> 16 & 0xFF) - (b >> 16 & 0xFF)) > 24 || Math.abs((a >> 8 & 0xFF) - (b >> 8 & 0xFF)) > 24;
   }

   private void minimap() {
      MinimapHud map = WorldModules.MINIMAP;
      int wool = C_13378080.f_63414629.f_45536788;
      C_15815210 red = C_53524147.f_50460163.m_52891069();
      C_32594356[] at = new C_32594356[2];
      int[] was = new int[2];
      long[] taken = new long[1];
      this.step(() -> {
         map.resetSettings();
         map.setEnabled(true);
         this.look(0.0, 20.0);
         at[0] = this.top(this.feet.m_32364273(), this.feet.m_23514936() + 9).m_61542932();
         at[1] = this.top(this.feet.m_32364273(), this.feet.m_23514936() - 9).m_61542932();
      });
      this.until(
         "Minimap: the ground around is on it",
         () -> map.shown(at[0].m_32364273(), at[0].m_23514936()) != 0
            && map.shown(at[1].m_32364273(), at[1].m_23514936()) != 0
            && map.shown(this.feet.m_32364273() + 40, this.feet.m_23514936() - 40) != 0,
         () -> map.shown(at[0].m_32364273(), at[0].m_23514936())
            + " and "
            + map.shown(at[1].m_32364273(), at[1].m_23514936())
            + " and "
            + map.shown(this.feet.m_32364273() + 40, this.feet.m_23514936() - 40)
      );
      this.step(() -> {
         for (int i = 0; i < 2; i++) {
            was[i] = map.shown(at[i].m_32364273(), at[i].m_23514936());
            this.set(at[i], red);
            this.set(at[i].m_61542932(), red);
         }

         taken[0] = map.taken();
         this.t.waitTicks(80);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Minimap: a change before the player is on it",
                  map.shown(at[0].m_32364273(), at[0].m_23514936()) != was[0],
                  "color " + map.shown(at[0].m_32364273(), at[0].m_23514936()) + ", before " + was[0] + ", red " + wool
               );
            this.t
               .check(
                  "Minimap: a change behind the player's back is not",
                  map.shown(at[1].m_32364273(), at[1].m_23514936()) == was[1],
                  "color " + map.shown(at[1].m_32364273(), at[1].m_23514936()) + ", before " + was[1]
               );
            this.t.shotAfter("uitest-152-minimap.png", 3);
         }
      );
      this.step(() -> {
         this.look(180.0, 20.0);
         this.t.waitTicks(80);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Minimap: it is once the player looks there",
                  map.shown(at[1].m_32364273(), at[1].m_23514936()) != was[1],
                  "color " + map.shown(at[1].m_32364273(), at[1].m_23514936()) + ", before " + was[1] + ", " + (map.taken() - taken[0]) + " columns taken over"
               );
            this.<BooleanSetting>setting(map, "turning").set(true);
            EnumSetting<?> shape = this.setting(map, "shape");
            shape.cycle(1);
            Features.WAYPOINTS.setEnabled(true);
            this.look(135.0, 20.0);
            this.t.shotAfter("uitest-153-minimap-round-turning.png", 5);
         }
      );
      this.step(() -> {
         Features.WAYPOINTS.setEnabled(false);
         map.resetSettings();
         map.setEnabled(false);
         this.putBack();
         this.t.waitTicks(20);
      });
   }

   private void menu() {
      this.step(() -> {
         AetherisScreen.remembers = true;
         AetherisScreen m = new AetherisScreen(null);
         this.mc.m_52715402(m);
         m.openModule(Features.ZOOM);
         this.mc.m_52715402(null);
         this.mc.m_52715402(AetherisScreen.reopen(null));
         this.t.waitMillis(400L);
      });
      this.step(
         () -> {
            AetherisScreen m = this.t.menu();
            this.t.check("Menu: opens at the module where it was closed", m.getOpenModule() == Features.ZOOM, String.valueOf(m.getOpenModule()));
            m.injectKey('f', 33);
            m.injectKey('p', 25);
            this.t
               .check(
                  "Menu: a letter on a module's page begins a search",
                  m.getOpenModule() == null && m.searchText().equals("fp"),
                  m.getOpenModule() + ", " + m.searchText()
               );
            this.mc.m_52715402(null);
            this.mc.m_52715402(AetherisScreen.reopen(null));
            this.t.waitMillis(400L);
         }
      );
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         this.t.check("Menu: opens with the search it was closed with", m.searchText().equals("fp") && m.isSearchFocused(), m.searchText());
         m.injectKey('z', 44);
         this.t.check("Menu: and the next letter begins another", m.searchText().equals("z"), m.searchText());
         AetherisScreen.remembers = false;
         this.mc.m_52715402(null);
         this.t.check("Menu: a new one begins with the search", AetherisScreen.reopen(null).searchText().isEmpty(), "");
      });
   }
}
