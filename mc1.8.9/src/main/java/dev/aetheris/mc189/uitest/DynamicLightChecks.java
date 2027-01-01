package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.features.DynamicLights;
import dev.aetheris.mc189.features.Features;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_88708284;

final class DynamicLightChecks {
   private static final int OTHER = -7341;
   private static final int THROWN = -7342;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final Map<String, Double> ground = new HashMap<>();
   private long time;
   private C_54810664 other;

   DynamicLightChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step r) {
      this.t.steps.add(r);
   }

   void build() {
      DynamicLights module = Features.DYNAMIC_LIGHTS;
      this.step(() -> {
         this.mc.m_52715402(null);
         this.time = this.mc.f_26407825.m_08839739();
         this.mc.m_37046522().f_58488472[0].m_44107872(18000L);
         this.mc.f_26407825.m_44107872(18000L);
         this.mc.f_58088711.f_06955029 = true;
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 30.0F;
         module.resetSettings();
         module.setEnabled(true);
         this.hold(null);
         this.t.waitTicks(20);
      });
      this.picture("nothing");
      this.step(() -> {
         module.setEnabled(false);
         this.hold(new C_88708284(C_53524147.f_49757434));
         this.t.waitTicks(20);
      });
      this.picture("off");
      this.step(() -> {
         module.setEnabled(true);
         this.t.waitTicks(20);
      });
      this.picture("hand");
      this.step(() -> {
         module.hand.set(false);
         this.t.waitTicks(20);
      });
      this.picture("hand-off");
      this.step(
         () -> {
            module.hand.set(true);
            this.hold(null);
            C_06774341 item = new C_06774341(
               this.mc.f_26407825,
               this.mc.f_28396371.f_78826675,
               this.mc.f_28396371.f_31030949 + 0.2,
               this.mc.f_28396371.f_97691941 + 4.0,
               new C_88708284(C_53524147.f_54372102)
            );
            item.f_24826402 = item.f_35148123 = item.f_21201587 = 0.0;
            this.mc.f_26407825.m_34714727(-7342, item);
            this.t.waitTicks(20);
         }
      );
      this.picture("dropped");
      this.step(() -> {
         this.mc.f_26407825.m_89704395(-7342);
         this.other = new C_54810664(this.mc.f_26407825, new GameProfile(new UUID(7L, 8L), "Somebody"));
         this.other.f_29439708.f_35249023[0] = new C_88708284(C_53524147.f_49757434);
         this.other.m_03000503(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941 + 5.0, 180.0F, 0.0F);
         this.mc.f_26407825.m_34714727(-7341, this.other);
         this.t.waitTicks(20);
      });
      this.picture("other");
      this.step(() -> {
         this.wall(true);
         this.t.waitTicks(20);
      });
      this.picture("other-behind-wall");
      this.step(() -> {
         this.other.f_29439708.f_35249023[0] = null;
         this.t.waitTicks(20);
      });
      this.picture("wall");
      this.step(() -> {
         this.wall(false);
         this.mc.f_26407825.m_89704395(-7341);
         this.brighter("a torch in the own hand", "nothing", "hand");
         this.same("the torch while the module is off", "nothing", "off");
         this.same("the torch while the own hand is off", "nothing", "hand-off");
         this.brighter("glowstone on the ground", "nothing", "dropped");
         this.brighter("another player's torch", "nothing", "other");
         this.same("another player's torch behind a wall", "wall", "other-behind-wall");
         module.resetSettings();
         module.setEnabled(false);
         this.hold(null);
         this.mc.f_58088711.f_06955029 = false;
         this.mc.m_37046522().f_58488472[0].m_44107872(this.time);
         this.mc.f_26407825.m_44107872(this.time);
      });
   }

   private void hold(C_88708284 stack) {
      this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = stack;
      C_49202226 p = this.mc.m_37046522().m_49852985().m_90939046().get(0);
      p.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = stack == null ? null : stack.m_73216943();
   }

   private void wall(boolean there) {
      C_32594356 at = new C_32594356(this.mc.f_28396371).m_78204897(0, 0, 3);

      for (int x = -2; x <= 2; x++) {
         for (int y = 0; y < 3; y++) {
            this.mc.f_26407825.m_19433688(at.m_78204897(x, y, 0), (there ? C_53524147.f_55862445 : C_53524147.f_11276734).m_52891069());
         }
      }
   }

   private void picture(String name) {
      this.step(() -> this.t.postShotNamed("uitest-128-lights-" + name + ".png"));
      this.step(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null) {
            long sum = 0L;
            int n = 0;

            for (int y = image.getHeight() / 2; y < image.getHeight() * 9 / 10; y += 3) {
               for (int x = image.getWidth() / 8; x < image.getWidth() * 3 / 8; x += 3) {
                  int c = image.getRGB(x, y);
                  sum += (c >> 16 & 0xFF) + (c >> 8 & 0xFF) + (c & 0xFF);
                  n++;
               }
            }

            this.ground.put(name, sum / 3.0 / n);
         }
      });
   }

   private void brighter(String what, String than, String name) {
      double was = this.ground.getOrDefault(than, Double.NaN);
      double now = this.ground.getOrDefault(name, Double.NaN);
      this.t.check("Dynamic Lights: " + what + " lights up the ground", now > was * 1.3 + 2.0, String.format("%.1f to %.1f", was, now));
   }

   private void same(String what, String as, String name) {
      double was = this.ground.getOrDefault(as, Double.NaN);
      double now = this.ground.getOrDefault(name, Double.NaN);
      this.t.check("Dynamic Lights: " + what + " changes nothing", Math.abs(now - was) < 1.0, String.format("%.1f to %.1f", was, now));
   }
}
