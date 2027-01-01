package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.features.Features;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_44722841;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class BarChecks extends PartChecks {
   private float experience;
   private int level;
   private int total;
   private C_42232651 ridden;
   private int drumsticks;

   BarChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_41548459);
      this.step(() -> {
         this.mc.f_28396371.f_29439708.f_13682807 = 0;
         this.server(p -> {
            this.experience = p.f_61630801;
            this.level = p.f_48390255;
            this.total = p.f_53417378;
            p.m_42285773(5);
            p.f_29439708.m_33431716(0, new C_88708284(C_97448347.f_71919103, 5));
            p.f_67740326.m_00582195();
            hunger(p, 9, 5.0F);
         });
         Features.HUNGER_BAR.setEnabled(true);
         this.t.waitTicks(5);
      });
      this.until(
         "Hunger Bar: 5 saturation and what the steak in the hand would give",
         () -> Features.HUNGER_BAR.drawnLine() == 20 && Features.HUNGER_BAR.drawnGain() == 8,
         this::drawn
      );
      this.picture(
         "uitest-111-hunger-bar.png",
         image -> {
            this.drumsticks = this.count(image, 10, 91, 39, 30, BarChecks::drumstick);
            this.t
               .check(
                  "Hunger Bar: the row has drumsticks and the bar below it experience",
                  this.drumsticks > 30 && this.experience(image) > 20,
                  this.drumsticks + " and " + this.experience(image) + " pixels"
               );
         }
      );
      this.step(() -> {
         this.server(p -> p.f_29439708.m_33431716(0, null));
         this.t.waitTicks(5);
      });
      this.until("Hunger Bar: nothing in the hand, no preview", () -> Features.HUNGER_BAR.drawnGain() == 0, this::drawn);
      this.ride("a horse", p -> {
         C_44722841 horse = new C_44722841(p.f_94306729);
         horse.m_78853498(true);
         horse.m_95183032(true);
         horse.m_62786131(C_82850287.f_85684425).m_98879717(30.0);
         horse.m_40441167(30.0F);
         return horse;
      });
      this.picture(
         "uitest-111b-horse.png",
         image -> this.t
            .check(
               "Status Bars: off, a horse takes both rows",
               this.count(image, 10, 91, 39, 30, BarChecks::drumstick) < this.drumsticks / 4
                  && this.experience(image) == 0
                  && Features.HUNGER_BAR.drawnLine() == 0,
               this.drawn()
            )
      );
      this.step(() -> {
         Features.STATUS_BARS.setEnabled(true);
         this.server(p -> {
            p.f_29439708.m_33431716(0, new C_88708284(C_97448347.f_71919103, 5).m_12689347("Its name is above the hearts"));
            p.f_67740326.m_00582195();
         });
         this.t.waitTicks(5);
      });
      this.picture(
         "uitest-111c-horse-status-bars.png",
         image -> {
            int food = this.count(image, 10, 91, 39, 30, BarChecks::drumstick);
            int hearts = this.count(image, 10, 91, 49, 40, BarChecks::heart);
            this.t
               .check(
                  "Status Bars: on, hunger stays with its saturation, and the horse's hearts are above it",
                  food > 30 && hearts > 60 && Features.HUNGER_BAR.drawnLine() == 20,
                  food + " and " + hearts + " pixels, " + this.drawn()
               );
            this.t.check("Status Bars: and so does the experience", this.experience(image) > 20, this.experience(image) + " pixels");
         }
      );
      this.looks("Status Bars", () -> {}, look -> Features.HUNGER_BAR.drawnLine() == 20);
      this.ride("a boat", p -> new C_13860305(p.f_94306729, p.f_78826675, p.f_31030949, p.f_97691941));
      this.picture(
         "uitest-111d-boat.png",
         image -> this.t
            .check("Status Bars: hunger in a boat, where 1.8 shows nothing", this.count(image, 10, 91, 39, 30, BarChecks::drumstick) > 30, this.drawn())
      );
      this.step(() -> this.server(p -> {
         p.m_41678293(null);
         this.ridden.m_96197347();
         hunger(p, 20, 5.0F);
         p.f_61630801 = this.experience;
         p.f_48390255 = this.level;
         p.f_53417378 = this.total;
      }));
      this.restore();
   }

   private static void hunger(C_49202226 p, int food, float saturation) {
      p.m_78327552().m_22865361(food);
      p.m_78327552().m_27439668(saturation);
   }

   private void ride(String what, Function<C_49202226, C_42232651> make) {
      this.step(() -> this.server(p -> {
         if (this.ridden != null) {
            p.m_41678293(null);
            this.ridden.m_96197347();
         }

         hunger(p, 9, 5.0F);
         C_42232651 e = make.apply(p);
         e.m_70517412(p.f_78826675, p.f_31030949, p.f_97691941);
         p.f_94306729.m_09670988(e);
         p.m_41678293(e);
         this.ridden = e;
      }));
      this.until(
         "Status Bars: on " + what,
         () -> this.mc.f_28396371.f_03824457 != null && this.ridden != null && this.mc.f_28396371.f_03824457.m_27036738() == this.ridden.m_27036738(),
         () -> String.valueOf(this.mc.f_28396371.f_03824457)
      );
      this.step(() -> this.t.waitTicks(5));
   }

   private void picture(String name, Consumer<BufferedImage> look) {
      this.step(() -> this.t.postShotNamed(name));
      this.step(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null) {
            look.accept(image);
         }
      });
   }

   private String drawn() {
      return "line " + Features.HUNGER_BAR.drawnLine() + ", gain " + Features.HUNGER_BAR.drawnGain();
   }

   private int count(BufferedImage image, int left, int right, int top, int bottom, IntPredicate color) {
      C_43718703 sr = new C_43718703(this.mc);
      int k = sr.m_51467571();
      int n = 0;

      for (int y = (sr.m_16103615() - top) * k; y < (sr.m_16103615() - bottom) * k; y += k) {
         for (int x = (sr.m_39119333() / 2 + left) * k; x < (sr.m_39119333() / 2 + right) * k; x += k) {
            n += color.test(image.getRGB(x, y)) ? 1 : 0;
         }
      }

      return n;
   }

   private int experience(BufferedImage image) {
      return this.count(image, -91, 91, 29, 24, c -> (c >> 8 & 0xFF) > 180 && (c >> 16 & 0xFF) < 170 && (c & 0xFF) < 100);
   }

   private static boolean drumstick(int c) {
      int r = c >> 16 & 0xFF;
      int g = c >> 8 & 0xFF;
      int b = c & 0xFF;
      return r > 110 && g > 60 && r - g > 25 && r - g < 66 && g - b > 15;
   }

   private static boolean heart(int c) {
      int r = c >> 16 & 0xFF;
      int g = c >> 8 & 0xFF;
      int b = c & 0xFF;
      return r > 120 && r - g > 66 && g - b > 25;
   }
}
