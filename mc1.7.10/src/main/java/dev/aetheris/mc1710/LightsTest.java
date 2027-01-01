package dev.aetheris.mc1710;

import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.DynamicLights;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.game.Game;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_88708284;

final class LightsTest {
   private static final int OTHER = -7341;
   private static final int THROWN = -7342;
   private static final int X = 260;
   private static final int Z = 140;
   private final SelfTest t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final DynamicLights module = Features.DYNAMIC_LIGHTS;
   private final Map<String, Double> ground = new HashMap<>();
   private C_54810664 other;

   LightsTest(SelfTest t) {
      this.t = t;
   }

   void build() {
      this.t.step(() -> {
         this.t.say("/effect Bench clear");
         this.t.say("/gamerule doDaylightCycle false");
         this.t.say("/gamerule doMobSpawning false");
         this.t.say("/time set 18000");
         this.t.say("/tp 260.5 4 140.5");
         this.mc.f_58088711.f_06955029 = true;
         this.module.resetSettings();
         this.module.setEnabled(true);
         this.hold(null);
         this.t.ticks(80);
      });
      this.picture("nothing", () -> {});
      this.picture("off", () -> {
         this.module.setEnabled(false);
         this.hold(new C_88708284(C_53524147.f_49757434));
      });
      this.picture("hand", () -> this.module.setEnabled(true));
      this.picture("hand-off", () -> this.module.hand.set(false));
      this.picture("dropped", () -> {
         this.module.hand.set(true);
         this.hold(null);
         C_06774341 item = new C_06774341(this.mc.f_26407825, 260.5, 4.2, 144.5, new C_88708284(C_53524147.f_54372102));
         item.f_24826402 = item.f_35148123 = item.f_21201587 = 0.0;
         this.mc.f_26407825.m_34714727(-7342, item);
      });
      this.picture("other", () -> {
         this.mc.f_26407825.m_89704395(-7342);
         this.other = new C_54810664(this.mc.f_26407825, new GameProfile(new UUID(7L, 8L), "Somebody"));
         this.other.f_29439708.f_35249023[0] = new C_88708284(C_53524147.f_49757434);
         this.other.m_03000503(260.5, 4.0 + Game.overFeet(this.other), 145.5, 180.0F, 0.0F);
         this.mc.f_26407825.m_34714727(-7341, this.other);
      });
      this.picture("other-behind-wall", () -> this.wall(true));
      this.picture("wall", () -> this.other.f_29439708.f_35249023[0] = null);
      this.picture("chest", () -> {
         this.wall(false);
         this.mc.f_26407825.m_89704395(-7341);
         this.mc.f_26407825.m_70456507(261, 4, 143, C_53524147.f_00206270, 2, 3);
         this.hold(new C_88708284(C_53524147.f_54372102));
      });
      this.t.step(() -> {
         this.mc.f_26407825.m_31139476(261, 4, 143);
         if (ArcFrame.REQUESTED) {
            this.brighter("a torch in the own hand", "nothing", "hand");
            this.brighter("glowstone on the ground", "nothing", "dropped");
            this.brighter("another player's torch", "nothing", "other");
         } else {
            this.same("with OpenGL a torch in the own hand", "nothing", "hand");
         }

         this.same("the torch while the module is off", "nothing", "off");
         this.same("the torch while the own hand is off", "nothing", "hand-off");
         this.same("another player's torch behind a wall", "wall", "other-behind-wall");
         this.module.resetSettings();
         this.module.setEnabled(false);
         this.hold(null);
         this.mc.f_58088711.f_06955029 = false;
         this.t.say("/time set 6000");
         this.t.ticks(10);
      });
   }

   private void hold(C_88708284 stack) {
      this.t.put(36 + this.mc.f_28396371.f_29439708.f_13682807, stack);
   }

   private void wall(boolean there) {
      for (int x = -2; x <= 2; x++) {
         for (int y = 0; y < 3; y++) {
            this.mc.f_26407825.m_70456507(260 + x, 4 + y, 143, there ? C_53524147.f_55862445 : C_53524147.f_11276734, 0, 3);
         }
      }
   }

   private void picture(String name, Runnable first) {
      this.t.step(() -> {
         first.run();
         this.look();
         this.t.ticks(30);
      });
      this.t.step(() -> {
         this.look();
         this.t.ticks(4);
      });
      this.t.step(() -> this.t.picture("lights-" + name));
      this.t.step(() -> this.t.ticks(6));
      this.t.step(() -> this.ground.put(name, this.ground(name)));
   }

   private void look() {
      C_42232651 p = this.mc.f_28396371;
      p.f_80130373 = p.f_74900774 = 0.0F;
      p.f_03549461 = p.f_45219594 = 30.0F;
   }

   private double ground(String name) {
      BufferedImage image;
      try {
         image = ImageIO.read(this.mc.f_25803373.toPath().resolve("screenshots").resolve("t1710-lights-" + name + ".png").toFile());
      } catch (IOException var9) {
         throw new IllegalStateException(name, var9);
      }

      long sum = 0L;
      int n = 0;

      for (int y = image.getHeight() / 2; y < image.getHeight() * 9 / 10; y += 3) {
         for (int x = image.getWidth() / 8; x < image.getWidth() * 3 / 8; x += 3) {
            int c = image.getRGB(x, y);
            sum += (c >> 16 & 0xFF) + (c >> 8 & 0xFF) + (c & 0xFF);
            n++;
         }
      }

      return sum / 3.0 / n;
   }

   private void brighter(String what, String than, String name) {
      double was = this.ground.get(than);
      double now = this.ground.get(name);
      this.t.check("Dynamic Lights: " + what + " lights up the ground", now > was * 1.3 + 2.0, String.format("%.1f to %.1f", was, now));
   }

   private void same(String what, String as, String name) {
      double was = this.ground.get(as);
      double now = this.ground.get(name);
      this.t.check("Dynamic Lights: " + what + " changes nothing", Math.abs(now - was) < 1.0, String.format("%.1f to %.1f", was, now));
   }
}
