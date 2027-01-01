package dev.aetheris.mc189.uitest;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ClientSettings;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.BlockOverlay;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.VoidSound;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.ServersScreen;
import dev.aetheris.mc189.gui.Widgets;
import dev.aetheris.mc189.gui.WorldsScreen;
import dev.aetheris.module.HeldKeyModule;
import dev.aetheris.module.ToggleSprintModule;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_08489468;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_64676926;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_80955943;
import net.minecraft.unmapped.C_88528069;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class WishChecks extends PartChecks {
   private static final String NEWER = "aetheris-uitest-newer";
   private C_32594356 wall;
   private C_32594356 mined;
   private boolean focus;
   private int stone;

   WishChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_41548459);
      this.sneaking();
      this.keys();
      this.placing();
      this.outline();
      this.bar();
      this.menus();
      this.previews();
      this.falling();
      this.worlds();
      this.servers();
      this.restore();
   }

   private void servers() {
      this.step(() -> {
         this.mc.m_52715402(new ServersScreen(new C_95462098()));
         this.t.shotAfter("uitest-wish-servers.png", 10);
      });
      this.step(() -> this.mc.m_52715402(null));
   }

   private void sneaking() {
      ToggleSprintModule sprint = AetherisCore.get().toggleSprint;
      C_23708450 sneak = this.mc.f_58088711.f_89071996;
      this.step(() -> {
         sprint.resetSettings();
         sprint.setEnabled(true);
         C_23708450.m_57566831(sneak.m_31350030(), true);
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Toggle Sprint: the line says that the player sneaks",
                  this.mc.f_28396371.m_40164672() && sprint.lastDrawShowedText() && !sprint.isSprintToggled(),
                  "sneaking " + this.mc.f_28396371.m_40164672() + ", shown " + sprint.lastDrawShowedText()
               );
            this.t.shotAfter("uitest-wish-sneaking.png", 3);
         }
      );
      this.step(() -> {
         C_23708450.m_57566831(sneak.m_31350030(), false);
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Toggle Sprint: and nothing any more when the key is let go",
                  !this.mc.f_28396371.m_40164672() && !sprint.lastDrawShowedText(),
                  "sneaking " + this.mc.f_28396371.m_40164672() + ", shown " + sprint.lastDrawShowedText()
               );
            sprint.setSprintToggled(true);
            JsonObject state = new JsonObject();
            sprint.save(state);
            sprint.saveState(state);
            sprint.setSprintToggled(false);
            sprint.loadState(state);
            boolean last = sprint.isSprintToggled();
            sprint.atStart.set(HeldKeyModule.Start.OFF);
            sprint.loadState(state);
            this.t
               .check(
                  "Toggle Sprint: a new game starts as this one ended, or off when asked",
                  last && !sprint.isSprintToggled(),
                  last + ", " + sprint.isSprintToggled()
               );
            sprint.resetSettings();
         }
      );
   }

   private void keys() {
      HudModule keys = (HudModule)this.t.core.modules.get("keystrokes");
      C_23708450 forward = this.mc.f_58088711.f_15607202;
      int code = forward.m_31350030();
      int held = 375;
      double[] at = new double[3];
      this.step(() -> {
         at[0] = this.mc.f_28396371.f_78826675;
         at[1] = this.mc.f_28396371.f_31030949;
         at[2] = this.mc.f_28396371.f_97691941;
         this.focus = this.mc.f_92501186;
         this.mc.f_92501186 = true;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = -90.0F;
         keys.resetSettings();
         keys.setEnabled(true);
         this.<BooleanSetting>setting(keys, "background").set(false);
         keys.getElement().setScale(2.0F);
         forward.m_05281935(held);
         C_23708450.m_95396469();
         C_23708450.m_57566831(held, true);
         this.t.waitTicks(5);
      });

      for (boolean fill : new boolean[]{true, false}) {
         this.step(() -> {
            this.<BooleanSetting>setting(keys, "pressedFill").set(fill);
            C_43718703 window = AetherisClient.hud().resolution(this.mc);
            keys.getElement().placeAt(20.0F, 40.0F, window.m_39119333(), window.m_16103615());
            this.t.waitTicks(3);
         });
         this.step(() -> this.t.postShotNamed("uitest-wish-keys-" + (fill ? "filled" : "plain") + ".png"));
         this.step(
            () -> {
               BufferedImage image = this.t.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.t.deadline) {
                  float unit = image == null ? 1.0F : (float)image.getWidth() / AetherisClient.hud().resolution(this.mc).m_39119333();
                  int wide = Math.round(keys.getElement().scaledWidth());
                  int y = Math.round(43.0F * unit);
                  int key = image == null ? 0 : image.getRGB(Math.round((20.0F + wide * 0.37F) * unit), y);
                  int beside = image == null ? 0 : image.getRGB(Math.round((20.0F + wide * 0.15F) * unit), y);
                  int apart = Math.abs((key >> 16 & 0xFF) - (beside >> 16 & 0xFF))
                     + Math.abs((key >> 8 & 0xFF) - (beside >> 8 & 0xFF))
                     + Math.abs((key & 0xFF) - (beside & 0xFF));
                  this.t
                     .check(
                        "Keystrokes: a pressed key without Background has " + (fill ? "its own one" : "none when they are not filled"),
                        image != null && (fill ? apart > 60 : apart < 12),
                        String.format("%06x against %06x", key & 16777215, beside & 16777215)
                     );
               }
            }
         );
      }

      this.step(() -> {
         C_23708450.m_57566831(held, false);
         forward.m_05281935(code);
         C_23708450.m_95396469();
         this.mc.f_92501186 = this.focus;
         keys.setEnabled(false);
         this.server(p -> p.m_66427024(at[0], at[1], at[2]));
         this.t.waitTicks(10);
      });
   }

   private void bar() {
      HudModule health = (HudModule)this.t.core.modules.get("health_hud");
      this.step(() -> {
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = -90.0F;
         health.resetSettings();
         health.setEnabled(true);
         choose(health, "layout", "BAR");
         choose(health, "style", "SOLID");
         health.getElement().setScale(2.0F);
         this.t.waitTicks(3);
      });

      for (String motion : new String[]{"OFF", "SHINE", "PULSE"}) {
         Set<Integer> colors = new HashSet<>();
         int[] images = new int[1];
         this.step(() -> {
            choose(health, "motion", motion);
            C_43718703 window = AetherisClient.hud().resolution(this.mc);
            health.getElement().placeAt(20.0F, 60.0F, window.m_39119333(), window.m_16103615());
            this.t.waitTicks(3);
         });

         for (int i = 0; i < 6; i++) {
            String name = "uitest-wish-bar-" + motion.toLowerCase(Locale.ROOT) + (i == 0 ? "" : "-" + i) + ".png";
            this.step(() -> this.t.postShotNamed(name));
            this.step(() -> {
               BufferedImage image = this.t.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.t.deadline) {
                  if (image != null) {
                     images[0]++;
                     C_43718703 window = AetherisClient.hud().resolution(this.mc);
                     float unit = (float)image.getWidth() / window.m_39119333();
                     int y = Math.round((health.getElement().top(window.m_16103615()) + health.getElement().scaledHeight() / 2.0F) * unit);

                     for (int x = Math.round(32.0F * unit); x < 100.0F * unit; x++) {
                        colors.add(image.getRGB(x, y) & 16777215);
                     }
                  }

                  this.t.waitMillis(330L);
               }
            });
         }

         this.step(
            () -> this.t
               .check(
                  "Health: the bar " + (motion.equals("OFF") ? "stands still" : "moves with " + motion),
                  images[0] == 6 && (motion.equals("OFF") ? colors.size() == 1 : colors.size() > 3),
                  colors.size() + " colors in " + images[0] + " pictures"
               )
         );
      }

      this.step(() -> {
         health.resetSettings();
         health.setEnabled(false);
         this.t.waitTicks(2);
      });
   }

   private static void choose(Module m, String id, String value) {
      for (Setting<?> s : m.getSettings()) {
         if (s.getId().equals(id)) {
            s.load(new JsonPrimitive(value));
            return;
         }
      }

      throw new IllegalArgumentException(id);
   }

   private void falling() {
      VoidSound sound = Features.VOID_SOUND;
      Map<C_32594356, C_15815210> taken = new HashMap<>();
      double[] at = new double[3];
      int[] before = new int[1];
      this.step(() -> {
         sound.resetSettings();
         sound.volume.set(5.0);
         sound.setEnabled(true);
         this.mc.f_28396371.f_77844715.f_86452611 = false;
         this.mc.f_28396371.m_11118191();
         at[0] = Math.floor(this.mc.f_28396371.f_78826675) + 0.5;
         at[1] = this.mc.f_28396371.f_31030949;
         at[2] = Math.floor(this.mc.f_28396371.f_97691941) + 0.5;
         before[0] = sound.played();
         this.server(p -> p.f_70275341.m_40197477(at[0], at[1] + 14.0, at[2], 0.0F, 0.0F));
         this.t.waitTicks(50);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Void Sound: silent in a fall onto the ground",
                  sound.played() == before[0] && this.mc.f_28396371.f_47825615,
                  sound.played() - before[0] + " sounds, on the ground " + this.mc.f_28396371.f_47825615
               );
            this.server(p -> {
               for (C_32594356 b : C_32594356.m_81842564(new C_32594356(at[0] - 1.0, 0.0, at[2] - 1.0), new C_32594356(at[0] + 1.0, at[1] + 1.0, at[2] + 1.0))) {
                  taken.put(b, p.f_94306729.m_77852500(b));
                  p.f_94306729.m_38188749(b, C_53524147.f_11276734.m_52891069(), 2);
               }

               p.f_70275341.m_40197477(at[0], at[1] + 20.0, at[2], 0.0F, 0.0F);
            });
         }
      );
      this.until(
         "Void Sound: heard in a fall with nothing under it",
         () -> sound.played() == before[0] + 1,
         () -> sound.played() - before[0] + " sounds, fallen " + this.mc.f_28396371.f_80036488
      );
      this.step(() -> this.t.waitTicks(15));
      this.step(
         () -> {
            this.t
               .check("Void Sound: once in a fall", sound.played() == before[0] + 1, sound.played() - before[0] + " sounds, y " + this.mc.f_28396371.f_31030949);
            this.server(p -> {
               taken.forEach((b, state) -> p.f_94306729.m_38188749(b, state, 2));
               p.f_80036488 = 0.0F;
               p.f_70275341.m_40197477(at[0], at[1], at[2], 0.0F, 0.0F);
            });
            sound.resetSettings();
            sound.setEnabled(false);
            this.t.waitTicks(10);
         }
      );
   }

   private void previews() {
      int[] was = new int[2];
      this.step(() -> {
         this.t.core.modules.client.modulePreviews.reset();
         this.mc.m_52715402(new AetherisScreen(null));
         this.t.waitFrames(40);
      });
      this.step(() -> {
         AetherisScreen m = (AetherisScreen)this.mc.f_70816363;
         was[0] = m.findRow("Keystrokes").height();
         this.t.clickUi(m.previewsPoint(), 0);
         was[1] = m.findRow("Keystrokes").height();
         this.t.shotAfter("uitest-wish-previews.png", 30);
      });
      this.step(
         () -> {
            AetherisScreen m = (AetherisScreen)this.mc.f_70816363;
            Widgets.ModuleCard card = (Widgets.ModuleCard)m.findRow("Keystrokes");
            boolean on = card.module().isEnabled();
            this.t.clickUi(card.switchPoint(), 0);
            boolean changed = card.module().isEnabled() != on;
            card.module().setEnabled(on);
            this.t.clickUi(new int[]{card.switchPoint()[0], card.switchPoint()[1] - 70}, 0);
            boolean same = card.module().isEnabled() == on;
            boolean set = this.t.core.modules.client.modulePreviews.get();
            this.t
               .check(
                  "Module list: previews on the cards",
                  set && was[1] > was[0] && changed && same,
                  was[0] + " and " + was[1] + " high, switch " + changed + ", preview " + same + ", setting " + set
               );
            this.t.shotAfter("uitest-wish-previews-page.png", 30);
         }
      );
      this.step(() -> {
         HudModule address = (HudModule)this.t.core.modules.get("serveraddress");
         address.resetSettings();
         choose(address, "labelLook", "ICON");
         choose(address, "privacy", "FULL");
         address.getElement().setScale(3.0F);
         ((AetherisScreen)this.mc.f_70816363).openModule(address);
         this.t.shotAfter("uitest-wish-server-icon.png", 30);
      });
      this.step(() -> {
         this.mc.m_52715402(null);
         ((HudModule)this.t.core.modules.get("serveraddress")).resetSettings();
         this.t.core.modules.client.modulePreviews.reset();
      });
   }

   private void menus() {
      ClientSettings client = this.t.core.modules.client;
      this.step(
         () -> {
            client.chooseMenus.set(true);
            client.clientOptions.set(false);
            this.mc.m_52715402(new C_88528069(null, this.mc.f_58088711));
            Class<?> options = this.mc.f_70816363.getClass();
            this.mc.m_52715402(new C_80955943(null));
            Class<?> packs = this.mc.f_70816363.getClass();
            client.chooseMenus.set(false);
            this.mc.m_52715402(new C_88528069(null, this.mc.f_58088711));
            Class<?> again = this.mc.f_70816363.getClass();
            this.t
               .check(
                  "Client menus: one of them can be Minecraft's own",
                  options == C_88528069.class && packs != C_80955943.class && again != C_88528069.class,
                  options.getSimpleName() + ", " + packs.getSimpleName() + ", " + again.getSimpleName()
               );
            client.clientOptions.reset();
            client.chooseMenus.reset();
            this.mc.m_52715402(null);
         }
      );
   }

   private void outline() {
      BlockOverlay overlay = Features.BLOCK_OVERLAY;
      C_15815210[] was = new C_15815210[1];
      C_32594356[] at = new C_32594356[1];
      this.step(() -> {
         C_32594356 feet = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.m_41837471().f_80314167 + 0.01, this.mc.f_28396371.f_97691941);
         at[0] = feet.m_78204897(1, 0, 2);
         was[0] = this.mc.f_26407825.m_77852500(at[0]);
         this.server(p -> p.f_94306729.m_19433688(at[0], C_53524147.f_55862445.m_52891069()));
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = -27.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 32.0F;
         overlay.resetSettings();
         overlay.setEnabled(true);
         overlay.fill.set(false);
         overlay.width.set(4.0);
         overlay.outlineColor.set(-1);
         overlay.gradientSpeed.set(0.0);
         this.t.waitTicks(15);
      });

      for (boolean gradient : new boolean[]{false, true}) {
         this.step(() -> {
            overlay.gradient.set(gradient);
            this.t.waitTicks(3);
         });
         this.step(() -> this.t.postShotNamed("uitest-wish-outline-" + (gradient ? "rainbow" : "plain") + ".png"));
         this.step(
            () -> {
               BufferedImage image = this.t.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.t.deadline) {
                  int[] points = image == null ? new int[6] : strong(image);
                  int kinds = 0;

                  for (int n : points) {
                     kinds += n >= 30 ? 1 : 0;
                  }

                  this.t
                     .check(
                        "Block Overlay: the outline has " + (gradient ? "the colors of the rainbow" : "one color"),
                        image != null && (gradient ? kinds >= 4 : kinds == 0) && at[0].equals(this.mc.f_81460813.m_76126067()),
                        "points from red to magenta " + Arrays.toString(points)
                     );
               }
            }
         );
      }

      this.step(() -> {
         overlay.resetSettings();
         overlay.setEnabled(false);
         this.server(p -> p.f_94306729.m_19433688(at[0], was[0]));
         this.t.waitTicks(5);
      });
   }

   private static int[] strong(BufferedImage image) {
      int[] n = new int[6];
      float[] hsb = new float[3];

      for (int y = image.getHeight() / 3; y < image.getHeight() * 5 / 6; y++) {
         for (int x = image.getWidth() / 5; x < image.getWidth() * 4 / 5; x++) {
            int c = image.getRGB(x, y);
            Color.RGBtoHSB(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, hsb);
            if (hsb[1] > 0.55F && hsb[2] > 0.95F) {
               n[Math.min(5, (int)(hsb[0] * 6.0F))]++;
            }
         }
      }

      return n;
   }

   private boolean planks(C_32594356 at) {
      return this.mc.f_26407825.m_77852500(at).m_41958956() == C_53524147.f_63873065;
   }

   private void placing() {
      C_15815210[] was = new C_15815210[1];
      this.step(() -> {
         this.mc.m_52715402(null);
         Features.PLACE_WHILE_MINING.resetSettings();
         Features.PLACE_WHILE_MINING.setEnabled(false);
         C_32594356 feet = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.m_41837471().f_80314167 + 0.01, this.mc.f_28396371.f_97691941);
         this.wall = feet.m_78204897(0, 0, 3);
         was[0] = this.mc.f_26407825.m_77852500(this.wall);
         this.server(p -> {
            p.f_94306729.m_19433688(this.wall, C_53524147.f_17954586.m_52891069());
            p.f_29439708.m_33431716(0, new C_88708284(C_53524147.f_55862445, 32));
            p.m_66427024(feet.m_32364273() + 0.5, feet.m_62825721(), feet.m_23514936() + 0.5);
         });
         this.mc.f_28396371.f_29439708.f_13682807 = 0;
         this.focus = this.mc.f_92501186;
         this.t.waitTicks(20);
      });
      this.step(() -> {
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 25.0F;
         this.t.waitTicks(5);
      });
      this.step(() -> {
         this.stone = this.count();
         this.hold(true, false);
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.hold(true, true);
         this.t.waitTicks(12);
      });
      this.step(() -> {
         C_23708450.m_48437315(this.mc.f_58088711.f_49149367.m_31350030());
         this.t.waitTicks(6);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Place While Mining, off: the right button does nothing while a block is mined, as in the game",
                  this.stone == 32 && this.count() == 32 && this.mc.f_17639899.m_11505545(),
                  this.state()
               );
            Features.PLACE_WHILE_MINING.setEnabled(true);
            C_23708450.m_48437315(this.mc.f_58088711.f_16700522.m_31350030());
            this.t.waitTicks(12);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Place While Mining, on: a right button that was down before does not stop the mining",
                  this.count() == 32 && this.mc.f_17639899.m_11505545(),
                  this.state()
               );
            this.hold(true, false);
            C_23708450.m_48437315(this.mc.f_58088711.f_49149367.m_31350030());
            this.t.waitTicks(8);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Place While Mining, on: a click places one block, and the mining starts again",
                  this.count() == 31 && this.mc.f_17639899.m_11505545() && this.wall.m_78204897(0, 0, -1).equals(this.mc.f_81460813.m_76126067()),
                  this.state()
               );
            C_23708450.m_48437315(this.mc.f_58088711.f_49149367.m_31350030());
            this.t.waitTicks(8);
         }
      );
      this.step(() -> {
         this.t.check("Place While Mining, on: and once more", this.count() == 30 && this.mc.f_17639899.m_11505545(), this.state());
         this.server(p -> {
            for (C_32594356 at : C_32594356.m_81842564(this.wall.m_78204897(0, 0, -2), this.wall.m_78204897(0, 2, -1))) {
               p.f_94306729.m_31139476(at);
            }
         });
         this.t.waitTicks(5);
      });
      this.step(() -> {
         this.hold(true, true);
         C_23708450.m_48437315(this.mc.f_58088711.f_49149367.m_31350030());
         this.t.waitTicks(8);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Place While Mining, on: a button that stays down goes on placing, and the mining waits",
                  this.count() == 28 && !this.mc.f_17639899.m_11505545(),
                  this.state()
               );
            this.hold(true, false);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.t.check("Place While Mining, on: let go of it, and the mining starts again", this.mc.f_17639899.m_11505545(), this.state());
         this.hold(false, false);
         this.server(p -> {
            for (C_32594356 at : C_32594356.m_81842564(this.wall.m_78204897(0, 0, -2), this.wall.m_78204897(0, 2, 0))) {
               p.f_94306729.m_31139476(at);
            }

            p.f_29439708.m_33431716(0, new C_88708284(C_53524147.f_63873065, 32));
         });
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 36.0F;
         this.t.waitTicks(3);
      });
      this.step(() -> {
         C_23708450.m_48437315(this.mc.f_58088711.f_49149367.m_31350030());
         this.t.waitTicks(6);
      });
      this.step(() -> {
         this.mined = this.mc.f_81460813.m_76126067();
         this.t.check("Place While Mining, as reported: a block is placed by hand", this.planks(this.mined) && this.count() == 31, this.state());
         this.hold(true, false);
         C_23708450.m_48437315(this.mc.f_58088711.f_16700522.m_31350030());
         this.t.waitTicks(6);
      });
      this.step(() -> {
         this.t.check("Place While Mining, as reported: it is being mined", this.mc.f_17639899.m_11505545() && this.planks(this.mined), this.state());
         this.hold(true, true);
         C_23708450.m_48437315(this.mc.f_58088711.f_49149367.m_31350030());
         this.t.waitTicks(2);
      });
      this.step(() -> {
         this.hold(true, false);
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            C_32594356 front = this.mined.m_39481470(C_28786548.f_85894169);
            this.t
               .check(
                  "Place While Mining, as reported: the click places a block in front of it, which is mined now",
                  this.planks(this.mined)
                     && this.planks(front)
                     && this.count() == 30
                     && this.mc.f_17639899.m_11505545()
                     && front.equals(this.mc.f_81460813.m_76126067()),
                  this.state()
               );
            this.hold(false, false);
            Features.PLACE_WHILE_MINING.resetSettings();
            this.t.waitTicks(5);
         }
      );
      this.step(() -> {
         this.mc.f_92501186 = this.focus;
         this.server(p -> {
            for (C_32594356 at : C_32594356.m_81842564(this.wall.m_78204897(-1, -1, -2), this.wall.m_78204897(1, 2, 0))) {
               if (p.f_94306729.m_77852500(at).m_41958956() == C_53524147.f_55862445 || p.f_94306729.m_77852500(at).m_41958956() == C_53524147.f_63873065) {
                  p.f_94306729.m_31139476(at);
               }
            }

            p.f_94306729.m_19433688(this.wall, was[0]);
            p.f_29439708.m_33431716(0, null);
         });
         this.t.waitTicks(5);
      });
   }

   private void hold(boolean attack, boolean use) {
      this.mc.f_92501186 = true;
      C_23708450.m_57566831(this.mc.f_58088711.f_16700522.m_31350030(), attack);
      C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), use);
   }

   private int count() {
      C_88708284 held = this.mc.f_28396371.f_29439708.m_87969967(0);
      return held == null ? 0 : held.f_60602012;
   }

   private String state() {
      return this.count()
         + " stones, mining "
         + this.mc.f_17639899.m_11505545()
         + ", at "
         + (this.mc.f_81460813 == null ? null : this.mc.f_81460813.f_92820457 + " " + this.mc.f_81460813.m_76126067());
   }

   private void worlds() {
      BooleanSetting hide = AetherisCore.get().modules.client.hideNewerWorlds;
      WorldsScreen[] list = new WorldsScreen[1];
      this.step(() -> {
         hide.reset();
         this.newerWorld();
         this.mc.m_52715402(list[0] = new WorldsScreen(new C_95462098()));
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "World list: a world of a newer version is there, and the button that hides such worlds",
                  list[0].testWorld("aetheris-uitest-newer") != null && list[0].testHideNewer(false),
                  list[0].worldCount() + " worlds"
               );
            this.t.shotAfter("uitest-wish-worlds.png", 3);
         }
      );
      this.step(
         () -> {
            String asked = list[0].testPlay("aetheris-uitest-newer");
            String says = list[0].testDialog();
            this.t
               .check(
                  "World list: it is not opened without a question",
                  "World from a newer version".equals(asked) && says.contains("1.21.4") && this.mc.f_26407825 != null,
                  says
               );
            this.t.shotAfter("uitest-wish-newer.png", 10);
         }
      );
      this.step(
         () -> {
            list[0].testClose();
            list[0].testHideNewer(true);
            this.t
               .check(
                  "World list: hidden with one press, others stay",
                  list[0].testWorld("aetheris-uitest-newer") == null && list[0].worldCount() > 0 && hide.get(),
                  list[0].worldCount() + " worlds"
               );
            this.t.shotAfter("uitest-wish-hidden.png", 3);
         }
      );
      this.step(() -> {
         list[0].testHideNewer(true);
         this.t.check("World list: and shown again", list[0].testWorld("aetheris-uitest-newer") != null && !hide.get(), list[0].worldCount() + " worlds");
         this.mc.m_52715402(null);
         this.mc.m_98129977().m_45678673("aetheris-uitest-newer");
      });
   }

   private void newerWorld() throws IOException {
      C_08489468 files = this.mc.m_98129977().m_46878601("aetheris-uitest-newer", false);
      C_64676926 info = new C_64676926(new C_06007608(1L, C_36868821.f_11202516, false, false, C_61837504.f_74160535), "Newer world");
      info.m_03665861(19133);
      files.m_22438379(info);
      files.m_69780808();
      File level = new File(this.mc.f_25803373, "saves/aetheris-uitest-newer/level.dat");

      C_74087615 all;
      try (InputStream in = Files.newInputStream(level.toPath())) {
         all = C_08565163.m_38706312(in);
      }

      C_74087615 version = new C_74087615();
      version.m_91017064("Name", "1.21.4");
      all.m_81819352("Data").m_20318863("DataVersion", 4189);
      all.m_81819352("Data").m_21770494("Version", version);

      try (OutputStream out = Files.newOutputStream(level.toPath())) {
         C_08565163.m_39608025(all, out);
      }
   }
}
