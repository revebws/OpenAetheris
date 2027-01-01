package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.UserLogo;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.perf.font.LogoGlyph;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class UserLogoChecks extends PartChecks {
   private static final int ENTITY = -9300;
   private static final int LISTED = 12;
   private static final UUID LEFT = new UUID(1311768467463749632L, 1L);
   private static final UUID RIGHT = new UUID(2464689972070596608L, 2L);
   private final UserLogo logo = Features.USER_LOGO;
   private final C_54810664[] others = new C_54810664[2];
   private final Map<String, int[]> seen = new HashMap<>();

   UserLogoChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_11202516);
      this.step(
         () -> {
            this.logo.resetSettings();
            this.logo.setEnabled(true);
            this.logo.pretend(Set.of());
            Features.NAMETAGS.resetSettings();
            Features.NAMETAGS.setEnabled(false);
            this.mc.f_58088711.f_06955029 = false;
            this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
            this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = -10.0F;

            for (int i = 0; i < 2; i++) {
               this.others[i] = new C_54810664(this.mc.f_26407825, new GameProfile(i == 0 ? LEFT : RIGHT, i == 0 ? "LeftOne" : "RightOne"));
               this.others[i]
                  .m_03000503(
                     this.mc.f_28396371.f_78826675 + (i == 0 ? 1.2 : -1.2), this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941 + 4.0, 180.0F, 0.0F
                  );
               this.mc.f_26407825.m_34714727(-9300 - i, this.others[i]);
            }

            this.t.waitTicks(30);
         }
      );
      this.widths();
      this.picture("nobody");
      this.change("left", () -> this.logo.pretend(Set.of(LEFT)));
      this.change("both", () -> this.logo.pretend(Set.of(LEFT, RIGHT)));
      float[] fov = new float[]{0.0F};
      this.change("near", () -> {
         fov[0] = this.mc.f_58088711.f_24379561;
         this.mc.f_58088711.f_24379561 = 12.0F;
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = -20.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = -5.0F;
      });
      this.change("sneaking", () -> {
         this.mc.f_58088711.f_24379561 = fov[0];
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = -10.0F;
         this.others[0].m_22136189(true);
      });
      this.change("right", () -> {
         this.others[0].m_22136189(false);
         this.logo.pretend(Set.of(RIGHT));
      });
      this.change("tags-off", () -> this.logo.nametags.set(false));
      this.change("off", () -> {
         this.logo.nametags.set(true);
         this.logo.setEnabled(false);
      });
      this.change("own", () -> {
         this.logo.setEnabled(true);
         this.logo.pretend(Set.of());

         for (int i = 0; i < 2; i++) {
            this.mc.f_26407825.m_89704395(-9300 - i);
         }

         Features.NAMETAGS.setEnabled(true);
         this.mc.f_58088711.f_33865429 = 1;
      });
      this.step(() -> {
         this.judge("nobody uses the client", "nobody", false, false);
         this.judge("the left one does", "left", true, false);
         this.judge("both do", "both", true, true);
         int[] near = this.seen.getOrDefault("near", new int[2]);
         this.t.check("Aetheris Logo: large from close by", near[0] + near[1] > 2000, near[0] + ", " + near[1]);
         this.judge("only the right one does", "right", false, true);
         this.judge("not on name tags", "tags-off", false, false);
         this.judge("the module is off", "off", false, false);
         int[] own = this.seen.getOrDefault("own", new int[2]);
         this.t.check("Aetheris Logo: beside the own name, without asking anybody", own[0] + own[1] > 0, own[0] + ", " + own[1]);
         int[] sneaking = this.seen.getOrDefault("sneaking", new int[2]);
         this.t.check("Aetheris Logo: faint beside the name of somebody who sneaks", sneaking[0] == 0 && sneaking[1] > 0, sneaking[0] + ", " + sneaking[1]);
         this.mc.f_58088711.f_33865429 = 0;
         Features.NAMETAGS.setEnabled(false);
      });
      this.list();
      this.step(() -> {
         this.logo.pretend(null);
         AetherisScreen m = new AetherisScreen(null);
         this.mc.m_52715402(m);
         m.openModule(this.logo);
         this.t.waitMillis(400L);
      });
      this.step(() -> this.t.shotAfter("uitest-userlogo-settings.png", 3));
      this.restore();
   }

   private void widths() {
      this.until("Aetheris Logo: the picture is there", LogoGlyph::ready, () -> "it could not be loaded");
      this.step(() -> {
         int with = this.mc.f_21497584.m_09235706("\udffe§aName");
         int without = this.mc.f_21497584.m_09235706("§aName");
         this.t.check("Aetheris Logo: a name with it is wider by its room", with == without + 10, without + " to " + with);
      });
   }

   private void change(String name, Runnable what) {
      this.step(() -> {
         what.run();
         this.t.waitTicks(25);
      });
      this.picture(name);
   }

   private void picture(String name) {
      this.step(() -> this.t.postShotNamed("uitest-userlogo-" + name + ".png"));
      this.step(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null) {
            int[] n = new int[2];

            for (int y = 0; y < image.getHeight(); y++) {
               for (int x = 0; x < image.getWidth(); x++) {
                  int c = image.getRGB(x, y);
                  int r = c >> 16 & 0xFF;
                  int g = c >> 8 & 0xFF;
                  int blue = c & 0xFF;
                  if (blue > 150 && blue - r > 110 && g - r > 5 && g - r < 26) {
                     n[x * 2 / image.getWidth()]++;
                  }
               }
            }

            this.seen.put(name, n);
         }
      });
   }

   private void judge(String what, String picture, boolean left, boolean right) {
      int[] n = this.seen.getOrDefault(picture, new int[]{-1, -1});
      this.t.check("Aetheris Logo: " + what, n[0] > 0 == left && n[1] > 0 == right && n[0] >= 0, n[0] + " points left, " + n[1] + " right");
   }

   private C_97147141 info(int player) {
      return this.mc.f_28396371.f_92520382.m_00890679(new UUID(16384L, player + 1L));
   }

   private boolean marked(int player) {
      return this.mc.f_28235293.m_27426891().m_63541474(this.info(player)).indexOf(57342) == 0;
   }

   private void list() {
      this.step(() -> {
         new ModuleChecks(this.t).listed(12, true);
         Set<UUID> some = new HashSet<>();

         for (int i = 0; i < 12; i += 3) {
            some.add(this.info(i).m_15269411().getId());
         }

         this.logo.pretend(some);
         this.t.waitTicks(25);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Aetheris Logo: in front of their rows in the tab list",
                  this.marked(0) && this.marked(3) && !this.marked(1) && !this.marked(2),
                  this.marked(0) + ", " + this.marked(1) + ", " + this.marked(2) + ", " + this.marked(3)
               );
            this.logo.tabList.set(false);
            this.t.check("Aetheris Logo: not in the tab list when that is off", !this.marked(0) && !this.marked(3), this.marked(0) + ", " + this.marked(3));
            this.logo.tabList.set(true);
            KeyInjector.down(15);
            this.t.shotAfter("uitest-userlogo-list.png", 5);
         }
      );

      for (int scale : new int[]{1, 3, 4}) {
         this.step(() -> {
            this.mc.f_58088711.f_16434998 = scale;
            this.t.shotAfter("uitest-userlogo-list-" + scale + ".png", 5);
         });
      }

      this.step(() -> {
         this.mc.f_58088711.f_16434998 = 2;
         KeyInjector.up(15);
         new ModuleChecks(this.t).listed(12, false);
      });
   }
}
