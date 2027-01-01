package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.Hitboxes;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.mc189.render.FarPlane;
import dev.aetheris.mc189.worldhud.TpsHud;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43788474;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_87105418;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class ReportedChecks extends PartChecks {
   private static final IntPredicate WHITE = c -> {
      int r = c >> 16 & 0xFF;
      int g = c >> 8 & 0xFF;
      int b = c & 0xFF;
      return Math.min(r, Math.min(g, b)) > 105 && Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < 40;
   };
   private static final double AWAY = 2.4;
   private C_42232651 made;
   private final double[][] places = new double[2][];
   private int[] sidebar;
   private boolean hidden;
   private float fov;
   private volatile int[] clock;
   private int limit;

   ReportedChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_11202516);
      this.step(() -> {
         this.hidden = this.mc.f_58088711.f_06955029;
         this.fov = this.mc.f_58088711.f_24379561;
         this.mc.f_58088711.f_24379561 = 70.0F;
      });
      this.t.withoutMobs();
      this.boxBeforeTheBody();
      this.droppedItems();
      this.boldAtTheEnd();
      this.search();
      this.clearGlass();
      this.corners();
      this.commandBlocks();
      this.tps();
      this.shop();
      this.t.mobsAgain();
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = this.hidden;
         this.mc.f_58088711.f_24379561 = this.fov;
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

   private void put(Function<C_64041439, C_42232651> make, double x, double z) {
      this.server(p -> {
         C_42232651 e = make.apply(p.f_94306729);
         e.m_70517412(p.f_78826675 + x, p.f_31030949, p.f_97691941 + z);
         p.f_94306729.m_09670988(e);
         this.made = e;
      });
   }

   private void commandBlocks() {
      int ticks = 100;
      C_32594356[] at = new C_32594356[1];
      this.step(() -> {
         this.limit = this.mc.f_58088711.f_35709851;
         this.mc.f_58088711.f_35709851 = 260;
         this.clock = null;
         this.server(p -> {
            at[0] = new C_32594356(p.f_78826675 + 5.0, p.f_31030949 + 1.0, p.f_97691941 + 5.0);
            C_64041439 world = p.f_94306729;
            run("scoreboard objectives add aeclock dummy");
            run("gamerule commandBlockOutput false");
            String[] commands = new String[]{"setblock ~ ~1 ~ stone", "setblock ~ ~-1 ~ redstone_block", "scoreboard players add runs aeclock 1"};
            C_32594356[] places = new C_32594356[]{at[0], at[0].m_64154259(2), at[0].m_61542932().m_15177183()};

            for (int i = 0; i < places.length; i++) {
               world.m_19433688(places[i], C_53524147.f_05029258.m_52891069());
               ((C_43788474)world.m_40611090(places[i])).m_60177881().m_58224133(commands[i]);
            }

            world.m_19433688(at[0].m_61542932(), C_53524147.f_50460163.m_52891069());
         });
         this.t.waitTicks(20);
      });
      int[] from = new int[2];
      long[] since = new long[1];
      this.step(() -> {
         this.clock = null;
         this.server(p -> {
            since[0] = System.nanoTime();
            this.clock = new int[]{this.mc.m_37046522().m_84943086(), runs(p)};
         });
         this.t.waitTicks(4);
      });
      this.step(() -> {
         System.arraycopy(this.clock, 0, from, 0, 2);
         this.clock = null;
         this.t.waitMillis(ticks * 50);
      });
      this.step(() -> {
         this.server(p -> {
            since[0] = System.nanoTime() - since[0];
            this.clock = new int[]{this.mc.m_37046522().m_84943086(), runs(p)};
            run("scoreboard objectives remove aeclock");

            for (int i = 2; i >= 0; i--) {
               p.f_94306729.m_31139476(at[0].m_64154259(i));
            }

            p.f_94306729.m_31139476(at[0].m_61542932().m_15177183());
         });
         this.t.waitTicks(4);
      });
      this.step(() -> {
         int passed = this.clock[0] - from[0];
         int runs = this.clock[1] - from[1];
         String is = runs + " runs in " + passed + " ticks, " + since[0] / 1000000L + " ms";
         this.t.check("Command blocks: a clock runs once in every tick", passed >= ticks && Math.abs(runs - passed) <= 1, is);
         this.t.check("Command blocks: 20 ticks a second", since[0] / 1000000.0 < passed * 50 * 1.05, is);
         this.mc.f_58088711.f_35709851 = this.limit;
      });
   }

   private static void run(String command) {
      MinecraftServer server = MinecraftServer.m_45643387();
      server.m_27636421().m_64252524(server, command);
   }

   private static int runs(C_49202226 p) {
      C_73166169 board = p.f_94306729.m_63054104();
      return board.m_82461954("runs", board.m_51070338("aeclock")).m_68168285();
   }

   private void boxBeforeTheBody() {
      Hitboxes boxes = Features.HITBOXES;
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = true;
         boxes.resetSettings();
         boxes.eyeLine.set(false);
         boxes.lookLine.set(false);
         boxes.width.set(3.0);
         boxes.color.set(-65281);
         boxes.perKind.set(false);
         boxes.setEnabled(true);
         this.put(world -> {
            C_87105418 pig = new C_87105418(world);
            pig.m_42239683(true);
            return pig;
         }, 2.4 * Math.sqrt(0.5), 2.4 * Math.sqrt(0.5));
         this.look(-45.0, Math.toDegrees(Math.atan2(this.mc.f_28396371.m_75246573() - 0.45, 2.4)));
         this.t.waitTicks(20);
      });
      this.shot("uitest-140-hitbox-before-the-body.png", image -> {
         int x = image.getWidth() / 2;
         int y = image.getHeight() / 2;
         int tall = image.getHeight() / 7;
         int rows = 0;

         for (int row = y; row < y + tall; row++) {
            boolean line = false;

            for (int i = x - 6; i <= x + 6; i++) {
               int c = image.getRGB(i, row);
               line |= (c >> 16 & 0xFF) > 90 && (c & 0xFF) > 90 && (c >> 8 & 0xFF) * 2 < Math.min(c >> 16 & 0xFF, c & 0xFF);
            }

            rows += line ? 1 : 0;
         }

         this.t.check("Hitboxes: the lines before the body are drawn over it", rows > tall * 0.95, rows + " of " + tall + " rows");
         this.server(p -> this.made.m_96197347());
         boxes.resetSettings();
         boxes.setEnabled(false);
         this.t.waitTicks(5);
      });
   }

   private C_06774341 dropped() {
      for (C_42232651 e : this.mc.f_26407825.f_97717459) {
         if (e instanceof C_06774341 item && e.m_22973163(this.mc.f_28396371) < 6.0F) {
            return item;
         }
      }

      return null;
   }

   private void drop(C_88708284 stack) {
      this.step(() -> {
         this.put(world -> {
            C_06774341 item = new C_06774341(world, 0.0, 0.0, 0.0, stack);
            item.f_24826402 = item.f_35148123 = item.f_21201587 = 0.0;
            item.m_86927822();
            item.m_53614114();
            return item;
         }, 0.0, 2.4);
         this.look(0.0, Math.toDegrees(Math.atan2(this.mc.f_28396371.m_75246573(), 2.4)));
         this.t.waitTicks(30);
      });
   }

   private void droppedItems() {
      this.step(() -> {
         this.server(p -> {
            for (C_42232651 e : new ArrayList<>(p.f_94306729.f_97717459)) {
               if (e instanceof C_06774341) {
                  e.m_96197347();
               }
            }
         });
         Features.ITEM_PHYSICS.resetSettings();
         Features.ITEM_PHYSICS.setEnabled(true);
      });
      this.drop(new C_88708284(C_97448347.f_82300519));

      for (int i = 0; i < 2; i++) {
         int at = i;
         this.step(() -> {
            C_06774341 item = this.dropped();
            if (item != null) {
               item.f_66400805 = at == 0 ? 0.0F : (float) Math.PI;
            }
         });
         this.shot("uitest-141-item-" + i + ".png", image -> this.places[at] = covered(image));
      }

      this.step(
         () -> {
            double[] a = this.places[0];
            double[] b = this.places[1];
            double apart = Math.hypot(a[0] - b[0], a[1] - b[1]);
            double wide = a[3] - a[2];
            this.t
               .check(
                  "Item Physics: an item lies in the middle of its hitbox",
                  a[6] > 200.0 && b[6] > 200.0 && apart < wide * 0.1,
                  String.format(Locale.ROOT, "turned half around it is %.1f pixels away, %.0f wide", apart, wide)
               );
            this.server(p -> this.made.m_96197347());
            this.t.waitTicks(5);
         }
      );
      this.drop(new C_88708284(C_53524147.f_78534141));
      this.step(() -> {
         C_06774341 item = this.dropped();
         if (item != null) {
            item.f_66400805 = 0.0F;
         }
      });
      this.shot(
         "uitest-141-item-block.png",
         image -> {
            double[] a = covered(image);
            double tall = this.below(image, 2.275, 0.0) - this.below(image, 2.525, 0.25);
            double sunk = this.below(image, 2.275, 0.0) - (a[5] + 1.0);
            this.t
               .check(
                  "Item Physics: a block stands on the ground",
                  a[6] > 200.0 && Math.abs(sunk) < tall * 0.12 && Math.abs(a[5] + 1.0 - a[4] - tall) < tall * 0.12,
                  String.format(Locale.ROOT, "%.0f pixels tall of %.0f, its lower edge %.1f too high", a[5] + 1.0 - a[4], tall, sunk)
               );
            this.server(p -> this.made.m_96197347());
            Features.ITEM_PHYSICS.setEnabled(false);
            this.t.waitTicks(5);
         }
      );
   }

   private double below(BufferedImage image, double away, double height) {
      double down = Math.atan2(this.mc.f_28396371.m_75246573() - height, away) - Math.toRadians(this.mc.f_28396371.f_03549461);
      return image.getHeight() / 2.0 * (1.0 + Math.tan(down) / Math.tan(Math.toRadians(35.0)));
   }

   private static double[] covered(BufferedImage image) {
      double sx = 0.0;
      double sy = 0.0;
      int n = 0;
      int left = Integer.MAX_VALUE;
      int right = -1;
      int top = Integer.MAX_VALUE;
      int bottom = -1;

      for (int y = image.getHeight() / 5; y < image.getHeight() * 4 / 5; y++) {
         for (int x = image.getWidth() / 3; x < image.getWidth() * 2 / 3; x++) {
            if (WHITE.test(image.getRGB(x, y))) {
               sx += x;
               sy += y;
               n++;
               left = Math.min(left, x);
               right = Math.max(right, x);
               top = Math.min(top, y);
               bottom = Math.max(bottom, y);
            }
         }
      }

      return new double[]{n == 0 ? 0.0 : sx / n, n == 0 ? 0.0 : sy / n, left, right, top, bottom, n};
   }

   private void boldAtTheEnd() {
      C_30593188[] shown = new C_30593188[1];
      C_30593188[] ours = new C_30593188[1];
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = false;
         this.look(0.0, -90.0);
         C_73166169 board = this.mc.f_26407825.m_63054104();
         shown[0] = board.m_63794212(1);
         ours[0] = board.m_33408372("uibold", C_66561723.f_36934639);
         ours[0].m_54775007("Bold");
         board.m_82461954("W §fWhite: §c§lX", ours[0]).m_75787907(1);
         board.m_17466462(1, ours[0]);
         Features.SCOREBOARD.resetSettings();
         Features.SCOREBOARD.hideNumbers.set(true);
         Features.SCOREBOARD.shadow.set(true);
         Features.SCOREBOARD.setEnabled(true);
         this.t.waitTicks(10);
      });
      this.shot("uitest-142-bold-at-the-end.png", image -> {
         this.sidebar = letters(image);
         C_73166169 board = this.mc.f_26407825.m_63054104();
         board.m_50820234("W §fWhite: §c§lX", ours[0]);
         board.m_82461954("§rW §fWhite: §c§lX", ours[0]).m_75787907(1);
         this.t.waitTicks(10);
      });
      this.shot(
         "uitest-142b-reset-before.png",
         image -> {
            int[] now = letters(image);
            int different = 0;
            int bright = 0;

            for (int i = 0; i < now.length; i++) {
               different += now[i] != this.sidebar[i] ? 1 : 0;
               bright += now[i];
            }

            this.t
               .check(
                  "Text shadow: bold letters at the end of a line do not change its beginning",
                  different == 0 && bright > 100,
                  different + " pixels of the letters different, " + bright + " in all"
               );
            C_73166169 board = this.mc.f_26407825.m_63054104();
            board.m_17466462(1, shown[0]);
            board.m_03546530(ours[0]);
            shown[0] = ours[0] = null;
            Features.SCOREBOARD.resetSettings();
            Features.SCOREBOARD.setEnabled(false);
         }
      );
   }

   private static int[] letters(BufferedImage image) {
      int w = image.getWidth() / 5;
      int h = image.getHeight() / 3;
      int[] out = new int[w * h];

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int c = image.getRGB(image.getWidth() - w + x, h + y);
            out[y * w + x] = (c & 16777215) == 16777215 ? 1 : 0;
         }
      }

      return out;
   }

   private void corners() {
      int chunks = this.mc.f_58088711.f_97289845;
      int[] at = new int[4];
      int[] red = new int[2];
      float[] far = new float[2];
      double[] was = new double[2];
      this.step(() -> {
         this.mc.f_58088711.f_06955029 = true;
         was[0] = this.mc.f_28396371.f_78826675;
         was[1] = this.mc.f_28396371.f_97691941;
         this.place(Math.floor(was[0] / 16.0) * 16.0 + 4.5, Math.floor(was[1] / 16.0) * 16.0 + 4.5);
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.mc.f_58088711.f_97289845 = 2;
         double[] me = new double[]{this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_97691941};

         for (int ix = 0; ix < 2; ix++) {
            at[ix] = ((int)Math.floor(me[ix]) >> 4) * 16 + 45;
         }

         at[2] = (int)this.mc.f_28396371.f_31030949 + 2;
         at[3] = at[2] + 30;
         this.column(at, C_53524147.f_50460163);
         this.look(Math.toDegrees(Math.atan2(me[0] - at[0] - 0.5, at[1] + 0.5 - me[1])), -10.0);
         this.t.waitTicks(80);
      });

      for (int i = 0; i < 2; i++) {
         int n = i;
         this.shot("uitest-145-corner-" + (n == 0 ? "fog" : "no-fog") + ".png", image -> {
            for (int y = 0; y < image.getHeight(); y++) {
               for (int x = 0; x < image.getWidth(); x++) {
                  int c = image.getRGB(x, y);
                  red[n] += (c >> 16 & 0xFF) > 2 * Math.max(c >> 8 & 0xFF, c & 0xFF) + 20 ? 1 : 0;
               }
            }

            far[n] = FarPlane.last;
            AetherisCore.get().modules.video.fog.set(n == 1);
            this.t.waitTicks(20);
         });
      }

      this.step(
         () -> {
            this.t
               .check(
                  "Fog off: the farthest corner of the loaded world is not cut off",
                  red[0] == 0 && red[1] > 200,
                  red[0] + " points with fog, " + red[1] + " without; the camera sees " + far[0] + " and " + far[1] + " blocks far"
               );
            this.column(at, C_53524147.f_11276734);
            this.mc.f_58088711.f_97289845 = chunks;
            this.place(was[0], was[1]);
            this.t.waitTicks(40);
         }
      );
   }

   private void place(double x, double z) {
      this.server(p -> p.m_66427024(x, p.f_31030949, z));
   }

   private void column(int[] at, C_81592558 block) {
      this.server(p -> {
         for (int y = at[2]; y <= at[3]; y++) {
            for (int i = 0; i < 4; i++) {
               p.f_94306729.m_19433688(new C_32594356(at[0] - (i & 1), y, at[1] - (i >> 1)), block.m_52891069());
            }
         }
      });
   }

   private void clearGlass() {
      C_15815210[] glass = new C_15815210[]{C_53524147.f_75048302.m_52891069(), C_53524147.f_21511884.m_28027445(14)};
      C_15815210[] was = new C_15815210[glass.length];
      C_32594356[] at = new C_32594356[glass.length];
      BufferedImage[] seen = new BufferedImage[3];
      String[] names = new String[]{"none", "game", "clear"};
      this.step(
         () -> {
            this.mc.f_58088711.f_06955029 = true;
            this.look(0.0, 0.0);

            for (int ix = 0; ix < glass.length; ix++) {
               at[ix] = new C_32594356(
                  this.mc.f_28396371.f_78826675 + (ix == 0 ? 1 : -1), this.mc.f_28396371.f_31030949 + 1.0, this.mc.f_28396371.f_97691941 + 3.0
               );
               was[ix] = this.mc.f_26407825.m_77852500(at[ix]);
            }

            this.t.waitTicks(20);
         }
      );

      for (int i = 0; i < names.length; i++) {
         int n = i;
         this.shot("uitest-144-glass-" + names[n] + ".png", image -> {
            seen[n] = image;
            if (n == 0) {
               this.server(p -> {
                  for (int k = 0; k < glass.length; k++) {
                     p.f_94306729.m_19433688(at[k], glass[k]);
                  }
               });
            } else if (n == 1) {
               Features.CLEAR_GLASS.resetSettings();
               Features.CLEAR_GLASS.setEnabled(true);
            }

            this.t.waitTicks(20);
         });
      }

      this.step(
         () -> {
            for (int k = 0; k < glass.length; k++) {
               int[] game = this.inside(seen[1], seen[0], at[k]);
               int[] clear = this.inside(seen[2], seen[0], at[k]);
               this.t
                  .check(
                     "Clear Glass: nothing is drawn inside the frame of " + glass[k].m_41958956().m_72526337(),
                     clear[1] > 1000 && clear[0] == 0 && game[0] > (k == 0 ? 20 : clear[1] / 2),
                     "pixels unlike the ones without glass: " + clear[0] + ", the game's glass " + game[0] + ", of " + clear[1]
                  );
            }

            Features.CLEAR_GLASS.setEnabled(false);
            this.t.waitTicks(20);
         }
      );
      this.shot("uitest-144-glass-again.png", image -> {
         int[] again = this.inside(image, seen[1], at[1]);
         this.t.check("Clear Glass: switched off the glass is the game's again", again[0] == 0, again[0] + " pixels different of " + again[1]);
         this.server(p -> {
            for (int k = 0; k < glass.length; k++) {
               p.f_94306729.m_19433688(at[k], was[k]);
            }
         });
         this.mc.f_58088711.f_06955029 = false;
         seen[0] = seen[1] = seen[2] = null;
         this.t.waitTicks(5);
      });
   }

   private int[] inside(BufferedImage a, BufferedImage b, C_32594356 at) {
      double scale = a.getHeight() / 2.0 / Math.tan(Math.toRadians(35.0)) / (at.m_23514936() - this.mc.f_28396371.f_97691941);
      double eye = this.mc.f_28396371.f_31030949 + this.mc.f_28396371.m_75246573();
      double left = a.getWidth() / 2.0 - (at.m_32364273() + 1 - this.mc.f_28396371.f_78826675) * scale;
      double top = a.getHeight() / 2.0 - (at.m_62825721() + 1 - eye) * scale;
      int different = 0;
      int all = 0;

      for (int y = (int)(top + scale * 0.35); y < top + scale * 0.65; y++) {
         for (int x = (int)(left + scale * 0.35); x < left + scale * 0.65; x++) {
            if (x >= 0 && y >= 0 && x < a.getWidth() && y < a.getHeight()) {
               all++;
               different += apart(a.getRGB(x, y), b.getRGB(x, y)) > 6 ? 1 : 0;
            }
         }
      }

      return new int[]{different, all};
   }

   private static int apart(int a, int b) {
      return Math.max(Math.abs((a >> 16 & 0xFF) - (b >> 16 & 0xFF)), Math.max(Math.abs((a >> 8 & 0xFF) - (b >> 8 & 0xFF)), Math.abs((a & 0xFF) - (b & 0xFF))));
   }

   private void tps() {
      TpsHud tps = (TpsHud)this.t.core.modules.get("tps");
      this.step(() -> {
         tps.setEnabled(true);
         this.t.waitTicks(100);
      });
      this.until("TPS: the integrated server's rate is shown", () -> tps.value() > 15.0 && tps.value() <= 20.0, () -> tps.value() + "");
      this.step(() -> this.t.shotAfter("uitest-145-tps.png", 3));
      this.step(() -> tps.setEnabled(false));
   }

   private void shop() {
      C_22967193 goods = new C_22967193("Quick Buy", true, 54);
      goods.m_33431716(19, new C_88708284(C_53524147.f_06064716, 16));
      this.step(() -> {
         this.server(p -> p.m_51816941(C_36868821.f_41548459));
         this.t.waitTicks(5);
      });
      String[] cases = new String[]{", module off", "", " on another server", " on another server, wanted there"};

      for (int n = 0; n < cases.length; n++) {
         boolean hypixel = n < 2;
         boolean on = n % 2 == 1;
         String where = cases[n];
         this.step(() -> {
            Servers.testHypixel = hypixel;
            Features.SHOP_CLICKS.resetSettings();
            Features.SHOP_CLICKS.others.set(!hypixel && on);
            Features.SHOP_CLICKS.setEnabled(on || !hypixel);
            this.server(p -> p.m_28772528(goods));
         });
         this.until(
            "Shop Clicks: the shop opens" + where,
            () -> this.mc.f_70816363 instanceof C_80147496 c && c.f_76651046.m_89372629(19).m_66326040(),
            () -> String.valueOf(this.mc.f_70816363)
         );
         this.step(() -> {
            GuiContainerAccessor at = (GuiContainerAccessor)this.mc.f_70816363;
            C_12356698 slot = ((C_80147496)this.mc.f_70816363).f_76651046.m_89372629(19);
            this.point(new int[]{at.aetheris$guiLeft() + slot.f_95205544 + 8, at.aetheris$guiTop() + slot.f_40293340 + 8});
            KeyInjector.leftClick();
            this.t.waitTicks(1);
         });
         this.step(
            () -> {
               C_88708284 held = this.mc.f_28396371.f_29439708.m_54140007();
               boolean there = ((C_80147496)this.mc.f_70816363).f_76651046.m_89372629(19).m_66326040();
               this.t
                  .check(
                     (on ? "Shop Clicks: nothing sticks to the cursor" : "Shop Clicks: the game's click takes the item") + where,
                     on ? held == null && there : held != null && !there,
                     held + ", in the shop " + there
                  );
               this.mc.f_28396371.m_13107648();
               this.server(p -> {
                  p.f_29439708.m_74385138(null);

                  for (int i = 0; i < 36; i++) {
                     p.f_29439708.m_33431716(i, null);
                  }

                  goods.m_33431716(19, new C_88708284(C_53524147.f_06064716, 16));
               });
               this.t.waitTicks(10);
            }
         );
      }

      this.step(() -> {
         Servers.testHypixel = false;
         Features.SHOP_CLICKS.resetSettings();
         Features.SHOP_CLICKS.setEnabled(false);
      });
   }

   private void search() {
      this.step(() -> {
         this.mc.m_52715402(new AetherisScreen(null));
         this.t.waitMillis(400L);
      });
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         write(m, "zoom");
         KeyInjector.holding(29, () -> m.injectKey('\u0001', 30));
         this.t.shotAfter("uitest-143-search-selected.png", 3);
      });
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         m.injectKey('\u0000', 211);
         this.t.check("Search: Ctrl+A and Delete empty it", m.searchText().isEmpty() && m.isSearchFocused(), m.searchText());
         write(m, "zoom");
         KeyInjector.holding(29, () -> m.injectKey('\u0001', 30));
         write(m, "fp");
         this.t.check("Search: typing replaces what is selected", m.searchText().equals("fp"), m.searchText());
         write(m, "sx y");
         m.injectKey('\u0000', 203);
         m.injectKey('\b', 14);
         this.t.check("Search: Backspace works at the caret", m.searchText().equals("fpsxy"), m.searchText());
         KeyInjector.holding(42, () -> m.injectKey('\u0000', 207));
         m.injectKey('\b', 14);
         KeyInjector.holding(42, () -> m.injectKey('\u0000', 203));
         m.injectKey('\u0000', 211);
         this.t.check("Search: Shift selects with End and Left", m.searchText().equals("fps"), m.searchText());
         this.t.waitFrames(3);
      });
      this.step(() -> {
         this.to(60);
         KeyInjector.leftButton(true);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.to(-6);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         KeyInjector.leftButton(false);
         this.t.shotAfter("uitest-143b-search-dragged.png", 3);
      });
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         m.injectKey('\u0000', 211);
         this.t.check("Search: dragging the mouse selects", m.searchText().isEmpty(), m.searchText());
         this.mc.m_52715402(null);
      });
   }

   private void to(int along) {
      AetherisScreen m = this.t.menu();
      int[] at = m.searchPoint(along);
      this.t.point(m.physXOfUi(at[0]), m.physFromTop(m.physYOfUi(at[1])));
   }

   private static void write(AetherisScreen m, String text) {
      for (char c : text.toCharArray()) {
         m.injectKey(c, 0);
      }
   }
}
