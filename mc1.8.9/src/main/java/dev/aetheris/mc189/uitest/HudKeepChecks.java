package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.input.HotbarKeys;
import dev.aetheris.mc189.perf.gui.HudKeep;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_44722841;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_55476890;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_87105418;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93010634;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97866173;
import net.minecraft.unmapped.C_02398648.C_53553981;

final class HudKeepChecks {
   private static final String PACK = "aetheris-uitest-icons";
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private String languageBefore;
   private boolean unicodeBefore;
   private int scaleBefore;
   private int widthBefore;
   private int heightBefore;
   private int difficultyBefore;
   private List<C_53553981> packsBefore;
   private File pack;
   private C_44722841 horse;
   private float jumpPower;

   HudKeepChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      if (!HudKeep.ON) {
         this.t.steps.add(() -> this.t.check("Kept overlay: not used by this renderer", !HudKeep.keeps(), ""));
      } else {
         this.t.steps.add(() -> {
            this.mc.m_52715402(null);
            this.languageBefore = this.mc.f_58088711.f_30640995;
            this.unicodeBefore = this.mc.f_21497584.m_04045367();
            this.scaleBefore = this.mc.f_58088711.f_16434998;
            this.widthBefore = this.mc.f_31800787;
            this.heightBefore = this.mc.f_74192110;
            this.difficultyBefore = this.mc.f_26407825.m_94969461().m_51872024();
            this.mc.f_28396371.m_83442988("/difficulty 0");
            this.mc.f_28396371.m_83442988("/gamemode 0");
            this.t.waitTicks(20);
         });
         this.t.steps.add(() -> {
            this.fill();
            this.t.waitTicks(20);
         });
         this.compare("the game as it is", null);
         this.compare("another language", () -> this.language("ja_JP"));
         this.compare("the old language again", () -> this.language(this.languageBefore));
         this.compare("a resource pack with other icons", this::addPack);
         this.compare("the resource pack taken out", this::removePack);

         for (int scale = 1; scale <= 3; scale++) {
            int s = scale;
            this.compare("GUI scale " + s, () -> this.mc.f_58088711.f_16434998 = s);
         }

         this.compare("the old GUI scale again", () -> this.mc.f_58088711.f_16434998 = this.scaleBefore);
         this.compare("a smaller window", () -> this.t.changeResolution(1000, 640));
         this.compare("the old window size again", () -> this.t.changeResolution(this.widthBefore, this.heightBefore));
         this.compare("moved parts", () -> {
            Overlay.SCOREBOARD.getElement().setScale(1.5F);
            Overlay.SCOREBOARD.layoutChanged();
            Overlay.HOTBAR.getElement().setScale(0.8F);
            Overlay.HOTBAR.layoutChanged();
         });
         this.compare("the parts back in their places", () -> Overlay.PARTS.forEach(Overlay.Part::resetLayout));
         this.keys();
         this.inPlay();
         this.replaced();
         this.t.steps.add(() -> {
            C_73166169 board = this.mc.f_26407825.m_63054104();
            board.m_03546530(board.m_51070338("uikept"));
            C_93010634.f_91711528 = 0;
            this.mc.f_28235293.m_20387035().m_41669221();
            this.mc.f_28396371.m_83442988("/gamemode 1");
            this.mc.f_28396371.m_83442988("/difficulty " + this.difficultyBefore);
            this.t.waitTicks(20);
         });
      }
   }

   private void fill() {
      C_73166169 board = this.mc.f_26407825.m_63054104();
      C_30593188 objective = board.m_33408372("uikept", C_66561723.f_36934639);
      objective.m_54775007("Kept");

      for (int i = 1; i <= 8; i++) {
         board.m_82461954("Line " + i, objective).m_75787907(i);
      }

      board.m_17466462(1, objective);
      C_88708284 sword = new C_88708284(C_97448347.f_77207181);
      sword.m_46809080(C_24720596.f_73649798, 3);
      sword.m_88755881(300);
      this.mc.f_28396371.f_29439708.f_35249023[0] = sword;
      this.mc.f_28396371.f_29439708.f_35249023[1] = new C_88708284(C_97448347.f_75193511, 5);
      this.mc.f_28396371.f_29439708.f_13682807 = 0;
      this.mc.f_28396371.m_84641679(0.4F, 100, 12);
   }

   private void keys() {
      int one = 2;
      int[] slots = new int[]{3, 4, 0, 8, 1, 2, 7, 5, 6, 0};
      boolean[] focus = new boolean[1];
      this.t.steps.add(() -> {
         focus[0] = this.mc.f_92501186;
         this.mc.f_92501186 = true;
      });
      this.comparing("number keys and the wheel", slots.length, i -> {
         KeyInjector.tap(one + slots[i]);
         if (i % 3 == 2) {
            KeyInjector.wheel(-1);
         }
      }, () -> this.mc.f_28396371.f_29439708.f_13682807 == 0);
      int[] view = new int[1];
      float[] pitch = new float[1];
      C_88708284[] sword = new C_88708284[1];
      int[][] pixels = new int[4][];
      int[] size = new int[2];
      long[] seen = new long[2];
      this.t.withoutMobs();
      this.t.steps.add(() -> {
         view[0] = this.mc.f_58088711.f_33865429;
         pitch[0] = this.mc.f_28396371.f_03549461;
         sword[0] = this.mc.f_28396371.f_29439708.f_35249023[0];
         this.mc.f_58088711.f_33865429 = 1;
         this.mc.f_28396371.f_03549461 = 90.0F;
         this.mc.f_28396371.f_29439708.f_35249023[0] = new C_88708284(C_97448347.f_14704983);
         KeyInjector.tap(one);
         this.t.waitTicks(10);
      });
      this.capture(pixels, 0, size, () -> {});
      this.t.steps.add(() -> this.t.waitTicks(1));
      this.t.steps.add(() -> {
         HudKeep.compare(false);
         pixels[1] = null;
         ArcFrame.requestCapture();
         KeyInjector.tap(one + 4);
      });
      this.t.steps.add(() -> seen[0] = HotbarKeys.drawn);
      this.received(pixels, 1, size);
      this.t.steps.add(() -> seen[1] = HudKeep.compared()[0]);
      this.capture(pixels, 2, size, () -> {});
      this.capture(pixels, 3, size, () -> HudKeep.pair(false));
      this.t
         .steps
         .add(
            () -> {
               HudKeep.pair(true);
               this.mc.f_58088711.f_33865429 = view[0];
               this.mc.f_28396371.f_03549461 = pitch[0];
               this.mc.f_28396371.f_29439708.f_35249023[0] = sword[0];
               this.mc.f_92501186 = focus[0];
               if (HudKeep.keeps()) {
                  int next = this.different(pixels[1], pixels[3], size);
                  int later = this.different(pixels[2], pixels[3], size);
                  int moved = this.different(pixels[0], pixels[3], size);
                  this.t
                     .check(
                        "Kept overlay: a number key moves the hotbar's frame in the next frame",
                        seen[0] == 4L && seen[1] > 0L && next == 0 && later == 0 && moved > 0,
                        "frame at slot "
                           + (seen[0] + 1L)
                           + ", "
                           + seen[1]
                           + " copies drawn since; pixels of the hotbar different from the kept overlay off: next frame "
                           + next
                           + ", later "
                           + later
                           + "; before the key "
                           + moved
                     );
               }
            }
         );
      this.t.mobsAgain();
   }

   private void capture(int[][] pixels, int at, int[] size, UiTestController.Step before) {
      this.t.steps.add(() -> {
         before.run();
         this.t.waitFrames(2);
      });
      this.t.steps.add(ArcFrame::requestCapture);
      this.received(pixels, at, size);
   }

   private void received(int[][] pixels, int at, int[] size) {
      long[] until = new long[1];
      this.t.steps.add(() -> {
         until[0] = until[0] == 0L ? System.nanoTime() + 5000000000L : until[0];
         pixels[at] = ArcFrame.takeCapture(size);
         if (pixels[at] == null && System.nanoTime() < until[0]) {
            this.t.stepIndex--;
         }
      });
   }

   private int different(int[] a, int[] b, int[] size) {
      int scale = new C_43718703(this.mc).m_51467571();
      if (a != null && b != null && a.length == b.length && a.length == size[0] * size[1]) {
         int n = 0;

         for (int y = size[1] - 23 * scale; y < size[1]; y++) {
            for (int x = size[0] / 2 - 92 * scale; x < size[0] / 2 + 92 * scale; x++) {
               n += ((a[y * size[0] + x] ^ b[y * size[0] + x]) & 16777215) != 0 ? 1 : 0;
            }
         }

         return n;
      } else {
         return -1;
      }
   }

   private void inPlay() {
      C_88708284[][] inventory = new C_88708284[1][];
      this.t.steps.add(() -> this.server(p -> inventory[0] = (C_88708284[])p.f_29439708.f_35249023.clone()));
      String[] items = new String[]{
         "/give @p stone 3",
         "/give @p skull 1 1",
         "/give @p diamond_pickaxe 1 200 {ench:[{id:32,lvl:3}]}",
         "/give @p stone 2",
         "/summon Item ~ ~ ~ {Item:{id:\"minecraft:emerald_block\",Count:2b}}",
         "/give @p skull 1 2",
         "/give @p bow 1 10 {ench:[{id:48,lvl:2}]}",
         "/give @p chest 1"
      };
      this.comparing(
         "enchanted, block and skull items picked up",
         items.length,
         i -> this.mc.f_28396371.m_83442988(items[i]),
         () -> Arrays.stream(this.mc.f_28396371.f_29439708.f_35249023).limit(9L).filter(s -> s != null).count() >= 6L
      );
      String[] effects = new String[]{"7 1 0", "10 2 5", "22 20 0", "17 10 5", "7 1 0", "10 3 5", "19 2 0", "10 3 5"};
      float[] least = new float[]{20.0F};
      this.comparing("damage, regeneration, absorption, poison", effects.length, i -> {
         this.mc.f_28396371.m_83442988("/effect @p " + effects[i]);
         least[0] = Math.min(least[0], this.mc.f_28396371.m_09697920());
      }, () -> least[0] < 20.0F && this.mc.f_28396371.m_48190713());
      this.comparing("riding a horse and jumping", 8, i -> {
         if (i == 0) {
            this.jumpPower = 0.0F;
            this.server(p -> {
               this.horse = new C_44722841(p.f_94306729);
               this.horse.m_78853498(true);
               this.horse.m_95183032(true);
               this.horse.m_70517412(p.f_78826675, p.f_31030949, p.f_97691941);
               p.f_94306729.m_09670988(this.horse);
               p.m_41678293(this.horse);
            });
         }

         C_23708450.m_57566831(this.mc.f_58088711.f_94470987.m_31350030(), i == 3 || i == 4 || i == 6);
         this.jumpPower = Math.max(this.jumpPower, this.mc.f_28396371.m_84682328());
      }, () -> this.mc.f_28396371.m_82873565() && this.jumpPower > 0.0F);
      this.t.steps.add(() -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_94470987.m_31350030(), false);
         this.server(p -> {
            p.m_41678293(null);
            this.horse.m_96197347();
         });
         this.t.waitTicks(10);
      });
      int[] view = new int[1];
      this.comparing("third person with mobs coming into view", 8, i -> {
         if (i == 0) {
            view[0] = this.mc.f_58088711.f_33865429;
            this.server(p -> {
               for (int k = 0; k < 8; k++) {
                  C_87105418 pig = new C_87105418(p.f_94306729);
                  pig.m_19867908("Pig " + k);
                  pig.m_52786997(true);
                  double a = Math.toRadians(45 * k);
                  pig.m_70517412(p.f_78826675 + 4.0 * Math.cos(a), p.f_31030949, p.f_97691941 + 4.0 * Math.sin(a));
                  p.f_94306729.m_09670988(pig);
               }
            });
         }

         this.mc.f_58088711.f_33865429 = i < 4 ? 1 : 2;
         this.mc.f_28396371.f_80130373 += 45.0F;
      }, () -> this.mc.f_26407825.m_78152051().stream().filter(e -> e instanceof C_87105418).count() >= 8L);
      this.t.steps.add(() -> this.mc.f_58088711.f_33865429 = view[0]);
      boolean[] full = new boolean[1];
      this.comparing("fullscreen and back", 8, i -> {
         if (i == 1 || i == 5) {
            this.mc.m_87006267();
         }

         full[0] |= this.mc.m_57789599();
      }, () -> full[0] && !this.mc.m_57789599());
      this.t.steps.add(() -> {
         this.t.changeResolution(this.widthBefore, this.heightBefore);
         this.t.waitTicks(5);
      });
      this.comparing("a resource pack put in and taken out", 8, i -> {
         if (i == 1) {
            this.addPack();
         } else if (i == 5) {
            this.removePack();
         }
      }, () -> true);
      this.t.steps.add(() -> {
         this.mc.f_28396371.m_83442988("/kill @e[type=Pig]");
         this.mc.f_28396371.m_83442988("/effect @p clear");
         this.server(p -> {
            System.arraycopy(inventory[0], 0, p.f_29439708.f_35249023, 0, inventory[0].length);
            p.m_99247074(p.f_67740326);
         });
         this.t.waitTicks(10);
      });
   }

   private void comparing(String name, int rounds, HudKeepChecks.Changing change, BooleanSupplier happened) {
      this.t.steps.add(() -> {
         C_93010634.f_04281774 = "Boss";
         C_93010634.f_91711528 = 1000000;
         HudKeep.compare(true);
      });

      for (int i = 0; i < rounds; i++) {
         int round = i;
         this.t.steps.add(() -> {
            change.run(round);
            this.t.waitTicks(5);
         });
      }

      this.t
         .steps
         .add(
            () -> {
               boolean as = happened.getAsBoolean();
               long[] n = HudKeep.compared();
               String reasons = HudKeep.reasons();
               HudKeep.compare(false);
               String detail = n[0]
                  + " copies drawn, "
                  + n[1]
                  + " parts checked, "
                  + n[2]
                  + " differences; happened "
                  + as
                  + "; "
                  + this.mc.f_31800787
                  + "x"
                  + this.mc.f_74192110
                  + " "
                  + reasons;
               if (HudKeep.keeps()) {
                  this.t.check("Kept overlay while: " + name, as && n[0] >= 20L && n[1] >= 40L && n[2] == 0L, detail);
               } else {
                  this.t.check("Kept overlay: off on this GPU", n[0] == 0L, detail);
               }
            }
         );
   }

   private void server(Consumer<C_49202226> task) {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> task.accept(server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921())));
   }

   private void replaced() {
      C_23014920[] font = new C_23014920[1];
      this.swapped("font", () -> {
         font[0] = this.mc.f_21497584;
         C_23014920 other = new C_23014920(this.mc.f_58088711, new C_22168528("textures/font/ascii.png"), this.mc.m_65924382(), font[0].m_04045367()) {};
         other.m_94505059(this.mc.m_11332062());
         this.mc.f_21497584 = other;
      }, () -> this.mc.f_21497584 = font[0]);
      C_84615110[] items = new C_84615110[1];
      this.swapped("item drawing", () -> {
         Field field = itemRenderer();
         items[0] = (C_84615110)field.get(this.mc.f_28235293);
         C_84615110 other = new C_84615110(this.mc.m_65924382(), items[0].m_08567970().m_94634856()) {};
         other.m_94505059(this.mc.m_11332062());
         field.set(this.mc.f_28235293, other);
      }, () -> itemRenderer().set(this.mc.f_28235293, items[0]));
   }

   private static Field itemRenderer() {
      for (Field f : C_97866173.class.getDeclaredFields()) {
         if (f.getType() == C_84615110.class) {
            f.setAccessible(true);
            return f;
         }
      }

      throw new IllegalStateException("GuiIngame has no RenderItem");
   }

   private void swapped(String what, UiTestController.Step in, UiTestController.Step out) {
      boolean[] kept = new boolean[2];
      this.t.steps.add(() -> {
         kept[0] = HudKeep.keeps();
         in.run();
         this.t.waitTicks(3);
      });
      this.t.steps.add(() -> {
         kept[1] = HudKeep.keeps();
         out.run();
         this.t.waitTicks(3);
      });
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Kept overlay: off with a replaced " + what + ", on again with vanilla's",
                  !kept[1] && HudKeep.keeps() == kept[0],
                  kept[0] + ", " + kept[1] + ", " + HudKeep.keeps()
               )
         );
   }

   private void compare(String after, UiTestController.Step change) {
      this.t.steps.add(() -> {
         if (change != null) {
            change.run();
         }

         this.t.waitTicks(10);
      });
      this.t.steps.add(() -> {
         C_93010634.f_04281774 = "Boss";
         C_93010634.f_54671275 = 0.6F;
         C_93010634.f_91711528 = 1000000;
         this.mc.f_28235293.m_20387035().m_01836522(new C_69136080("Kept overlay: " + after));
         HudKeep.compare(true);
         this.t.waitTicks(25);
      });
      this.t
         .steps
         .add(
            () -> {
               long[] n = HudKeep.compared();
               String reasons = HudKeep.reasons();
               HudKeep.compare(false);
               String detail = n[0]
                  + " copies drawn, "
                  + n[1]
                  + " parts checked, "
                  + n[2]
                  + " differences; "
                  + new C_43718703(this.mc).m_51467571()
                  + "x, "
                  + this.mc.f_31800787
                  + "x"
                  + this.mc.f_74192110
                  + ", "
                  + this.mc.f_58088711.f_30640995
                  + " "
                  + reasons;
               if (HudKeep.keeps()) {
                  this.t.check("Kept overlay: " + after, n[0] >= 20L && n[1] >= 40L && n[2] == 0L, detail);
               } else {
                  this.t.check("Kept overlay: off on this GPU", n[0] == 0L, detail);
               }

               this.t.shotAfter("uitest-97-kept-" + after.replace(' ', '-') + ".png", 3);
            }
         );
   }

   private void language(String code) {
      C_55476890 language = null;

      for (Object o : this.mc.m_38958848().m_51348043()) {
         if (((C_55476890)o).m_88805198().equalsIgnoreCase(code)) {
            language = (C_55476890)o;
         }
      }

      if (language == null) {
         this.t.check("Kept overlay: language " + code + " is there", false, "");
      } else {
         this.mc.m_38958848().m_97419433(language);
         this.mc.f_58088711.f_30640995 = language.m_88805198();
         this.mc.m_16950819();
         this.mc.f_21497584.m_00844622(this.mc.m_38958848().m_91038460() || this.mc.f_58088711.f_57743530);
         this.mc.f_21497584.m_44969130(this.mc.m_38958848().m_41357353());
         if (code.equals(this.languageBefore)) {
            this.t.check("Kept overlay: the font is as before", this.mc.f_21497584.m_04045367() == this.unicodeBefore, "");
         }
      }
   }

   void addPack() throws Exception {
      this.pack = new File(this.mc.f_25803373, "resourcepacks/aetheris-uitest-icons");

      for (String name : new String[]{"textures/gui/icons.png", "textures/gui/widgets.png", "textures/font/ascii.png"}) {
         BufferedImage image;
         try (InputStream in = this.mc.m_11332062().m_47960211(new C_22168528(name)).m_96038928()) {
            image = ImageIO.read(in);
         }

         BufferedImage out = new BufferedImage(image.getWidth(), image.getHeight(), 2);

         for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
               int c = image.getRGB(x, y);
               out.setRGB(x, y, c & -16711936 | (c & 0xFF) << 16 | c >> 16 & 0xFF);
            }
         }

         File file = new File(this.pack, "assets/minecraft/" + name);
         file.getParentFile().mkdirs();
         ImageIO.write(out, "png", file);
      }

      Files.writeString(new File(this.pack, "pack.mcmeta").toPath(), "{\"pack\":{\"pack_format\":1,\"description\":\"Aetheris UI test icons\"}}");
      C_02398648 repo = this.mc.m_21067396();
      this.packsBefore = new ArrayList<>(repo.m_23972443());
      repo.m_62580839();
      List<C_53553981> with = new ArrayList<>(this.packsBefore);

      for (C_53553981 e : repo.m_08797075()) {
         if (e.m_46157105().equals("aetheris-uitest-icons")) {
            with.add(e);
         }
      }

      this.t.check("Kept overlay: the test pack is found", with.size() == this.packsBefore.size() + 1, "");
      repo.m_59621098(with);
      this.mc.m_16950819();
   }

   void removePack() {
      this.mc.m_21067396().m_59621098(this.packsBefore);
      this.mc.m_16950819();
      UiTestController.deleteTree(this.pack);
   }

   private interface Changing {
      void run(int var1) throws Exception;
   }
}
