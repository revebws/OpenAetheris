package dev.aetheris.mc189.uitest;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.hud.Figure;
import java.awt.image.BufferedImage;
import java.util.function.Function;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_44722841;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_72583221;
import net.minecraft.unmapped.C_88238998;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class DollChecks extends PartChecks {
   private HudModule doll;
   private long drawn;
   private volatile C_42232651 other;
   private int[] without;

   DollChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_41548459);
      this.step(() -> {
         this.doll = (HudModule)this.t.core.modules.get("paperdoll");
         this.<BooleanSetting>setting(this.doll, "background").set(false);
         this.<SliderSetting>setting(this.doll, "turn").set(0.0);
         this.doll.getElement().setScale(2.0F);
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = -60.0F;
         this.server(p -> {
            p.f_29439708.f_52412003[2] = new C_88708284(C_97448347.f_28179182);
            p.f_67740326.m_00582195();
         });
         this.t.waitTicks(10);
      });
      this.off("off, nothing is drawn");
      this.step(() -> this.t.postShotNamed("uitest-98-paper-doll-off.png"));
      this.step(() -> {
         this.without = this.box(this.t.postShotOrRetry());
         this.doll.setEnabled(true);
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.postShotNamed("uitest-98b-paper-doll.png"));
      this.step(
         () -> {
            BufferedImage image = this.t.postShotOrRetry();
            int[] with = this.box(image);
            if (with != null && this.without != null) {
               int n = 0;

               for (int i = 0; i < with.length; i++) {
                  n += far(with[i], this.without[i]) ? 1 : 0;
               }

               this.t
                  .check(
                     "Paper Doll: a player stands in the element", n > with.length / 6 && n < with.length * 3 / 4, n * 100 / with.length + "% of the element"
                  );
            }
         }
      );
      this.on("on, drawn in first person");
      this.step(
         () -> {
            this.t
               .check(
                  "Paper Doll: the player keeps its angles, and the world its shadows",
                  this.mc.f_28396371.f_03549461 == -60.0F && this.mc.m_64046137().m_55332185(),
                  String.valueOf(this.mc.f_28396371.f_03549461)
               );
            this.mc.f_58088711.f_33865429 = 1;
            this.t.waitTicks(3);
         }
      );
      this.off("in third person nothing is drawn");
      this.step(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         this.<BooleanSetting>setting(this.doll, "hideStanding").set(true);
         this.t.waitTicks(3);
      });
      this.off("Hide while standing hides it while you stand");
      this.step(() -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_89071996.m_31350030(), true);
         this.t.waitTicks(4);
      });
      this.on("and shows it while you sneak");
      this.step(() -> this.t.shotAfter("uitest-98c-paper-doll-sneaking.png", 3));
      this.step(() -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_89071996.m_31350030(), false);
         this.<BooleanSetting>setting(this.doll, "hideStanding").set(false);
         this.<BooleanSetting>setting(this.doll, "head").set(false);
         this.server(p -> p.m_18799204(3));
         this.t.waitTicks(4);
      });
      this.step(() -> this.t.shotAfter("uitest-98d-paper-doll-fire.png", 3));
      this.step(() -> this.server(p -> p.m_29805310()));
      this.scenes();
      this.looks("Paper Doll", () -> {}, look -> {
         HudElement e = this.doll.getElement();
         C_43718703 sr = new C_43718703(this.mc);
         return e.left(sr.m_39119333()) >= 0.0F && e.top(sr.m_16103615()) >= 0.0F && e.top(sr.m_16103615()) + e.getHeight() * e.getScale() <= sr.m_16103615();
      });
      this.cost();
      this.restore();
   }

   private void scenes() {
      this.step(() -> {
         this.<BooleanSetting>setting(this.doll, "head").set(true);
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 0.0F;
         this.server(p -> {
            p.f_29439708.f_35249023[p.f_29439708.f_13682807] = new C_88708284(C_97448347.f_77207181);
            p.f_29439708.f_52412003[3] = new C_88708284(C_53524147.f_51274940);
            C_88708284 legs = new C_88708284(C_97448347.f_38604565);
            legs.m_46809080(C_24720596.f_88357557, 4);
            p.f_29439708.f_52412003[1] = legs;
            p.f_67740326.m_00582195();
         });
         this.t.waitTicks(10);
      });
      this.scene("hand", p -> null, false);
      this.step(() -> this.server(p -> {
         p.f_29439708.f_52412003[3] = null;
         p.f_67740326.m_00582195();
      }));
      this.scene("horse", p -> {
         C_44722841 horse = new C_44722841(p.f_94306729);
         horse.m_78853498(true);
         horse.m_95183032(true);
         return horse;
      }, false);
      this.scene("boat", p -> new C_13860305(p.f_94306729, p.f_78826675, p.f_31030949, p.f_97691941), false);
      this.scene("minecart", p -> new C_72583221(p.f_94306729, p.f_78826675, p.f_31030949, p.f_97691941), false);
      this.scene("rider", p -> new C_88238998(p.f_94306729), true);
      this.step(() -> this.server(p -> p.m_63240372(new C_30281404(C_26934808.f_78859641.f_00979005, 2000, 0))));
      this.scene("invisible", p -> null, false);
      this.step(() -> this.server(p -> p.m_01917582()));
   }

   private void scene(String name, Function<C_49202226, C_42232651> make, boolean onTop) {
      this.step(() -> {
         this.server(p -> {
            C_42232651 e = make.apply(p);
            if (e != null) {
               e.m_70517412(p.f_78826675, p.f_31030949, p.f_97691941);
               p.f_94306729.m_09670988(e);
               (onTop ? e : p).m_41678293((C_42232651)(onTop ? p : e));
            }

            this.other = e;
         });
         this.t.waitTicks(12);
      });
      this.step(() -> {
         this.drawn = Figure.drawn;
         this.t.shotAfter("uitest-98e-paper-doll-" + name + ".png", 3);
      });
      this.step(() -> {
         this.t.check("Paper Doll: drawn, " + name, Figure.drawn > this.drawn, "");
         this.server(p -> {
            if (this.other != null) {
               (onTop ? this.other : p).m_41678293(null);
               this.other.m_96197347();
            }
         });
         this.t.waitTicks(4);
      });
   }

   private void cost() {
      this.step(() -> {
         Figure.timed = true;
         Figure.nanos = 0L;
         this.drawn = Figure.drawn;
         this.t.waitFrames(400);
      });
      this.step(
         () -> {
            Figure.timed = false;
            long n = Figure.drawn - this.drawn;
            AetherisClient.LOGGER
               .info("[uitest] Paper Doll: {} us on the render thread for each of {} pictures", n == 0L ? 0.0 : Figure.nanos / n / 100L / 10.0, n);
         }
      );
   }

   private void on(String what) {
      this.count(what, true);
   }

   private void off(String what) {
      this.count(what, false);
   }

   private void count(String what, boolean some) {
      this.step(() -> {
         this.drawn = Figure.drawn;
         this.t.waitFrames(5);
      });
      this.step(() -> this.t.check("Paper Doll: " + what, Figure.drawn > this.drawn == some, Figure.drawn - this.drawn + " in 5 frames"));
   }

   private int[] box(BufferedImage image) {
      if (image == null) {
         return null;
      } else {
         C_43718703 sr = new C_43718703(this.mc);
         int k = sr.m_51467571();
         HudElement e = this.doll.getElement();
         int w = Math.round(48.0F * e.getScale() * k);
         int h = Math.round(68.0F * e.getScale() * k);
         int x = Math.round(e.left(sr.m_39119333()) * k);
         int y = Math.round(e.top(sr.m_16103615()) * k);
         return image.getRGB(x, y, Math.min(w, image.getWidth() - x), Math.min(h, image.getHeight() - y), null, 0, w);
      }
   }

   private static boolean far(int a, int b) {
      return Math.abs((a >> 16 & 0xFF) - (b >> 16 & 0xFF)) + Math.abs((a >> 8 & 0xFF) - (b >> 8 & 0xFF)) + Math.abs((a & 0xFF) - (b & 0xFF)) > 60;
   }
}
