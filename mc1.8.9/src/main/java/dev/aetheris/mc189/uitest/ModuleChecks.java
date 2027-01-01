package dev.aetheris.mc189.uitest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.core.ClientSettings;
import dev.aetheris.core.Module;
import dev.aetheris.core.ServerProfiles;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.SharedLook;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Chat;
import dev.aetheris.mc189.features.ChatEntry;
import dev.aetheris.mc189.features.ChatSorter;
import dev.aetheris.mc189.features.ChatTab;
import dev.aetheris.mc189.features.ChatView;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.FreeLook;
import dev.aetheris.mc189.features.HitParticles;
import dev.aetheris.mc189.features.Perspective;
import dev.aetheris.mc189.features.QuickCommands;
import dev.aetheris.mc189.features.ServerSwitch;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.features.Sounds;
import dev.aetheris.mc189.features.TabList;
import dev.aetheris.mc189.features.Tooltips;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.ChatTools;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.gui.VideoSectionScreen;
import dev.aetheris.mc189.gui.Widgets;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.input.HotbarKeys;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.mixin.SoundHandlerAccessor;
import dev.aetheris.mc189.mixin.SoundManagerAccessor;
import dev.aetheris.mc189.worldhud.StopwatchHud;
import dev.aetheris.mc189.worldhud.WorldModules;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_74891195;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87105418;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_76792751.C_92207510;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

final class ModuleChecks {
   private static final String PROFILE = "uitest modules";
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private C_57526564 difficultyBefore;
   private static final String[] NOTICES = new String[]{
      "§b[MVP§c+§b] Someone§f §6joined the lobby!",
      "§aFriend > §r§aMate §eleft.",
      "§2Guild > §eMember §ajoined.",
      "§a[VIP] Mate §ejoined the party.",
      "§e✦ §6[MVP++] Giver §egifted the §aVIP §erank to Taker! §e✦",
      "§aYou have 14 unclaimed leveling rewards!",
      "§4[WATCHDOG ANNOUNCEMENT]",
      "§9§m-----------------------------------"
   };
   private static final int LIST = 100;
   private static final int WINDOWS = 16;

   ModuleChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   void build() {
      this.noHitDelay();
      this.hotbarKeys();
      this.aim();
      this.tooltips();
      this.perspective();
      this.freeLook();
      this.particles();
      this.sounds();
      this.quickCommands();
      this.stopwatch();
      this.overlay();
      this.chat();
      this.chatTabs();
      this.chatPortions();
      this.chatPresets();
      this.serverProfiles();
      this.fieldOfView();
      this.tabList();
      this.hudLook();
      this.saving();
      this.placement();
      this.menu();
      this.descriptions();
   }

   private void hotbarKeys() {
      int[] slot = new int[3];
      boolean[] focus = new boolean[1];
      int one = 2;
      this.step(() -> {
         slot[2] = this.mc.f_28396371.f_29439708.f_13682807;
         focus[0] = this.mc.f_92501186;
         this.mc.f_92501186 = true;
         this.look(-90.0F);
         KeyInjector.tap(8);
         this.t.waitTicks(3);
      });
      this.quickKeys("2 then 1", 0, -1, () -> {
         KeyInjector.tap(3);
         KeyInjector.tap(2);
      });
      this.quickKeys("4, 9, 4", 3, -1, () -> {
         KeyInjector.tap(5);
         KeyInjector.tap(10);
         KeyInjector.tap(5);
      });
      this.quickKeys("6, a click, 2", 1, 5, () -> {
         KeyInjector.tap(7);
         KeyInjector.leftClick();
         KeyInjector.tap(3);
      });
      this.quickKeys("7 down, a click before it is up, 3", 2, 6, () -> {
         KeyInjector.down(8);
         KeyInjector.leftClick();
         KeyInjector.up(8);
         KeyInjector.tap(4);
      });
      this.quickKeys("a click, then 8", 7, 2, () -> {
         KeyInjector.leftClick();
         KeyInjector.tap(9);
      });
      this.quickKeys("5, then one notch down", 5, -1, () -> {
         KeyInjector.tap(6);
         KeyInjector.wheel(-1);
      });
      this.step(() -> {
         this.mc.f_28396371.f_29439708.f_13682807 = slot[2];
         this.mc.f_92501186 = focus[0];
         this.look(0.0F);
         this.t.waitTicks(5);
      });
   }

   private void quickKeys(String what, int last, int atClick, Runnable input) {
      int[] at = new int[3];
      this.step(() -> {
         HotbarKeys.clicked = -1;
         at[0] = this.mc.f_28396371.f_29439708.f_13682807;
         input.run();
         this.t.waitFrames(1);
      });
      this.step(() -> {
         at[1] = HotbarKeys.drawn;
         this.t.waitTicks(1);
      });
      this.step(() -> {
         at[2] = this.mc.f_28396371.f_29439708.f_13682807;
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            int now = this.mc.f_28396371.f_29439708.f_13682807;
            int server = this.mc.m_37046522().m_49852985().m_26937057(this.mc.f_28396371.m_90846921()).f_29439708.f_13682807;
            this.t
               .check(
                  "Hotbar keys: " + what,
                  at[1] == last && at[2] == last && now == last && server == last && HotbarKeys.clicked == atClick,
                  "from slot "
                     + (at[0] + 1)
                     + ": frame drawn at "
                     + (at[1] + 1)
                     + ", after the tick "
                     + (at[2] + 1)
                     + ", later "
                     + (now + 1)
                     + ", server "
                     + (server + 1)
                     + ", clicked with "
                     + (HotbarKeys.clicked + 1)
               );
         }
      );
   }

   private void gameMode(C_36868821 mode) {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921()).m_51816941(mode));
   }

   private void difficulty(C_57526564 difficulty) {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> server.m_92698909(difficulty));
   }

   private String where() {
      return String.format(Locale.ROOT, "at %.2f %.2f %.2f", this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941);
   }

   private void noHitDelay() {
      MinecraftAccessor game = (MinecraftAccessor)this.mc;
      C_87105418[] pig = new C_87105418[1];
      float[] seen = new float[3];
      boolean[] focus = new boolean[1];
      C_88708284[] held = new C_88708284[1];
      this.step(() -> {
         this.difficultyBefore = this.mc.f_26407825.m_94969461();
         this.difficulty(C_57526564.f_55214254);
         focus[0] = this.mc.f_92501186;
         this.mc.f_92501186 = true;
         held[0] = this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807];
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = null;
         this.mc.f_28396371.f_77844715.f_86452611 = false;
         this.gameMode(C_36868821.f_41548459);
         C_29144146 server = this.mc.m_37046522();
         server.m_78135006(() -> {
            C_49202226 player = server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921());
            C_87105418 p = new C_87105418(player.f_94306729);
            p.m_70517412(player.f_78826675, player.f_31030949, player.f_97691941 + 2.0);
            p.m_42239683(true);
            player.f_94306729.m_09670988(p);
            pig[0] = p;
         });
         this.t.waitTicks(30);
      });

      for (int round = 0; round < 2; round++) {
         boolean vanilla = round == 0;
         this.step(() -> {
            this.look(-90.0F);
            this.t.waitTicks(2);
         });
         this.step(() -> {
            KeyInjector.leftButton(true);
            this.t.waitTicks(2);
         });
         this.step(() -> {
            seen[0] = game.aetheris$attackPause();
            if (vanilla) {
               game.aetheris$setAttackPause(10);
            }

            this.look((float)Math.toDegrees(Math.atan2(this.mc.f_28396371.m_75246573() - 0.45, 2.0)));
            this.t.waitTicks(2);
         });
         this.step(() -> {
            seen[1] = pig[0].m_09697920();
            KeyInjector.leftButton(false);
            KeyInjector.leftButton(true);
            this.t.waitTicks(4);
         });
         this.step(
            () -> {
               seen[2] = pig[0].m_09697920();
               String detail = "pause "
                  + seen[0]
                  + ", pig "
                  + seen[1]
                  + " -> "
                  + seen[2]
                  + ", survival "
                  + this.mc.f_17639899.m_55852432()
                  + ", "
                  + this.where()
                  + ", looking at "
                  + this.mc.f_81460813;
               if (vanilla) {
                  this.t.check("No hit delay: with vanilla's pause the click after a miss is lost", seen[2] == seen[1], detail);
               } else {
                  this.t.check("No hit delay: the click after a miss hits", seen[0] == 0.0F && seen[2] == seen[1] - 1.0F, detail);
               }

               KeyInjector.leftButton(false);
               this.t.waitTicks(25);
            }
         );
      }

      this.step(() -> {
         this.mc.m_52715402(new C_63704535());
         this.t.waitTicks(3);
      });
      this.step(() -> {
         int pause = game.aetheris$attackPause();
         this.t.check("No hit delay: the pause while a screen is open stays", pause > 9000, String.valueOf(pause));
         this.mc.m_52715402(null);
         this.mc.f_92501186 = focus[0];
         this.look(0.0F);
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = held[0];
         this.mc.m_37046522().m_78135006(() -> pig[0].m_96197347());
         this.gameMode(C_36868821.f_11202516);
         this.t.waitTicks(10);
      });
   }

   private C_32594356 target() {
      this.mc.f_19113424.m_09175101(0.5F);
      return this.mc.f_81460813 == null ? null : this.mc.f_81460813.m_76126067();
   }

   private void aim() {
      C_32594356[] seen = new C_32594356[2];
      this.step(() -> {
         this.look(45.0F);
         this.t.waitTicks(4);
      });
      this.step(
         () -> {
            seen[0] = this.target();
            this.mc.f_28396371.m_74052865(600.0F, 0.0F);
            seen[1] = this.target();
            float head = this.mc.f_28396371.f_50412996;
            this.t
               .check(
                  "Crosshair target: a turn moves it in the same frame",
                  seen[0] != null
                     && seen[1] != null
                     && !seen[0].equals(seen[1])
                     && Math.abs(this.mc.f_28396371.f_80130373 - 90.0F) < 0.01F
                     && Math.abs(head) < 0.01F,
                  seen[0]
                     + " -> "
                     + seen[1]
                     + " ("
                     + this.mc.f_81460813
                     + "), "
                     + this.where()
                     + ", yaw "
                     + this.mc.f_28396371.f_80130373
                     + ", head yaw still "
                     + head
               );
            this.t.waitTicks(4);
         }
      );
      this.step(
         () -> {
            C_32594356 settled = this.target();
            this.t
               .check(
                  "Crosshair target: the ticks after the turn change nothing",
                  settled != null && settled.equals(seen[1]),
                  seen[1] + " -> " + settled + ", head yaw " + this.mc.f_28396371.f_50412996
               );
            this.look(0.0F);
            this.difficulty(this.difficultyBefore);
         }
      );
   }

   private void look(float pitch) {
      this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = pitch;
   }

   private static C_88708284 withLore(int lines, int width) {
      C_88708284 stack = new C_88708284(C_97448347.f_77207181);
      stack.m_88755881(357);
      C_79370641 lore = new C_79370641();
      StringBuilder wide = new StringBuilder();

      while (wide.length() < width) {
         wide.append("lore ").append(wide.length()).append(' ');
      }

      for (int i = 1; i <= lines; i++) {
         lore.m_43125067(new C_74891195("Line " + i + " " + wide));
      }

      C_74087615 display = new C_74087615();
      display.m_21770494("Lore", lore);
      display.m_91017064("Name", lines + " lines");
      stack.m_71422766(new C_74087615());
      stack.m_26390291().m_21770494("display", display);
      return stack;
   }

   private void hoverHeldItem(C_88708284 stack) {
      this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = stack;
      this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
      this.t.waitTicks(3);
   }

   private void cursorToHotbar() {
      if (this.mc.f_70816363 instanceof C_87711245 screen) {
         int var7 = new C_43718703(this.mc).m_51467571();
         GuiContainerAccessor at = (GuiContainerAccessor)screen;

         for (Object o : screen.f_76651046.f_84566804) {
            C_12356698 slot = (C_12356698)o;
            if (slot.m_80837470(this.mc.f_28396371.f_29439708, this.mc.f_28396371.f_29439708.f_13682807)) {
               this.t.point((at.aetheris$guiLeft() + slot.f_95205544 + 8) * var7, (at.aetheris$guiTop() + slot.f_40293340 + 8) * var7);
            }
         }
      }
   }

   private void tooltips() {
      Tooltips tips = Features.TOOLTIPS;
      this.step(() -> {
         tips.resetSettings();
         this.hoverHeldItem(withLore(70, 10));
      });
      this.step(() -> {
         this.cursorToHotbar();
         this.t.shotAfter("uitest-90-tooltip-vanilla.png", 4);
      });
      this.step(() -> {
         tips.setEnabled(true);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Tooltips: one that does not fit starts at its first line", tips.offsetY() > 0.0F, "moved down by " + tips.offsetY());
         this.t.shotAfter("uitest-90b-tooltip-top.png", 4);
      });
      this.step(() -> {
         tips.smooth.set(false);
         KeyInjector.wheel(-1);
         KeyInjector.wheel(-1);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         float down = tips.scrolledY();
         this.t.check("Tooltips: two wheel notches down scroll six lines (real wheel events)", down == 60.0F, down + " px");

         for (int i = 0; i < 60; i++) {
            KeyInjector.wheel(-1);
         }

         this.t.waitTicks(3);
      });
      this.step(() -> this.t.shotAfter("uitest-90c-tooltip-end.png", 4));
      this.step(() -> {
         for (int i = 0; i < 80; i++) {
            KeyInjector.wheel(1);
         }

         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Tooltips: back at the first line, not past it", tips.scrolledY() == 0.0F, tips.scrolledY() + " px");
         this.hoverHeldItem(withLore(3, 220));
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.cursorToHotbar();
         KeyInjector.wheel(-1);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Tooltips: a wide one scrolls sideways", tips.scrolledX() == 30.0F && tips.scrolledY() == 0.0F, tips.scrolledX() + " / " + tips.scrolledY()
               );
            this.t.shotAfter("uitest-90d-tooltip-wide.png", 4);
         }
      );
      this.step(
         () -> {
            C_88708284 sword = new C_88708284(C_97448347.f_77207181);
            sword.m_88755881(357);
            boolean off = sword.m_01428935(this.mc.f_28396371, false).stream().noneMatch(s -> s.contains("Durability"));
            tips.durability.set(true);
            List<String> on = sword.m_01428935(this.mc.f_28396371, false);
            long advanced = sword.m_01428935(this.mc.f_28396371, true).stream().filter(s -> s.contains("Durability")).count();
            this.t
               .check(
                  "Tooltips: durability numbers, once with F3+H too",
                  off && on.contains("Durability: 1204 / 1561") && advanced == 1L,
                  on.get(on.size() - 1) + ", " + advanced + " with F3+H"
               );
            this.hoverHeldItem(sword);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.cursorToHotbar();
         KeyInjector.wheel(-1);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Tooltips: one that fits stays where vanilla puts it",
                  tips.offsetX() == 0.0F && tips.offsetY() == 0.0F && tips.scrolledY() == 0.0F,
                  tips.offsetX() + " / " + tips.offsetY()
               );
            this.t.shotAfter("uitest-90e-tooltip-durability.png", 4);
         }
      );
      this.step(() -> {
         this.mc.m_52715402(null);
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = null;
         tips.resetSettings();
         this.t.waitTicks(5);
      });
   }

   private void perspective() {
      Perspective view = Features.PERSPECTIVE;
      int f5 = this.mc.f_58088711.f_14746766.m_31350030();
      List<Integer> seen = new ArrayList<>();
      this.step(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         view.setEnabled(true);
      });

      for (int i = 0; i < 3; i++) {
         this.step(() -> {
            KeyInjector.tap(f5);
            this.t.waitTicks(3);
         });
         this.step(() -> seen.add(this.mc.f_58088711.f_33865429));
      }

      this.step(() -> {
         this.t.check("Perspective: F5 goes behind, first person, behind", seen.equals(List.of(1, 0, 1)), seen.toString());
         KeyInjector.tap(f5);
         view.key.set(47);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         seen.clear();
         seen.add(this.mc.f_58088711.f_33865429);
         KeyInjector.down(47);
         this.t.waitTicks(4);
      });
      this.step(() -> {
         seen.add(this.mc.f_58088711.f_33865429);
         KeyInjector.up(47);
         this.t.waitTicks(4);
      });
      this.step(() -> {
         seen.add(this.mc.f_58088711.f_33865429);
         this.t.check("Perspective: from behind while the key is held", seen.equals(List.of(0, 1, 0)), seen.toString());
         view.resetSettings();
         seen.clear();
      });

      for (int i = 0; i < 3; i++) {
         this.step(() -> {
            KeyInjector.tap(f5);
            this.t.waitTicks(3);
         });
         this.step(() -> seen.add(this.mc.f_58088711.f_33865429));
      }

      this.step(() -> this.t.check("Perspective off: vanilla's three views", seen.equals(List.of(1, 2, 0)), seen.toString()));
   }

   private void freeLook() {
      FreeLook look = Features.FREE_LOOK;
      float[] body = new float[2];
      this.step(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         look.setEnabled(true);
         body[0] = this.mc.f_28396371.f_80130373;
         body[1] = this.mc.f_28396371.f_03549461;
         KeyInjector.down(56);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Free Look: the key shows the player from behind",
                  look.active() && this.mc.f_58088711.f_33865429 == 1,
                  look.active() + ", view " + this.mc.f_58088711.f_33865429
               );
            this.t.check("Free Look takes the mouse", look.turn(800.0F, 100.0F), "");
            this.t.waitTicks(3);
         }
      );
      this.step(
         () -> {
            float view = this.mc.m_64046137().f_72637476;
            float wanted = body[0] + 120.0F;
            this.t
               .check(
                  "Free Look turns the camera",
                  Math.abs(view - wanted) < 0.01F && Math.abs(this.mc.m_64046137().f_56957493 - body[1] + 15.0F) < 0.01F,
                  view + " / " + this.mc.m_64046137().f_56957493 + ", from " + body[0] + " / " + body[1]
               );
            this.t
               .check(
                  "Free Look leaves the player as he is",
                  this.mc.f_28396371.f_80130373 == body[0] && this.mc.f_28396371.f_03549461 == body[1],
                  this.mc.f_28396371.f_80130373 + " / " + this.mc.f_28396371.f_03549461
               );
            this.t.shotAfter("uitest-90f-free-look.png", 4);
         }
      );
      this.step(() -> {
         KeyInjector.up(56);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Free Look ends with the key",
                  !look.active() && this.mc.f_58088711.f_33865429 == 0 && !look.turn(8.0F, 0.0F) && this.mc.m_64046137().f_72637476 == body[0],
                  "view " + this.mc.f_58088711.f_33865429 + ", " + this.mc.m_64046137().f_72637476
               );
            Servers.testHypixel = true;
            KeyInjector.down(56);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.t.check("Free Look does nothing on Hypixel", !look.active() && this.mc.f_58088711.f_33865429 == 0, "view " + this.mc.f_58088711.f_33865429);
         KeyInjector.up(56);
         Servers.testHypixel = false;
         look.setEnabled(false);
         this.t.waitTicks(2);
      });
   }

   private int emitters() {
      try {
         Field f = C_16190149.class.getDeclaredField("particleEmitters");
         f.setAccessible(true);
         return ((List)f.get(this.mc.f_49464910)).size();
      } catch (ReflectiveOperationException var2) {
         return -1;
      }
   }

   private int emit(C_53395757 type) {
      int before = this.emitters();
      this.mc.f_49464910.m_71848545(this.mc.f_28396371, type);
      return this.emitters() - before;
   }

   private void particles() {
      HitParticles hit = Features.HIT_PARTICLES;
      C_42232651[] target = new C_42232651[1];
      this.step(
         () -> {
            int vanilla = this.emit(C_53395757.f_80134774);
            hit.critical.set(5.0);
            hit.enchanted.set(3.0);
            hit.setEnabled(true);
            int crit = this.emit(C_53395757.f_80134774);
            int magic = this.emit(C_53395757.f_15037322);
            int other = this.emit(C_53395757.f_36377144);
            this.t
               .check(
                  "Particles: 5x and 3x, other particles unchanged",
                  vanilla == 1 && crit == 5 && magic == 3 && other == 1,
                  vanilla + " / " + crit + " / " + magic + " / " + other
               );
            target[0] = new C_87105418(this.mc.f_26407825);
            int none = this.emitters();
            hit.attacked(this.mc, target[0]);
            none = this.emitters() - none;
            hit.always.set(true);
            int always = this.emitters();
            hit.attacked(this.mc, target[0]);
            always = this.emitters() - always;
            C_88708284 sharp = new C_88708284(C_97448347.f_77207181);
            sharp.m_46809080(C_24720596.f_73649798, 1);
            this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = sharp;
            int own = this.emitters();
            hit.attacked(this.mc, target[0]);
            own = this.emitters() - own;
            this.t.check("Particles: on every hit, but not twice with Sharpness", none == 0 && always == 3 && own == 0, none + " / " + always + " / " + own);
            this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = null;
            hit.setEnabled(false);
            this.mc.f_58088711.f_33865429 = 2;
            this.t.waitTicks(40);
         }
      );
      this.step(() -> {
         this.emit(C_53395757.f_80134774);
         this.t.waitTicks(2);
      });
      this.step(() -> this.t.shot("uitest-91-crit-1x.png"));
      this.step(() -> {
         hit.setEnabled(true);
         this.t.waitTicks(40);
      });
      this.step(() -> {
         this.emit(C_53395757.f_80134774);
         this.t.waitTicks(2);
      });
      this.step(() -> this.t.shot("uitest-91b-crit-5x.png"));
      this.step(() -> {
         hit.resetSettings();
         this.mc.f_58088711.f_33865429 = 0;
      });
   }

   private float playedVolume(String event) {
      C_70106630 sound = C_70106630.m_77889195(new C_22168528(event));
      return ((SoundManagerAccessor)((SoundHandlerAccessor)this.mc.m_08508000()).aetheris$manager())
         .aetheris$volume(sound, new C_13152511(new C_22168528("a"), 1.0, 1.0, false), C_28706180.f_07609830);
   }

   private void sounds() {
      Sounds sounds = Features.SOUNDS;
      this.step(
         () -> {
            sounds.setVolume("random.orb", 40);
            float off = this.playedVolume("random.orb");
            sounds.setEnabled(true);
            float on = this.playedVolume("random.orb");
            float other = this.playedVolume("random.levelup");
            sounds.setVolume("random.orb", 0);
            float muted = this.playedVolume("random.orb");
            sounds.setVolume("random.orb", 100);
            this.t
               .check(
                  "Sounds: only the chosen event changes, and only while on",
                  off == 1.0F && Math.abs(on - 0.4F) < 1.0E-6F && other == 1.0F && muted == 0.0F,
                  off + " / " + on + " / " + other + " / " + muted
               );
            AetherisScreen screen = new AetherisScreen(null);
            this.mc.m_52715402(screen);
            screen.openModule(sounds);
            this.t.waitMillis(300L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-92-sounds.png", 4));
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         Widgets.Widget search = m.findRow("Search sounds");
         this.t.clickUi(new int[]{search.x + 80, search.y + 17}, 0);

         for (char c : "orb".toCharArray()) {
            m.injectKey(c, 0);
         }

         boolean orb = m.findRow("Experience orb") != null;
         boolean rain = m.findRow("Rain") == null;
         this.t.check("Sounds page: the search leaves only what matches", orb && rain, orb + " / " + rain);
         Widgets.Widget row = m.findRow("Experience orb");
         Widgets.Slider slider = (Widgets.Slider)row;
         this.t.dragUi(slider.pointAt(1.0), slider.pointAt(0.5));
         int half = sounds.volume("random.orb");
         this.t.clickUi(new int[]{row.x + row.w - 57, row.y + row.height() / 2}, 0);
         int mute = sounds.volume("random.orb");
         this.t.clickUi(new int[]{row.x + row.w - 57, row.y + row.height() / 2}, 0);
         int back = sounds.volume("random.orb");
         this.t.check("Sounds page: drag, mute and unmute", half == 50 && mute == 0 && back == 50, half + " / " + mute + " / " + back);
         this.t.waitMillis(200L);
      });
      this.step(() -> this.t.shotAfter("uitest-92b-sounds-search.png", 4));
   }

   private void quickCommands() {
      QuickCommands quick = Features.QUICK_COMMANDS;
      List<String> sent = new ArrayList<>();
      this.step(() -> {
         quick.resetSettings();
         quick.setEnabled(true);
         AetherisScreen screen = new AetherisScreen(null);
         this.mc.m_52715402(screen);
         screen.openModule(quick);
         this.t.waitMillis(300L);
      });
      this.step(
         () -> {
            AetherisScreen m = this.t.menu();
            Widgets.Widget preset = m.findRow("Bed Wars Doubles");
            this.t.clickUi(new int[]{preset.x + preset.w - 40, preset.y + preset.height() / 2}, 0);
            m.injectKey('g', 34);
            boolean added = quick.commands().size() == 1
               && quick.commands().get(0).key.get() == 34
               && quick.commands().get(0).text.get().equals("/play bedwars_eight_two");
            this.t.check("Quick Commands page: a preset is added and takes the next key", added, quick.commands().size() + " lines");
            Widgets.Widget add = m.findRow("New command");
            this.t.clickUi(new int[]{add.x + add.w - 40, add.y + add.height() / 2}, 0);

            for (char c : "good luck".toCharArray()) {
               m.injectKey(c, 0);
            }

            m.injectKey('\r', 28);
            m.injectMouseDown(5, 5, 3);
            boolean typed = quick.commands().size() == 2 && quick.commands().get(1).text.get().equals("good luck") && quick.commands().get(1).key.get() == -97;
            this.t
               .check(
                  "Quick Commands page: a typed line, a side mouse button as its key",
                  typed,
                  quick.commands().size() == 2 ? quick.commands().get(1).text.get() + " on " + quick.commands().get(1).key.get() : "missing"
               );
            m.scrollToTop();
            this.t.waitMillis(200L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-93-quick-commands.png", 4));
      this.step(() -> {
         this.mc.m_52715402(null);
         quick.testSent = sent;
         this.t.waitTicks(5);
      });
      this.step(() -> {
         KeyInjector.down(34);
         this.t.waitTicks(15);
      });
      this.step(() -> {
         KeyInjector.up(34);
         KeyInjector.tap(34);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         int held = sent.size();
         this.t.check("Quick Commands: a held key sends one message, a second press within the pause none", held == 1, sent.toString());
         this.t.waitMillis(1100L);
      });
      this.step(() -> {
         KeyInjector.tap(34);
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.check("Quick Commands: the next press after the pause sends again", sent.size() == 2, sent.toString()));
   }

   private void stopwatch() {
      StopwatchHud watch = WorldModules.STOPWATCH;
      long[] at = new long[2];
      this.step(() -> {
         watch.resetSettings();
         watch.startKey.set(37);
         watch.resetKey.set(38);
         watch.setEnabled(true);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         KeyInjector.tap(37);
         at[0] = System.nanoTime();
         this.t.waitMillis(1500L);
      });
      this.step(() -> {
         KeyInjector.tap(37);
         at[0] = System.nanoTime() - at[0];
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            at[1] = watch.elapsedNanos();
            long off = Math.abs(at[1] - at[0]) / 1000000L;
            this.t
               .check(
                  "Stopwatch: starts and stops with its key",
                  !watch.isRunning() && off <= 60L,
                  at[1] / 1000000L + " ms counted, " + at[0] / 1000000L + " ms between the presses"
               );
            this.module("clock").apply(json("{\"enabled\":true,\"settings\":{\"zone\":\"WORLD\",\"dayNumber\":true}}"));
            this.t.shotAfter("uitest-94-stopwatch-day.png", 4);
         }
      );
      this.step(() -> {
         KeyInjector.tap(38);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Stopwatch: reset", watch.elapsedNanos() == 0L && !watch.isRunning(), "");
         watch.resetSettings();
         this.module("clock").resetSettings();
      });
   }

   private void overlay() {
      float[] was = new float[2];
      HudEditorScreen[] editor = new HudEditorScreen[1];
      JsonObject[] layout = new JsonObject[1];
      this.step(() -> {
         this.t.core.modules.overlay.reset();

         for (HudModule m : this.t.core.modules.getHudModules()) {
            m.setEnabled(false);
         }

         C_73166169 board = this.mc.f_26407825.m_63054104();
         C_30593188 objective = board.m_33408372("uitest", C_66561723.f_36934639);
         objective.m_54775007("Sidebar");

         for (int i = 1; i <= 8; i++) {
            board.m_82461954("Entry number " + i, objective).m_75787907(i);
         }

         board.m_17466462(1, objective);
         this.mc.f_28235293.m_80802341(null, null, 0, 100000, 0);
         this.mc.f_28235293.m_80802341(null, "Subtitle", -1, -1, -1);
         this.mc.f_28235293.m_80802341("Title", null, -1, -1, -1);
         this.mc.f_28235293.m_62518566("Action bar text", false);

         for (int i = 1; i <= 6; i++) {
            this.mc.f_28235293.m_20387035().m_01836522(new C_69136080("Chat message " + i));
         }

         this.t.shotAfter("uitest-95-overlay-vanilla.png", 3);
      });
      this.step(() -> {
         editor[0] = new HudEditorScreen(null);
         this.mc.m_52715402(editor[0]);
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.shotAfter("uitest-95b-overlay-editor.png", 3));
      this.step(() -> {
         boolean still = Overlay.PARTS.stream().noneMatch(Overlay.Part::isMoved);
         this.t.check("HUD editor: opening it moves none of the game's parts", still, "");
         HudElement e = Overlay.SCOREBOARD.getElement();
         float sw = editor[0].getHudWidth();
         float sh = editor[0].getHudHeight();
         was[0] = e.left(sw);
         was[1] = e.top(sh);
         this.t.dragHud(editor[0], was[0] + 12.0F, was[1] + 12.0F, 40.0F, 60.0F);
         HudElement bar = Overlay.HOTBAR.getElement();
         this.t.dragHud(editor[0], bar.left(sw) + 60.0F, bar.top(sh) + 10.0F, bar.left(sw) + 60.0F, 100.0F);
         HudElement chat = Overlay.CHAT.getElement();
         this.t.dragHud(editor[0], chat.left(sw) + 30.0F, chat.top(sh) + 20.0F, sw - 60.0F, 60.0F);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         KeyInjector.down(29);
         this.t.waitTicks(2);
      });
      this.step(
         () -> {
            HudElement e = Overlay.HOTBAR.getElement();
            float sh = editor[0].getHudHeight();
            float moved = e.top(sh);
            editor[0].injectKey('\u0000', 44);
            boolean chatBack = !Overlay.CHAT.isMoved() && Overlay.HOTBAR.isMoved();
            editor[0].injectKey('\u0000', 44);
            boolean hotbarBack = !Overlay.HOTBAR.isMoved() && Overlay.SCOREBOARD.isMoved();
            editor[0].injectKey('\u0000', 21);
            editor[0].injectKey('\u0000', 21);
            this.t
               .check(
                  "HUD editor: Ctrl+Z takes the last two moves back, Ctrl+Y does them again",
                  chatBack && hotbarBack && Overlay.CHAT.isMoved() && Overlay.HOTBAR.isMoved() && Math.abs(e.top(sh) - moved) < 0.01F,
                  chatBack + " / " + hotbarBack + " / " + moved + " -> " + e.top(sh)
               );
            KeyInjector.up(29);
            this.t.waitTicks(2);
         }
      );
      this.step(
         () -> {
            float sw = editor[0].getHudWidth();
            HudElement e = Overlay.SCOREBOARD.getElement();
            this.t
               .check(
                  "HUD editor: the scoreboard, the hotbar and the chat can be dragged",
                  Overlay.SCOREBOARD.isMoved() && Overlay.HOTBAR.isMoved() && Overlay.CHAT.isMoved() && !Overlay.TITLE.isMoved() && e.left(sw) < sw / 3.0F,
                  was[0] + " -> " + e.left(sw)
               );
            e.setScale(1.5F);
            Overlay.SCOREBOARD.layoutChanged();
            Overlay.TITLE.getElement().setScale(0.5F);
            Overlay.TITLE.layoutChanged();
            this.t.shotAfter("uitest-95c-overlay-moved-editor.png", 3);
         }
      );
      this.step(() -> {
         layout[0] = this.t.core.modules.overlay.save();
         editor[0].openSettings(Overlay.SCOREBOARD);
         this.t.waitTicks(2);
      });
      this.step(() -> {
         this.t.core.modules.overlay.reset();
         this.mc.m_52715402(editor[0]);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("HUD editor: a layout reset from the menu stays reset in the editor", Overlay.PARTS.stream().noneMatch(Overlay.Part::isMoved), "");
         KeyInjector.down(29);
         this.t.waitTicks(2);
      });
      this.step(() -> {
         editor[0].injectKey('\u0000', 44);
         KeyInjector.up(29);
         this.t.check("HUD editor: Ctrl+Z does not bring places of the layout before it back", Overlay.PARTS.stream().noneMatch(Overlay.Part::isMoved), "");
         this.t.core.modules.overlay.load(layout[0]);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("HUD editor: a loaded layout is shown as it was saved", Overlay.LAYOUT.save().equals(layout[0]), "");
         this.mc.m_52715402(null);
         this.mc.f_28235293.m_62518566("Action bar text", false);
         this.t.shotAfter("uitest-95d-overlay-moved.png", 3);
      });
      this.step(() -> {
         JsonObject saved = this.t.core.config.snapshot().getAsJsonObject("overlay");
         boolean stored = saved.has("scoreboard") && saved.has("title") && !saved.has("actionbar");
         this.t.core.modules.overlay.reset();
         boolean reset = Overlay.PARTS.stream().noneMatch(Overlay.Part::isMoved);
         this.t.core.modules.overlay.load(saved);
         boolean back = Overlay.SCOREBOARD.isMoved() && Overlay.SCOREBOARD.getElement().getScale() == 1.5F;
         this.t.core.modules.overlay.reset();
         this.t.check("HUD editor: moved parts are saved, reset goes back to the game's place", stored && reset && back, saved.entrySet().size() + " stored");
         this.mc.f_28235293.m_62518566("Action bar text", false);
         this.t.shotAfter("uitest-95e-overlay-reset.png", 3);
      });
      this.step(() -> {
         this.mc.f_28235293.m_80802341(null, null, 0, 0, 0);
         this.mc.f_28235293.m_78505560();
         C_73166169 board = this.mc.f_26407825.m_63054104();
         board.m_03546530(board.m_51070338("uitest"));
         this.mc.f_28235293.m_20387035().m_41669221();
         this.t.waitTicks(3);
      });
   }

   private void say(String text) {
      this.mc.f_28235293.m_20387035().m_01836522(new C_69136080(text));
   }

   private void chat() {
      Chat chat = Features.CHAT;
      ChatView view = (ChatView)this.mc.f_28235293.m_20387035();
      String[] clip = new String[1];
      String end = "gives all of it " + ProcessHandle.current().pid();
      this.step(
         () -> {
            chat.resetSettings();
            this.t
               .check(
                  "Chat: your name counts as a whole word, from others only",
                  Chat.named("[VIP] Other: hi Me_1!", "Me_1") == Chat.Named.PLAYER
                     && Chat.named("[VIP] Me_1: hi", "Me_1") == Chat.Named.NO
                     && Chat.named("<Other> me_12", "Me_1") == Chat.Named.NO
                     && Chat.named("Me_1 was shot by Other", "me_1") == Chat.Named.GAME,
                  ""
               );
            chat.highlight.set(true);
            this.say("<Other> hello " + this.mc.m_69521290().m_46001946());
            this.say("<Other> hello everyone");
            this.say("<Other> a long message that needs more than one line in the chat, so it wraps at the width of the chat, and copying it " + end);
            this.mc.m_52715402(new C_63704535());
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         int f = new C_43718703(this.mc).m_51467571();
         ChatEntry long1 = view.aetheris$messageAt(20 * f, 32 * f);
         ChatEntry long2 = view.aetheris$messageAt(20 * f, 41 * f);
         ChatEntry none = view.aetheris$messageAt(20 * f, 20 * f);
         this.t.check("Chat: a wrapped message is copied whole", long1 != null && long1 == long2 && none == null && long1.text().endsWith(end), "");
         clip[0] = C_85740840.m_38845775();
         C_85740840.m_80874759("nothing copied");
         KeyInjector.mouseMove(20 * f, this.mc.f_74192110 - 42 * f);
         KeyInjector.rightClick();
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            String got = C_85740840.m_38845775();
            boolean copied = got.endsWith(end);
            C_85740840.m_80874759(clip[0] == null ? "" : clip[0]);
            this.t
               .check(
                  "Chat: a right click copies the message under the mouse",
                  copied,
                  "click "
                     + ChatTools.lastClick
                     + ", mouse "
                     + Mouse.getX()
                     + ","
                     + Mouse.getY()
                     + " of "
                     + this.mc.f_31800787
                     + "x"
                     + this.mc.f_74192110
                     + ", clipboard "
                     + got.length()
                     + " characters"
               );
            this.t.shotAfter("uitest-96-chat-highlight.png", 2);
         }
      );
      this.step(() -> {
         ChatTools.startSearch();

         for (char c : "Everyone".toCharArray()) {
            ChatTools.key(c, 0);
         }

         this.say("<Other> everyone again");
         this.say("<Other> not this one");
         int found = view.aetheris$filter("everyone");
         this.t.check("Chat: the search shows matching messages, new ones too", ChatTools.isSearching() && found == 2, found + " found");
         this.t.shotAfter("uitest-96b-chat-search.png", 3);
      });
      this.step(() -> {
         ChatTools.key('\u0000', 1);
         boolean stays = this.mc.f_70816363 instanceof C_63704535 && !ChatTools.isSearching();
         this.mc.m_52715402(null);
         chat.smooth.set(true);
         this.say("<Other> sliding");
         float slide = chat.slide();
         this.t.check("Chat: Esc ends the search first; a new line slides in", stays && slide > 0.3F && slide <= 1.0F, stays + " / " + slide);
         this.t.waitMillis(300L);
      });
      this.step(() -> {
         boolean settled = chat.slide() == 0.0F;
         chat.keep.set(true);
         boolean keeps = chat.keeps();
         chat.resetSettings();
         this.t.check("Chat: the line settles; keeping messages is off by default", settled && keeps && !chat.keeps(), "");
         this.mc.f_28235293.m_20387035().m_41669221();
      });

      for (String shown : new String[]{"Somebody with a longer name", "A"}) {
         this.step(() -> this.wrappedNick(shown));
         this.step(() -> this.t.shotAfter("uitest-96c-nick-wrapped-" + shown.length() + ".png", 3));
      }

      this.step(() -> {
         Features.NICK_HIDER.resetSettings();
         Features.NICK_HIDER.setEnabled(false);
         this.mc.f_28235293.m_20387035().m_41669221();
      });
   }

   private void wrappedNick(String shown) {
      String name = this.mc.m_69521290().m_46001946();
      Features.NICK_HIDER.nick.set(shown);
      Features.NICK_HIDER.setEnabled(true);
      String wrong = "";

      for (int i = 0; i < 60; i++) {
         this.mc.f_28235293.m_20387035().m_41669221();
         this.say("i".repeat(i) + " " + (name + " §c" + name + "§r, ").repeat(6));
         StringBuilder drawn = new StringBuilder();

         for (C_46155730 line : ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$drawn()) {
            String text = line.m_15183391().m_30058393().replaceAll("§.", "");
            drawn.insert(0, text);

            for (int k = 0; k + 4 <= name.length(); k++) {
               if (text.contains(name.substring(k, k + 4))) {
                  wrong = "a part of the name is drawn at " + i;
               }
            }
         }

         String want = "i".repeat(i) + " " + (shown + " " + shown + ", ").repeat(6);
         if (!drawn.toString().replace(" ", "").equals(want.replace(" ", ""))) {
            wrong = "text differs at " + i;
         }
      }

      this.t.check("Nick Hider: wrapped messages show \"" + shown + "\" whole and nothing of the name", wrong.isEmpty(), wrong);
   }

   private void hypixelLines() {
      this.say("§b[MVP§c+§b] Someone§f §6joined the lobby!");
      this.say("§b[MVP§c+§b] Someone§f: anyone for doubles?");
      this.say(" §b>§c>§a>§r §6[MVP§c++§6] Builder§f §6slid into the lobby! §a<§c<§b<");
      this.say("§2Guild > §eMember §ajoined.");
      this.say("§2Guild > §a[VIP] Member §e[non]§f: hi all");
      this.say("§9Party §8> §a[VIP] Mate§f: ready when you are");
      this.say("§dFrom §a[VIP] Mate§7: joined the lobby!");
      this.say("§aFriend > §r§aMate §eleft.");
      this.say("§b[MVP§c+§b] " + this.mc.m_69521290().m_46001946() + "§f §6joined the lobby!");
      this.say("§f§lWATCHDOG: checked");
   }

   private void clickTab(ChatTab tab) {
      int[] at = ChatTools.tabPoint(tab);
      KeyInjector.mouseMove(at[0], at[1]);
      KeyInjector.leftClick();
      this.t.waitTicks(3);
   }

   private void chatPortions() {
      Chat chat = Features.CHAT;
      this.step(
         () -> {
            float width = this.mc.f_58088711.f_32255308;
            float scale = this.mc.f_58088711.f_50023693;
            Servers.testHypixel = true;
            chat.resetSettings();
            chat.tabs.set(true);
            chat.preset(ChatSorter.Preset.LOBBY).set(true);
            this.mc.m_52715402(new C_63704535());
            List<C_51094326> chats = List.of(new C_51094326(this.mc), new C_51094326(this.mc));
            ChatView once = (ChatView)chats.get(0);
            ChatView portions = (ChatView)chats.get(1);
            Random random = new Random(189L);
            String text = "";
            String wrong = null;
            int waited = 0;
            int most = 0;

            for (int i = 0; i < 8000 && wrong == null; i++) {
               int what = random.nextInt(1000);
               int id = 1 + random.nextInt(60);
               float share = random.nextFloat();
               if (random.nextInt(6) > 0) {
                  text = switch (random.nextInt(4)) {
                     case 0 -> "§b[MVP§c+§b] Late§f §6joined the lobby!";
                     case 1 -> "§9Party §8> §aMate§f: message number " + i;
                     case 2 -> "<Other> a long message that needs more than one line in the chat, so it wraps, number " + i;
                     default -> "<Other> message number " + i;
                  };
               }

               for (C_51094326 c : chats) {
                  ChatView v = (ChatView)c;
                  if (what < 3) {
                     this.mc.f_58088711.f_32255308 = share;
                     this.mc.f_58088711.f_50023693 = 0.4F + id / 100.0F;
                     c.m_27568887();
                  } else if (what < 8) {
                     v.aetheris$show(ChatTab.values()[id % ChatTab.values().length]);
                  } else if (what < 13) {
                     v.aetheris$filter(id % 2 == 0 ? "" : "number 1");
                  } else if (what < 16) {
                     chat.stack.set(id % 2 == 0);
                  } else if (what < 40) {
                     c.m_82969905(id);
                  } else if (what < 60) {
                     c.m_43105399((int)(share * 400.0F) - 150);
                  } else if (what < 200) {
                     v.aetheris$layOutMore();
                  } else {
                     c.m_21304075(new C_69136080(text), what < 240 ? id : 0);
                  }
               }

               once.aetheris$layOutAll(false);
               waited += portions.aetheris$waiting() > 0 ? 1 : 0;
               most = Math.max(most, portions.aetheris$waiting());
               String differs = different(chats.get(0), chats.get(1), false);
               wrong = differs == null ? null : "step " + i + " (" + what + "): " + differs;
            }

            portions.aetheris$layOutAll(false);
            if (wrong == null) {
               wrong = different(chats.get(0), chats.get(1), true);
            }

            this.t
               .check(
                  "Chat: laid out in portions, every line is where it is when all are laid out at once",
                  wrong == null && waited > 1000,
                  (wrong == null ? "8,000 steps" : wrong) + ", messages waited in " + waited + " of them, " + most + " at most"
               );
            chat.resetSettings();

            for (ChatView v : List.of(once, portions)) {
               v.aetheris$filter("");
               v.aetheris$show(ChatTab.ALL);
            }

            once.aetheris$layOutAll(true);
            portions.aetheris$relayout();
            int wait = portions.aetheris$waiting();
            portions.aetheris$layOutAll(false);
            wrong = different(chats.get(0), chats.get(1), true);
            this.t
               .check(
                  "Chat: the end of a search gives the lines of vanilla's refresh",
                  wrong == null && wait > 1000,
                  (wrong == null ? once.aetheris$counts()[1] + " lines" : wrong) + ", " + wait + " messages waited"
               );
            this.mc.f_58088711.f_32255308 = width;
            this.mc.f_58088711.f_50023693 = scale;
            Servers.testHypixel = false;
            ChatTools.closed();
            this.mc.m_52715402(null);
         }
      );
   }

   private static String different(C_51094326 a, C_51094326 b, boolean all) {
      List<C_46155730> la = ((GuiNewChatAccessor)a).aetheris$drawn();
      List<C_46155730> lb = ((GuiNewChatAccessor)b).aetheris$drawn();
      int at = ((GuiNewChatAccessor)a).aetheris$scrollPos();
      if (at != ((GuiNewChatAccessor)b).aetheris$scrollPos()) {
         return "scrolled to " + at + " and " + ((GuiNewChatAccessor)b).aetheris$scrollPos();
      } else {
         int end = all ? la.size() : Math.min(la.size(), at + a.m_81289727());
         if (all ? lb.size() == end : lb.size() >= end) {
            for (int i = all ? 0 : at; i < end; i++) {
               String ta = la.get(i).m_15183391().m_42269114();
               String tb = lb.get(i).m_15183391().m_42269114();
               if (!ta.equals(tb) || la.get(i).m_36995598() != lb.get(i).m_36995598() || la.get(i).m_65631873() != lb.get(i).m_65631873()) {
                  return "line " + i + " is \"" + ta + "\" and \"" + tb + "\"";
               }
            }

            return null;
         } else {
            return end + " lines and " + lb.size();
         }
      }
   }

   private void chatTabs() {
      Chat chat = Features.CHAT;
      ChatView view = (ChatView)this.mc.f_28235293.m_20387035();
      int[] all = new int[2];
      this.step(() -> {
         Servers.testHypixel = true;
         this.mc.f_28235293.m_20387035().m_41669221();
         this.hypixelLines();
         this.mc.m_52715402(new C_63704535());
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            all[0] = view.aetheris$counts()[0];
            all[1] = view.aetheris$counts()[1];
            this.t
               .check(
                  "Chat tabs: off by default, nothing sorted",
                  !chat.sorts() && all[0] == 10 && ChatTools.tabPoint(ChatTab.ALL) == null,
                  all[0] + " messages, " + all[1] + " lines"
               );
            this.t.shotAfter("uitest-96c-chat-unsorted.png", 3);
         }
      );
      this.step(() -> {
         chat.tabs.set(true);
         chat.preset(ChatSorter.Preset.LOBBY).set(true);
         chat.preset(ChatSorter.Preset.GUILD).set(true);
         chat.preset(ChatSorter.Preset.FRIENDS).set(true);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            int[] now = view.aetheris$counts();
            this.t
               .check(
                  "Chat filters: notices are left out, the private message and your own name stay",
                  now[0] == 10 && now[1] == all[1] - 4,
                  now[0] + " messages, " + now[1] + " lines"
               );
            this.t.shotAfter("uitest-96d-chat-filtered.png", 3);
         }
      );
      this.step(() -> this.clickTab(ChatTab.GUILD));
      this.step(
         () -> {
            this.t
               .check(
                  "Chat tabs: a click opens Guild, with guild chat and without the hidden notice",
                  view.aetheris$tab() == ChatTab.GUILD && view.aetheris$counts()[1] == 1,
                  view.aetheris$counts()[1] + " lines"
               );
            this.say("§9Party §8> §a[VIP] Mate§f: go");
            this.say("§b[MVP§c+§b] Late§f §6joined the lobby!");
            this.t
               .check(
                  "Chat tabs: a message for another tab marks it, a hidden one does not",
                  view.aetheris$counts()[1] == 1 && ChatTools.isUnread(ChatSorter.Kind.PARTY) && !ChatTools.isUnread(ChatSorter.Kind.GAME),
                  ""
               );
            this.t.shotAfter("uitest-96e-chat-guild.png", 3);
         }
      );
      this.step(() -> {
         KeyInjector.down(29);
         KeyInjector.tap(15);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Chat tabs: Ctrl+Tab goes to the next one",
                  view.aetheris$tab() == ChatTab.PRIVATE && view.aetheris$counts()[1] == 1,
                  view.aetheris$tab().label
               );
            KeyInjector.tap(15);
            this.t.waitTicks(3);
         }
      );
      this.step(
         () -> {
            KeyInjector.up(29);
            this.t
               .check(
                  "Chat tabs: Hidden shows what the filters leave out",
                  view.aetheris$tab() == ChatTab.HIDDEN && view.aetheris$counts()[1] == 5,
                  view.aetheris$counts()[1] + " lines"
               );
            this.t.shotAfter("uitest-96f-chat-hidden.png", 3);
         }
      );
      this.step(() -> {
         ChatTools.startSearch();

         for (char c : "joined".toCharArray()) {
            ChatTools.key(c, 0);
         }

         this.t.check("Chat filters: the search finds hidden messages, in every tab", ChatTools.matches() == 5, ChatTools.matches() + " found");
         this.t.shotAfter("uitest-96g-chat-search-hidden.png", 3);
      });
      this.step(
         () -> {
            ChatTools.key('\u0000', 1);
            boolean back = view.aetheris$tab() == ChatTab.HIDDEN && view.aetheris$counts()[1] == 5;
            this.mc.m_52715402(null);
            this.t
               .check(
                  "Chat tabs: the tab is back after the search; the closed chat shows everything",
                  back && view.aetheris$tab() == ChatTab.ALL,
                  back + " / " + view.aetheris$tab().label
               );
            Servers.testHypixel = false;
            this.say("§b[MVP§c+§b] Elsewhere§f §6joined the lobby!");
            int shown = view.aetheris$counts()[1];
            chat.stack.set(true);
            chat.addFilter("spam words");
            this.t.waitTicks(3);
            this.t.check("Chat filters: presets work on Hypixel only", shown == view.aetheris$counts()[0] - 5, shown + " lines");
         }
      );
      this.step(
         () -> {
            int[] was = view.aetheris$counts();
            this.say("<Other> spam words");
            this.say("<Other> spam words");
            this.say("<Other> spam words " + this.mc.m_69521290().m_46001946());
            int[] now = view.aetheris$counts();
            this.t
               .check(
                  "Chat filters: your own words hide a message, repeats of it stack",
                  now[0] == was[0] + 2 && now[1] == was[1] + 1,
                  now[0] - was[0] + " kept, " + (now[1] - was[1]) + " shown"
               );
            AetherisScreen screen = new AetherisScreen(null);
            this.mc.m_52715402(screen);
            screen.openModule(chat);
            screen.scrollToEnd();
            this.t.waitMillis(300L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-96h-chat-filters-page.png", 4));
      this.step(
         () -> {
            AetherisScreen m = this.t.menu();
            Widgets.Widget add = m.findRow("New filter");
            this.t.clickUi(new int[]{add.x + add.w - 40, add.y + add.height() / 2}, 0);

            for (char c : "second one".toCharArray()) {
               m.injectKey(c, 0);
            }

            m.injectKey('\r', 28);
            JsonObject saved = new JsonObject();
            chat.save(saved);
            int typed = chat.filters().size();
            chat.resetSettings();
            boolean empty = chat.filters().isEmpty() && !chat.sorts();
            chat.apply(saved);
            this.t
               .check(
                  "Chat filters page: a filter is typed, saved, reset and loaded again",
                  typed == 2 && empty && chat.filters().size() == 2 && chat.filters().get(1).get().equals("second one") && chat.sorts(),
                  typed + " / " + empty + " / " + chat.filters().size()
               );
            m.scrollToTop();
            this.t.waitMillis(200L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-96i-chat-page.png", 4));
      this.step(
         () -> {
            chat.resetSettings();
            this.mc.f_28235293.m_20387035().m_41669221();
            Servers.testHypixel = true;
            chat.tabs.set(true);

            for (int i = 0; i < 8000; i++) {
               this.mc
                  .f_28235293
                  .m_20387035()
                  .m_01836522(new C_69136080((i % 4 == 0 ? "§9Party §8> §aMate§f: message number " : "§b[MVP§c+§b] Someone§f: a longer message number ") + i));
            }

            this.t.waitTicks(3);
         }
      );
      this.step(
         () -> {
            long[] at = new long[5];
            at[0] = System.nanoTime();
            view.aetheris$show(ChatTab.PARTY);
            at[1] = System.nanoTime();
            view.aetheris$show(ChatTab.ALL);
            at[2] = System.nanoTime();
            view.aetheris$show(ChatTab.PARTY);
            at[3] = System.nanoTime();
            view.aetheris$show(ChatTab.PRIVATE);
            at[4] = System.nanoTime();
            this.t
               .check(
                  "Chat tabs: quick in a history of 8,000 messages",
                  Math.max(at[1] - at[0], at[4] - at[3]) < 50000000L,
                  String.format(
                     "first time %.1f ms, back to All %.1f ms, again %.1f ms, a tab without messages %.1f ms",
                     (at[1] - at[0]) / 1000000.0,
                     (at[2] - at[1]) / 1000000.0,
                     (at[3] - at[2]) / 1000000.0,
                     (at[4] - at[3]) / 1000000.0
                  )
               );
            view.aetheris$show(ChatTab.ALL);
            Servers.testHypixel = false;
            chat.resetSettings();
            this.mc.f_28235293.m_20387035().m_41669221();
            this.mc.m_52715402(null);
         }
      );
   }

   private Module module(String id) {
      return this.t.core.modules.get(id);
   }

   private static JsonObject json(String text) {
      return new JsonParser().parse(text).getAsJsonObject();
   }

   private static String privately(String notice) {
      return "§dFrom §a[VIP] Mate§7: " + C_49122968.m_43649046(notice);
   }

   private void chatPresets() {
      Chat chat = Features.CHAT;
      ChatView view = (ChatView)this.mc.f_28235293.m_20387035();
      int[] was = new int[3];
      this.step(
         () -> {
            Servers.testHypixel = true;
            StringBuilder wrong = new StringBuilder();

            for (ChatSorter.Preset p : ChatSorter.Preset.values()) {
               chat.resetSettings();
               chat.preset(p).set(true);
               int before = view.aetheris$counts()[1];
               this.say(NOTICES[p.ordinal()]);
               int hidden = view.aetheris$counts()[1];
               this.say(privately(NOTICES[p.ordinal()]));
               if (hidden != before || view.aetheris$counts()[1] <= hidden) {
                  wrong.append(p).append(' ');
               }
            }

            this.t
               .check(
                  "Chat filters: each preset hides its notice, and never the same words in a private message",
                  wrong.isEmpty() && NOTICES.length == ChatSorter.Preset.values().length,
                  wrong.toString()
               );
            this.mc.f_28235293.m_20387035().m_41669221();
            chat.tabs.set(true);

            for (ChatSorter.Preset px : ChatSorter.Preset.values()) {
               chat.preset(px).set(true);
               this.say(NOTICES[px.ordinal()]);
               this.say(privately(NOTICES[px.ordinal()]));
            }

            this.say("§b[MVP§c+§b] Someone§f: anyone for doubles?");
            this.mc.m_52715402(new C_63704535());
            this.t.waitTicks(3);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-96j-chat-every-preset.png", 3));
      this.step(() -> this.clickTab(ChatTab.PRIVATE));
      this.step(() -> {
         this.say("§9Party §8> §a[VIP] Mate§f: go");
         this.t.shotAfter("uitest-96k-chat-private.png", 3);
      });
      this.step(() -> {
         was[0] = this.mc.f_31800787;
         was[1] = this.mc.f_74192110;
         was[2] = this.mc.f_58088711.f_16434998;
         this.mc.f_58088711.f_16434998 = 4;
         this.t.changeResolution(1280, 960);
         this.t.waitTicks(5);
      });
      this.step(() -> this.smallChat("uitest-96l-chat-scale4-1280x960.png"));
      this.step(() -> {
         this.t.changeResolution(640, 480);
         this.t.waitTicks(5);
      });
      this.step(() -> this.smallChat("uitest-96m-chat-scale4-640x480.png"));
      this.step(() -> {
         this.mc.f_58088711.f_16434998 = was[2];
         this.t.changeResolution(was[0], was[1]);
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "the window is back at its size", this.mc.f_31800787 == was[0] && this.mc.f_74192110 == was[1], this.mc.f_31800787 + "x" + this.mc.f_74192110
               );
            chat.resetSettings();
            Servers.testHypixel = false;
            this.mc.f_28235293.m_20387035().m_41669221();
            this.mc.m_52715402(null);
         }
      );
   }

   private void smallChat(String shot) {
      int[] last = ChatTools.tabPoint(ChatTab.HIDDEN);
      int factor = new C_43718703(this.mc).m_51467571();
      this.t
         .check(
            "Chat tabs: all of them fit at GUI scale " + factor + " in " + this.mc.f_31800787 + "x" + this.mc.f_74192110,
            last != null && last[0] + 40 * factor < this.mc.f_31800787,
            last == null ? "none" : "last at " + last[0]
         );
      this.t.shotAfter(shot, 3);
   }

   private void join(String address) {
      ServerSwitch.testAddress = address;
      Features.SERVER_SWITCH.forget();
      this.t.waitTicks(3);
   }

   private int chatLines() {
      return ((ChatView)this.mc.f_28235293.m_20387035()).aetheris$counts()[0];
   }

   private void pressRow(String label, int fromRight) {
      Widgets.Widget row = this.t.menu().findRow(label);
      this.t.clickUi(new int[]{row.x + row.w - fromRight, row.y + row.height() / 2}, 0);
   }

   private void pressItem(int i) {
      int[] at = this.t.menu().popoverPoint(i);
      if (at != null) {
         this.t.clickUi(at, 0);
      }
   }

   private void serverProfiles() {
      String own = "uitest modules own";
      int[] said = new int[1];
      SliderSetting padding = this.t.core.fpsCounter.padding;
      ServerProfiles ties = this.t.core.modules.serverProfiles;
      this.step(() -> {
         this.t.core.profiles.save("uitest modules own");
         padding.set(7.0);
         this.t.core.profiles.save("uitest modules");
         padding.set(2.0);
         said[0] = this.chatLines();
         this.join("play.example.net");
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Server profiles: nothing is loaded before a profile is tied",
                  padding.getInt() == 2 && ties.all().isEmpty() && this.chatLines() == said[0],
                  "padding " + padding.getInt()
               );
            ties.tie("example.net", "uitest modules");
            this.join("play.example.net");
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Server profiles: the profile is loaded on joining, announced in one line",
                  padding.getInt() == 7 && this.chatLines() == said[0] + 1 && !this.t.core.profiles.earlier().isEmpty(),
                  "padding " + padding.getInt() + ", " + (this.chatLines() - said[0]) + " lines"
               );
            this.t.shotAfter("uitest-99-profile-loaded.png", 3);
         }
      );
      this.step(() -> {
         padding.set(4.0);
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Server profiles: a change by hand stays while the connection does",
                  padding.getInt() == 4 && this.chatLines() == said[0] + 1,
                  "padding " + padding.getInt()
               );
            this.join("other.example.org");
         }
      );
      this.step(() -> {
         this.t.check("Server profiles: another server without a profile changes nothing", padding.getInt() == 4, "");
         this.join("example.net");
      });
      this.step(() -> {
         boolean loaded = padding.getInt() == 7;
         this.join("example.net");
         this.t.check("Server profiles: loaded again on the next join", loaded, "");
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Server profiles: a setup that is the profile's already is not announced",
                  this.chatLines() == said[0] + 2,
                  this.chatLines() - said[0] + " lines"
               );
            ties.tie("hypixel.net", "uitest modules own");
            ties.tie("127.0.0.1:25570", "Gone");
            AetherisScreen m = new AetherisScreen(null, AetherisScreen.Page.PROFILES);
            this.mc.m_52715402(m);
            this.t.waitMillis(300L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-99b-profiles-page.png", 4));
      this.step(() -> {
         this.t.menu().findRow("Every other server and world");
         this.t.waitMillis(200L);
      });
      this.step(() -> this.t.shotAfter("uitest-99c-profiles-servers.png", 4));
      this.step(() -> {
         this.pressRow("Every other server and world", 100);
         this.t.waitMillis(250L);
      });
      this.step(() -> this.t.shotAfter("uitest-99d-profiles-list.png", 3));
      this.step(() -> {
         int[] at = this.t.menu().popoverPoint(1);
         if (at != null) {
            this.t.clickUi(at, 0);
         }

         String tied = ties.get("*");
         this.t.check("Server profiles: a profile is chosen from the list", at != null && tied != null, tied);
         this.t.menu().findRow("Add a server");
         this.t.waitMillis(200L);
      });
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         this.pressRow("Add a server", 400);

         for (char c : "Test.Example.com:25565".toCharArray()) {
            m.injectKey(c, 0);
         }

         this.pressRow("Add a server", 100);
         this.t.waitMillis(200L);
      });
      this.step(() -> {
         this.pressItem(1);
         this.t.check("Server profiles: a typed address gets a profile", ties.get("test.example.com") != null, ties.all().toString());
         this.t.menu().findRow("test.example.com");
         this.t.waitMillis(200L);
      });
      this.step(
         () -> {
            this.pressRow("test.example.com", 27);
            this.t
               .check(
                  "Server profiles: the bin takes a server off the list",
                  !ties.all().containsKey("test.example.com") && ties.all().size() == 4,
                  ties.all().toString()
               );
            this.t.menu().findRow("example.net");
            this.t.waitMillis(200L);
         }
      );
      this.step(() -> {
         this.pressRow("example.net", 100);
         this.t.waitMillis(200L);
      });
      this.step(() -> {
         this.pressItem(0);
         this.t.waitMillis(200L);
      });
      this.step(() -> this.t.shotAfter("uitest-99d2-profiles-keep.png", 3));
      this.step(() -> {
         padding.set(3.0);
         this.join("example.net");
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Server profiles: keeping the setup wins over the profile for every other server",
                  padding.getInt() == 3 && "".equals(ties.get("example.net")) && ties.get("*") != null,
                  "padding " + padding.getInt() + ", " + ties.all()
               );
            AetherisScreen m = this.t.menu();
            Widgets.Widget back = m.findRow("“uitest modules” with changes");
            if (back != null) {
               this.t.clickUi(new int[]{back.x + back.w - 40, back.y + back.height() / 2}, 0);
            }

            this.t
               .check(
                  "Server profiles: the unsaved setup from before comes back",
                  back != null && padding.getInt() == 4 && m.findRow("Your own setup") != null,
                  "padding " + padding.getInt() + ", " + this.t.core.profiles.earlier().size() + " earlier setups"
               );
         }
      );
      this.step(() -> {
         this.t.core.profiles.load("uitest modules own");
         this.t.core.profiles.delete("uitest modules own");
         this.t.core.profiles.delete("uitest modules");
         ties.profileDeleted("uitest modules");
         boolean gone = !ties.all().containsValue("uitest modules");

         for (String key : List.copyOf(ties.all().keySet())) {
            ties.tie(key, null);
         }

         this.t.check("Server profiles: a deleted profile is loaded nowhere", gone && ties.all().isEmpty(), "");
         ServerSwitch.testAddress = null;
         this.mc.m_52715402(null);
      });
   }

   private void fieldOfView() {
      VideoSettings video = this.t.core.modules.video;
      this.step(
         () -> {
            C_57778754 player = this.mc.f_28396371;
            boolean dynamic = video.dynamicFov.get();
            boolean flying = player.f_77844715.f_86452611;
            video.dynamicFov.set(true);
            player.m_48388745(true);
            player.f_77844715.f_86452611 = true;
            double speed = player.m_62786131(C_82850287.f_78205111).m_00130811();
            Object pointed = this.mc.f_81460813;
            float vanilla = player.m_92598320();
            video.fovSprint.set(0.0);
            float noSprint = player.m_92598320();
            video.fovFlying.set(0.0);
            float none = player.m_92598320();
            video.fovSprint.set(50.0);
            float half = player.m_92598320();
            boolean same = speed == player.m_62786131(C_82850287.f_78205111).m_00130811() && pointed == this.mc.f_81460813;
            video.dynamicFov.set(false);
            float off = player.m_92598320();
            this.t
               .check(
                  "Field of view: sprinting and flying change it by their own share, and nothing else changes",
                  same
                     && Math.abs(vanilla - 1.265F) < 0.001F
                     && Math.abs(noSprint - 1.1F) < 0.001F
                     && Math.abs(none - 1.0F) < 0.001F
                     && Math.abs(half - 1.075F) < 0.001F
                     && off == 1.0F,
                  vanilla + " / " + noSprint + " / " + none + " / " + half
               );
            video.dynamicFov.set(dynamic);
            player.f_77844715.f_86452611 = flying;
            player.m_48388745(false);
            this.mc.m_52715402(new VideoSectionScreen(null, "Field of View", C_92207510.f_03048628));
         }
      );
      this.step(() -> this.t.shotAfter("uitest-99e-video-field-of-view.png", 4));
      boolean[] wasOn = new boolean[1];
      this.step(() -> {
         wasOn[0] = video.dynamicFov.get();
         video.dynamicFov.set(false);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            List<C_85125467> sliders = ((VideoSectionScreen)this.mc.f_70816363).aetheris$videoEntries();
            boolean dim = sliders.size() == 4;

            for (C_85125467 b : sliders) {
               dim &= !b.f_89460239 && !b.m_07260289(this.mc, b.f_99054304 + 20, b.f_24716782 + 10);
            }

            this.t
               .check(
                  "Field of view: without Dynamic FOV the sliders are dimmed and cannot be moved",
                  dim && video.fovSprint.getInt() == 50,
                  sliders.size() + " sliders, sprint " + video.fovSprint.getInt()
               );
            this.t.shotAfter("uitest-99e2-video-field-of-view-off.png", 4);
         }
      );
      this.step(() -> {
         video.dynamicFov.set(wasOn[0]);
         video.fovSprint.reset();
         video.fovFlying.reset();
         this.mc.m_52715402(null);
      });
   }

   void listed(int players, boolean there) {
      try {
         C_04635774 out = new C_04635774(Unpooled.buffer());
         out.m_33842999(there ? 0 : 4);
         out.m_33842999(players);

         for (int i = 0; i < players; i++) {
            out.m_68229041(new UUID(16384L, i + 1L));
            if (there) {
               out.m_67283893((i % 3 == 0 ? "Archer" : (i % 3 == 1 ? "Fighter" : "Builder")) + i);
               out.m_33842999(0);
               out.m_33842999(0);
               out.m_33842999(20 + i * 7);
               out.writeBoolean(false);
            }
         }

         C_70759607 packet = new C_70759607();
         packet.m_13296744(out);
         this.mc.f_28396371.f_92520382.m_67550445(packet);
      } catch (IOException var5) {
         throw new IllegalStateException(var5);
      }
   }

   private void resized(int width, int height) {
      this.t.changeResolution(width, height);
      Features.TAB_LIST.drew(100000, 100000);
      this.t.waitTicks(5);
   }

   private void fullList(String shot, boolean numbers) {
      C_43718703 size = new C_43718703(this.mc);
      float[] end = Features.TAB_LIST.end();
      String window = this.mc.f_31800787 + "x" + this.mc.f_74192110 + " at GUI scale " + size.m_51467571();
      this.t
         .check(
            "Tab list: 80 players at " + Features.TAB_LIST.size.getInt() + "% end on the screen (" + window + ")",
            end[0] <= size.m_39119333() && end[1] <= size.m_16103615(),
            "drawn at " + Features.TAB_LIST.drawnScale() + ", ends at " + end[0] + ", " + end[1] + " of " + size.m_39119333() + ", " + size.m_16103615()
         );
      this.t
         .check(
            "Tab list: 80 players at " + Features.TAB_LIST.size.getInt() + "% have " + (numbers ? "numbers" : "bars, numbers do not fit") + " (" + window + ")",
            Features.TAB_LIST.numbers() == numbers,
            ""
         );
      this.t.shotAfter(shot, 4);
   }

   private void tabList() {
      TabList list = Features.TAB_LIST;
      this.step(() -> {
         this.mc.m_52715402(null);
         this.listed(45, true);
         KeyInjector.down(15);
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.shotAfter("uitest-99f-tablist-vanilla.png", 4));
      this.step(
         () -> {
            list.setEnabled(true);
            this.t
               .check(
                  "Tab list: nothing of your own is marked by default",
                  list.ownRow() == -1 && list.heads() && list.drawnScale() == 1.0F,
                  "row " + list.ownRow()
               );
            list.highlightSelf.set(true);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.t.check("Tab list: your row is found where the server has it", list.ownRow() > 0, "row " + list.ownRow());
         this.t.shotAfter("uitest-99g-tablist-highlight.png", 4);
      });
      this.step(() -> {
         list.selfFirst.set(true);
         list.heads.set(false);
         list.size.set(75.0);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Tab list: your name first", list.ownRow() == 0, "row " + list.ownRow());
         this.t.shotAfter("uitest-99h-tablist-first-small.png", 4);
      });
      this.step(() -> {
         list.heads.set(true);
         list.size.set(130.0);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Tab list: a list with room has the chosen size", list.drawnScale() == 1.3F, "scale " + list.drawnScale());
         this.t.shotAfter("uitest-99i-tablist-large.png", 4);
      });
      int[] was = new int[3];
      this.step(() -> {
         was[0] = this.mc.f_31800787;
         was[1] = this.mc.f_74192110;
         was[2] = this.mc.f_58088711.f_16434998;
         this.listed(80, true);
         this.mc.f_28235293.m_27426891().m_10755339(new C_69136080("A server's header\nof two lines"));
         this.mc.f_28235293.m_27426891().m_89181476(new C_69136080("and its footer\nof\nfour\nlines"));
         list.size.set(150.0);
         this.mc.f_58088711.f_16434998 = 4;
         this.resized(1280, 960);
      });
      this.step(() -> this.fullList("uitest-99i2-tablist-80-scale4-1280x960.png", false));
      this.step(() -> {
         list.size.set(75.0);
         this.resized(1280, 960);
      });
      this.step(() -> this.fullList("uitest-99i5-tablist-80-scale4-75.png", true));
      this.step(() -> {
         list.size.set(150.0);
         this.resized(854, 480);
      });
      this.step(() -> this.fullList("uitest-99i3-tablist-80-854x480.png", true));
      this.step(() -> {
         list.size.set(100.0);
         this.resized(854, 480);
      });
      this.step(() -> this.fullList("uitest-99i4-tablist-80-vanilla-size-854x480.png", true));
      this.step(() -> {
         this.mc.f_58088711.f_16434998 = was[2];
         this.t.changeResolution(was[0], was[1]);
         this.mc.f_28235293.m_27426891().m_17236365();
         this.listed(80, false);
         this.t.waitTicks(5);
      });
      this.step(() -> {
         KeyInjector.up(15);
         list.resetSettings();
         list.setEnabled(false);
         this.t.waitTicks(2);
      });
   }

   private Setting<?> lookOf(HudModule m, String id) {
      return m.getSettings().stream().filter(s -> s.getId().equals(id)).findFirst().orElseThrow();
   }

   private void hudLook() {
      String own = "uitest modules own";
      SharedLook look = this.t.core.modules.look;
      HudModule[] shown = new HudModule[5];
      String[] before = new String[2];
      this.step(() -> {
         this.t.core.profiles.save("uitest modules own");
         String[] ids = new String[]{"fps", "coordinates", "clock", "keystrokes", "biome"};

         for (int i = 0; i < ids.length; i++) {
            shown[i] = (HudModule)this.t.core.modules.get(ids[i]);
            shown[i].setEnabled(true);
         }

         before[0] = this.lookOf(shown[1], "radius").toJson().toString();
         before[1] = this.lookOf(shown[2], "radius").toJson().toString();
         this.mc.m_52715402(null);
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.shotAfter("uitest-99j-look-before.png", 4));
      this.step(() -> {
         this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.HUD_LOOK));
         this.t.waitMillis(300L);
      });
      this.step(() -> this.t.shotAfter("uitest-99k-look-page.png", 4));
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         Widgets.Widget mark = m.findRow(shown[2].getName());
         this.t.clickUi(new int[]{mark.x + mark.w - 30, mark.y + mark.height() / 2}, 0);
         this.t.waitMillis(250L);
      });
      this.step(
         () -> {
            Widgets.Widget undo = this.t.menu().findRow("Undo");
            this.t
               .check(
                  "HUD look: Undo does not react while there is nothing to take back",
                  look.undoText() == null && !undo.mouseDown(undo.x + undo.w - 30, undo.y + undo.height() / 2, 0),
                  look.undoText()
               );
            this.t.shotAfter("uitest-99l-look-page-end.png", 4);
         }
      );
      this.step(
         () -> {
            this.t.menu().scrollToTop();

            for (Setting<?> s : look.controls()) {
               String var6 = s.getId();
               switch (var6) {
                  case "textColor":
                     ((ColorSetting)s).set(-6480);
                     break;
                  case "backgroundColor":
                     ((ColorSetting)s).set(-1340067776);
                     break;
                  case "radius":
                     ((SliderSetting)s).set(5.0);
                     break;
                  case "border":
                     ((BooleanSetting)s).set(true);
               }

               look.settle();
            }

            String all = this.lookOf(shown[0], "radius").toJson()
               + " "
               + this.lookOf(shown[1], "radius").toJson()
               + " "
               + this.lookOf(shown[3], "radius").toJson()
               + " "
               + this.lookOf(shown[4], "radius").toJson();
            this.t
               .check(
                  "HUD look: one change reaches every element, not the one with its own look",
                  all.equals("5.0 5.0 5.0 5.0") && shown[2].hasOwnLook() && this.lookOf(shown[2], "radius").toJson().toString().equals(before[1]),
                  all
               );
            this.t.waitMillis(200L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-99m-look-page-set.png", 4));
      this.step(() -> {
         this.mc.m_52715402(null);
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.shotAfter("uitest-99n-look-after.png", 4));
      this.step(() -> {
         this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.HUD_LOOK));
         KeyInjector.down(29);

         for (int i = 0; i < 4; i++) {
            KeyInjector.tap(44);
         }

         this.t.waitTicks(4);
      });
      this.step(
         () -> {
            KeyInjector.up(29);
            this.t
               .check(
                  "HUD look: Ctrl+Z takes all of it back",
                  look.undoText() == null && this.lookOf(shown[1], "radius").toJson().toString().equals(before[0]),
                  look.undoText()
               );
            this.t.menu().findRow("Copy from one element");
            this.t.waitMillis(200L);
         }
      );
      this.step(() -> {
         this.pressRow("Copy from one element", 40);
         this.t.waitMillis(250L);
      });
      this.step(() -> this.t.shotAfter("uitest-99o-look-copy.png", 3));
      this.step(() -> {
         int[] at = this.t.menu().popoverPoint(0);
         if (at != null) {
            this.t.clickUi(at, 0);
         }

         this.t.check("HUD look: the look of one element is given to all", at != null && look.undoText() != null, look.undoText());
         look.undo(false);
         this.mc.m_52715402(null);
         shown[2].setOwnLook(false);

         for (HudModule m : shown) {
            m.setEnabled(false);
         }

         try {
            this.t.core.profiles.load("uitest modules own");
         } finally {
            this.t.core.profiles.delete("uitest modules own");
         }
      });
   }

   private void saving() {
      QuickCommands quick = Features.QUICK_COMMANDS;
      this.step(
         () -> {
            Features.SOUNDS.setVolume("note.pling", 25);
            JsonObject modules = this.t.core.config.snapshot().getAsJsonObject("modules");
            boolean stored = modules.getAsJsonObject("sounds").getAsJsonObject("volumes").get("note.pling").getAsInt() == 25
               && modules.getAsJsonObject("quickcommands").getAsJsonArray("commands").size() == 2;
            this.t.core.profiles.save("uitest modules");
            Features.SOUNDS.resetSettings();
            quick.resetSettings();
            boolean empty = quick.commands().isEmpty() && Features.SOUNDS.volume("note.pling") == 100;
            this.t.core.profiles.load("uitest modules");
            boolean back = quick.commands().size() == 2
               && quick.commands().get(0).key.get() == 34
               && Features.SOUNDS.volume("note.pling") == 25
               && Features.SOUNDS.isEnabled();
            this.t.core.profiles.delete("uitest modules");
            this.t.check("Sounds and Quick Commands: saved, reset and loaded from a profile", stored && empty && back, stored + " / " + empty + " / " + back);
            Features.SOUNDS.resetSettings();
            quick.resetSettings();
            quick.testSent = null;
            this.mc.m_52715402(null);
         }
      );
      this.step(
         () -> {
            AetherisScreen m = new AetherisScreen(null);
            this.mc.m_52715402(m);
            String missing = "";

            for (String[] q : new String[][]{
               {"f5", "Perspective"},
               {"macro", "Quick Commands"},
               {"volume", "Sounds"},
               {"sharpness", "Particles"},
               {"timer", "Stopwatch"},
               {"scroll", "Tooltips"},
               {"old anim", "1.7 Animations"}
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

            this.t.check("Module search finds modules by what players call them", missing.isEmpty(), missing);
            this.mc.m_52715402(null);
         }
      );
   }

   private String overlaps() {
      float sw = AetherisClient.hud().resolution(this.mc).m_39119333();
      float sh = AetherisClient.hud().resolution(this.mc).m_16103615();
      StringBuilder out = new StringBuilder();
      List<HudModule> list = this.t.core.modules.getHudModules();

      for (int i = 0; i < list.size(); i++) {
         for (int j = i + 1; j < list.size(); j++) {
            HudElement a = list.get(i).getElement();
            HudElement b = list.get(j).getElement();
            if (list.get(i).isEnabled()
               && list.get(j).isEnabled()
               && a.left(sw) < b.left(sw) + b.scaledWidth()
               && b.left(sw) < a.left(sw) + a.scaledWidth()
               && a.top(sh) < b.top(sh) + b.scaledHeight()
               && b.top(sh) < a.top(sh) + a.scaledHeight()) {
               out.append(list.get(i).getName()).append(" on ").append(list.get(j).getName()).append("; ");
            }
         }
      }

      return out.toString();
   }

   private void placement() {
      float[] was = new float[2];
      this.step(
         () -> {
            for (HudModule m : this.t.core.modules.getHudModules()) {
               m.resetSettings();
               m.setEnabled(false);
            }

            for (String id : new String[]{
               "fps",
               "ping",
               "combo",
               "cps",
               "armor_hud",
               "potion_hud",
               "health_hud",
               "hunger_hud",
               "sessiontime",
               "memory",
               "clock",
               "itemcounter",
               "experience_hud",
               "stopwatch",
               "keystrokes",
               "togglesprint",
               "togglesneak",
               "inventory",
               "itempickups"
            }) {
               if (this.module(id) != null) {
                  this.module(id).setEnabled(true);
               }
            }

            this.t.waitTicks(4);
         }
      );
      this.step(() -> {
         this.mc.m_52715402(new HudEditorScreen(null));
         this.t.waitTicks(2);
      });
      this.step(() -> {
         String hits = this.overlaps();
         this.t.check("HUD: elements switched on for the first time do not lie on each other", hits.isEmpty(), hits);
         this.t.shotAfter("uitest-97-first-places.png", 3);
      });
      this.step(() -> {
         HudElement e = this.t.core.pingCounter.getElement();
         e.placeAt(4.0F, 4.0F, 400.0F, 300.0F);
         this.t.core.pingCounter.layoutChanged();
         was[0] = e.getOffsetX();
         was[1] = e.getOffsetY();
         this.t.core.pingCounter.setEnabled(false);
         this.t.core.pingCounter.setEnabled(true);
         this.t.waitTicks(4);
      });
      this.step(() -> {
         HudElement e = this.t.core.pingCounter.getElement();
         JsonObject old = json("{\"hud\":{\"anchor\":\"TOP_LEFT\",\"x\":0.01,\"y\":0.01,\"scale\":1.0}}");
         this.t.check("HUD: a place the player chose stays", e.getOffsetX() == was[0] && e.getOffsetY() == was[1], "");
         this.t.core.pingCounter.resetLayout();
         this.t.core.pingCounter.apply(old);
         this.t.check("HUD: a layout from an older version counts as chosen", this.t.core.pingCounter.isPlaced(), "");

         for (HudModule m : this.t.core.modules.getHudModules()) {
            m.resetSettings();
         }

         this.mc.m_52715402(null);
      });
   }

   private void descriptions() {
      Set<String> cut = new TreeSet<>();
      this.step(() -> Widgets.gatherShortened(cut));

      for (AetherisScreen.Page page : AetherisScreen.Page.values()) {
         this.step(() -> this.mc.m_52715402(new AetherisScreen(null, page)));
         this.step(() -> this.t.waitTicks(2));
      }

      for (Module m : this.t.core.modules.getModules()) {
         this.step(() -> {
            AetherisScreen screen = new AetherisScreen(null);
            this.mc.m_52715402(screen);
            screen.openModule(m);
         });
         this.step(() -> this.t.waitTicks(1));
      }

      this.step(() -> {
         Widgets.gatherShortened(null);
         this.mc.m_52715402(null);
         this.t.check("Menu: no description is cut", cut.isEmpty(), cut.size() + ": " + String.join(" / ", cut));
      });
   }

   private void menu() {
      int[] before = new int[2];

      for (Module m : new Module[]{Features.HIT_COLOR, Features.BLOCK_OVERLAY, Features.LOW_HEALTH}) {
         this.step(() -> {
            AetherisScreen screen = new AetherisScreen(null);
            this.mc.m_52715402(screen);
            screen.openModule(m);
         });
         this.step(() -> this.t.shotAfter("uitest-98-preview-" + m.getId() + ".png", 4));
      }

      this.step(
         () -> {
            AetherisScreen mx = new AetherisScreen(null);
            this.mc.m_52715402(mx);
            before[0] = mx.f_05230747;
            before[1] = mx.findRow("Waypoints").y;
            Widgets.ModuleCard card = (Widgets.ModuleCard)mx.findRow("Waypoints");
            this.t.clickUi(card.starPoint(), 0);
            mx.scrollToTop();
            Widgets.Widget first = mx.findRow("Waypoints");
            Widgets.Widget second = mx.findRow("1.7 Animations");
            this.t
               .check(
                  "Menu: a favorite comes first, the rest by name",
                  this.module("waypoints").isFavorite() && first != null && second != null && first.y <= second.y && first.x < second.x,
                  ""
               );
            this.t.waitMillis(300L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-98-favorites.png", 4));
      this.step(
         () -> {
            AetherisScreen mx = this.t.menu();
            this.t.clickUi(((Widgets.ModuleCard)mx.findRow("Waypoints")).starPoint(), 0);
            boolean off = !this.module("waypoints").isFavorite();
            this.t.core.modules.client.menuSize.set(ClientSettings.MenuSize.COMPACT);
            this.t
               .check(
                  "Menu: the compact size has more room at once",
                  off && this.t.menu().f_05230747 > before[0],
                  before[0] + " -> " + this.t.menu().f_05230747 + " units wide"
               );
            this.t.waitMillis(300L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-98b-menu-compact.png", 4));
      this.step(() -> this.t.core.modules.client.menuSize.set(ClientSettings.MenuSize.LARGE));
      this.step(() -> this.t.shotAfter("uitest-98c-menu-large.png", 4));
      this.step(() -> {
         this.t.core.modules.client.menuSize.reset();
         this.t.check("Menu: the normal size is what it was", this.t.menu().f_05230747 == before[0], this.t.menu().f_05230747 + " units wide");
         this.mc.m_52715402(null);
      });
   }

   void costStart() {
      this.step(() -> {
         this.mc.f_58088711.f_35709851 = 260;
         this.mc.f_58088711.f_70387569 = false;
         Display.setVSyncEnabled(false);
         this.t.waitMillis(20000L);
      });
   }

   void buildCost() {
      this.costStart();
      Tooltips tips = Features.TOOLTIPS;
      this.compare("nothing (the noise)", () -> {}, () -> {});
      this.compare("all six new modules on, nothing shown", () -> this.newModules(true), () -> this.newModules(false));
      this.compare("Stopwatch running, tenths", () -> {
         WorldModules.STOPWATCH.startKey.set(37);
         WorldModules.STOPWATCH.setEnabled(true);
         WorldModules.STOPWATCH.pressed(37);
      }, () -> WorldModules.STOPWATCH.setEnabled(false));
      this.compare("hotbar and chat moved", () -> {
         for (Overlay.Part p : List.of(Overlay.HOTBAR, Overlay.CHAT)) {
            p.update(null);
            p.getElement().placeAt(20.0F, 40.0F, 800.0F, 400.0F);
            p.setScale(1.2F);
            p.layoutChanged();
         }
      }, () -> {
         Overlay.HOTBAR.resetLayout();
         this.t.core.modules.overlay.reset();
      });
      this.compare("GUI Scale on, a larger hotbar", () -> Features.GUI_SCALE.setHotbarRatio(1.2), () -> Features.GUI_SCALE.resetHotbar());
      this.compare("Chat tabs and every filter on, chat closed", () -> {
         Servers.testHypixel = true;
         Features.CHAT.tabs.set(true);

         for (ChatSorter.Preset p : ChatSorter.Preset.values()) {
            Features.CHAT.preset(p).set(true);
         }
      }, () -> {
         Servers.testHypixel = false;
         Features.CHAT.resetSettings();
      });
      VideoSettings video = this.t.core.modules.video;
      this.compare("a profile tied to a server, field of view shares at 50%", () -> {
         this.t.core.modules.serverProfiles.tie("example.net", "uitest modules");

         for (SliderSetting share : List.of(video.fovSprint, video.fovSpeed, video.fovBow, video.fovFlying)) {
            share.set(50.0);
         }
      }, () -> {
         this.t.core.modules.serverProfiles.tie("example.net", null);

         for (SliderSetting share : List.of(video.fovSprint, video.fovSpeed, video.fovBow, video.fovFlying)) {
            share.reset();
         }
      });
      this.step(() -> {
         this.listed(45, true);
         KeyInjector.down(15);
         this.t.waitMillis(4000L);
      });
      this.compare("Tab list on screen, 46 players: your row first and marked, 75%", () -> {
         Features.TAB_LIST.pingNumbers.set(false);
         Features.TAB_LIST.highlightSelf.set(true);
         Features.TAB_LIST.selfFirst.set(true);
         Features.TAB_LIST.size.set(75.0);
         Features.TAB_LIST.setEnabled(true);
      }, () -> {
         Features.TAB_LIST.setEnabled(false);
         Features.TAB_LIST.resetSettings();
      });
      this.compare("Tab list on screen, 46 players: without heads", () -> {
         Features.TAB_LIST.pingNumbers.set(false);
         Features.TAB_LIST.heads.set(false);
         Features.TAB_LIST.setEnabled(true);
      }, () -> {
         Features.TAB_LIST.setEnabled(false);
         Features.TAB_LIST.resetSettings();
      });
      this.step(() -> {
         KeyInjector.up(15);
         this.listed(45, false);
      });
      this.step(() -> this.hoverHeldItem(withLore(70, 10)));
      this.step(() -> {
         this.cursorToHotbar();
         this.t.waitMillis(4000L);
      });
      this.compare("Tooltips, a 71 line tooltip on screen", () -> tips.setEnabled(true), () -> tips.setEnabled(false));
      this.step(() -> {
         this.mc.m_52715402(null);
         this.newModules(false);
      });
      this.searchEnd();
   }

   private void searchEnd() {
      ChatView view = (ChatView)this.mc.f_28235293.m_20387035();
      double[][] ms = new double[4][3];
      double[] typed = new double[2];
      int[] waiting = new int[2];
      boolean[] same = new boolean[]{true};
      this.step(
         () -> {
            Features.CHAT.resetSettings();
            this.mc.f_28235293.m_20387035().m_41669221();

            for (int ix = 0; ix < 16384; ix++) {
               this.say(
                  ix % 8 == 0
                     ? "<Somebody> a longer message that takes two lines in the chat at its normal width, number " + ix
                     : "<Somebody> message number " + ix
               );
            }

            this.mc.m_52715402(new C_63704535());
            this.t.waitMillis(8000L);
         }
      );

      for (int i = 0; i < 12; i++) {
         int round = i / 4;
         int arm = (i + round) % 4;
         this.step(() -> {
            if (arm < 3) {
               ChatTools.startSearch();

               for (char c : "number 1".toCharArray()) {
                  long start = System.nanoTime();
                  ChatTools.key(c, 0);
                  int kind = c == 'n' && round == 0 && typed[0] == 0.0 ? 0 : 1;
                  typed[kind] = Math.max(typed[kind], (System.nanoTime() - start) / 1000000.0);
               }
            }

            this.t.waitTicks(20);
         });
         this.step(() -> {
            this.t.longestFrame = 0L;
            if (arm == 0) {
               view.aetheris$layOutAll(true);
            } else if (arm < 3) {
               if (arm == 2) {
                  Features.CHAT.m_94505059(null);
               }

               ChatTools.key('\u0000', 1);
               waiting[0] = Math.max(waiting[0], view.aetheris$waiting());
            }

            this.t.waitMillis(5000L);
         });
         this.step(() -> {
            ms[arm][round] = this.t.longestFrame / 1000000.0;
            waiting[1] += view.aetheris$waiting();
            if (arm == 0) {
               List<String> lines = this.drawnText();
               ChatTools.key('\u0000', 1);
               view.aetheris$layOutAll(false);
               same[0] &= lines.size() == 16384 && lines.equals(this.drawnText());
            }

            this.t.waitTicks(5);
         });
      }

      this.step(
         () -> {
            StringBuilder text = new StringBuilder();
            String[] arms = new String[]{"all at once, as up to 0.4.47", "in portions", "in portions, every message cut again", "no search"};

            for (int a = 0; a < arms.length; a++) {
               Arrays.sort(ms[a]);
               text.append(String.format("%s%s %.1f ms (%.1f to %.1f)", a == 0 ? "" : ", ", arms[a], ms[a][1], ms[a][0], ms[a][2]));
            }

            this.t.check("Chat: a full history has the same 16,384 lines after a search", same[0], "");
            this.t
               .check(
                  "cost: longest frame in the 5 s after a search in 16,384 messages",
                  waiting[0] > 10000 && waiting[1] == 0,
                  text
                     + String.format("; first letter typed %.1f ms, others %.1f ms at most; ", typed[0], typed[1])
                     + waiting[0]
                     + " messages waited, "
                     + waiting[1]
                     + " after 5 s"
               );
            this.mc.f_28235293.m_20387035().m_41669221();
            ChatTools.closed();
            this.mc.m_52715402(null);
         }
      );
   }

   private List<String> drawnText() {
      List<String> out = new ArrayList<>();

      for (C_46155730 line : ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$drawn()) {
         out.add(line.m_15183391().m_42269114());
      }

      return out;
   }

   private void newModules(boolean on) {
      Features.TOOLTIPS.setEnabled(on);
      Features.PERSPECTIVE.setEnabled(on);
      Features.HIT_PARTICLES.setEnabled(on);
      Features.SOUNDS.setEnabled(on);
      Features.QUICK_COMMANDS.setEnabled(on);
   }

   void compare(String name, Runnable on, Runnable off) {
      double[][] micros = new double[2][8];
      int[] n = new int[2];
      long[] start = new long[2];

      for (int i = 0; i < 16; i++) {
         int arm = (i & 3) != 0 && (i & 3) != 3 ? 0 : 1;
         this.step(() -> {
            off.run();
            if (arm == 1) {
               on.run();
            }

            this.t.waitMillis(250L);
         });
         this.step(() -> {
            start[0] = System.nanoTime();
            start[1] = this.t.frameCounter;
            this.t.waitMillis(700L);
         });
         this.step(() -> micros[arm][n[arm]++] = (System.nanoTime() - start[0]) / 1000.0 / Math.max(1L, this.t.frameCounter - start[1]));
      }

      this.step(
         () -> {
            off.run();
            Arrays.sort(micros[0]);
            Arrays.sort(micros[1]);
            double a = median(micros[0]);
            double b = median(micros[1]);
            this.t
               .check(
                  "cost: " + name,
                  true,
                  String.format(
                     "off %.1f us (%.1f to %.1f), on %.1f us (%.1f to %.1f), %+.1f us", a, micros[0][0], micros[0][7], b, micros[1][0], micros[1][7], b - a
                  )
               );
         }
      );
   }

   private static double median(double[] sorted) {
      return (sorted[sorted.length / 2] + sorted[(sorted.length - 1) / 2]) / 2.0;
   }

   void buildTour() {
      for (int[] size : new int[][]{{1280, 720}, {1920, 1080}}) {
         String at = "tour-" + size[1] + "-";
         this.step(() -> {
            this.mc.m_52715402(null);
            this.t.changeResolution(size[0], size[1]);
            this.t.waitTicks(5);
         });
         this.step(() -> this.mc.m_52715402(new AetherisScreen(null)));
         this.step(() -> this.t.shotAfter(at + "00-modules.png", 4));

         for (AetherisScreen.Page p : AetherisScreen.Page.values()) {
            if (p != AetherisScreen.Page.MODULES) {
               this.step(() -> this.mc.m_52715402(new AetherisScreen(null, p)));
               this.step(() -> this.t.shotAfter(at + "01-" + p.name().toLowerCase(Locale.ROOT) + ".png", 4));
            }
         }

         for (Module m : this.t.core.modules.getModules()) {
            this.step(() -> {
               AetherisScreen screen = new AetherisScreen(null);
               this.mc.m_52715402(screen);
               screen.openModule(m);
            });
            this.step(() -> this.t.shotAfter(at + "m-" + m.getId() + ".png", 4));
            this.step(() -> {
               AetherisScreen s = this.t.menu();
               if (s != null && s.getContentHeight() > s.getViewportHeight() + 8) {
                  s.scrollToEnd();
                  this.t.shotAfter(at + "m-" + m.getId() + "-end.png", 4);
               }
            });
         }

         this.step(() -> {
            for (HudModule m : this.t.core.modules.getHudModules()) {
               m.setEnabled(true);
            }
         });

         for (int scale : new int[]{1, 2, 3, 0}) {
            this.step(() -> {
               this.mc.m_52715402(null);
               this.mc.f_58088711.f_16434998 = scale;
               this.t.waitTicks(3);
            });
            this.step(() -> this.mc.m_52715402(new HudEditorScreen(null)));
            this.step(() -> this.t.shotAfter(at + "editor-scale" + scale + ".png", 4));
            this.step(() -> this.mc.m_52715402(null));
            this.step(() -> this.t.shotAfter(at + "hud-scale" + scale + ".png", 4));
         }

         this.step(() -> {
            for (HudModule m : this.t.core.modules.getHudModules()) {
               m.resetSettings();
            }
         });
      }

      this.step(() -> this.t.changeResolution(1280, 720));
   }
}
