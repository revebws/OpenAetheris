package dev.aetheris.mc189.hud;

import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.module.PaperDoll;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;

public final class Figure {
   public static long drawn;
   public static boolean timed;
   public static long nanos;

   private Figure() {
   }

   public static void draw(HudCanvas c, C_57778754 player, PaperDoll look, float x, float y, float scale) {
      if (c instanceof HudIcons.Bridge bridge) {
         bridge.gameDraw(() -> paint(player, look, x, y, scale));
      } else if (c instanceof McHudCanvas) {
         paint(player, look, x, y, scale);
      }
   }

   private static void paint(C_57778754 player, PaperDoll look, float x, float y, float scale) {
      Minecraft mc = Minecraft.m_20213497();
      C_32232284 renderer = mc.m_64046137();
      if (renderer.f_66534697 != null && renderer.f_95552023 != null) {
         long start = timed ? System.nanoTime() : 0L;
         float partialTicks = ((MinecraftAccessor)mc).aetheris$timer().f_09102819;
         boolean shadow = renderer.m_55332185();
         float viewY = renderer.f_72637476;
         float head = player.f_50412996;
         float prevHead = player.f_28781883;
         float pitch = player.f_03549461;
         float prevPitch = player.f_45219594;
         C_37925375.m_55305366();

         try {
            if (!look.head.get()) {
               player.f_50412996 = player.f_28781883 = ahead(player, partialTicks);
               player.f_03549461 = player.f_45219594 = 0.0F;
            }

            float spin = body(player, partialTicks) - look.turn.getFloat();
            C_37925375.m_36201038(x, y, 50.0F);
            C_37925375.m_77345436(30.0F, -30.0F, 30.0F * scale);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            C_37925375.m_33736929();
            C_37925375.m_65692258();
            C_37925375.m_72824863();
            C_37925375.m_62426402();
            C_37925375.m_94091499(true);
            C_37925375.m_64123799();
            C_37925375.m_51248307(135.0F, 0.0F, 1.0F, 0.0F);
            C_14999373.m_00064778();
            C_37925375.m_51248307(-135.0F + spin, 0.0F, 1.0F, 0.0F);
            C_16155876.m_37892106(C_16155876.f_37399854, 240.0F, 240.0F);
            renderer.m_62091015(180.0F + spin);
            renderer.m_89820716(false);
            renderer.m_94187705(player, 0.0, Game.overFeet(player), 0.0, 0.0F, partialTicks, true);
            drawn++;
         } finally {
            player.f_50412996 = head;
            player.f_28781883 = prevHead;
            player.f_03549461 = pitch;
            player.f_45219594 = prevPitch;
            renderer.m_89820716(shadow);
            renderer.m_62091015(viewY);
            C_37925375.m_23590488();
            C_14999373.m_94129982();
            C_37925375.m_73776498();
            C_37925375.m_79158255(C_16155876.f_37399854);
            C_37925375.m_52015173();
            C_37925375.m_79158255(C_16155876.f_46745136);
            C_37925375.m_33736929();
            C_37925375.m_21251773();
            C_37925375.m_65692258();
            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 1, 0);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            if (timed) {
               nanos = nanos + (System.nanoTime() - start);
            }
         }
      }
   }

   static float ahead(C_74425583 player, float partialTicks) {
      C_74425583 e = player.f_03824457 instanceof C_74425583 mount ? mount : player;
      return PaperDoll.between(e.f_14416847, e.f_21972499, partialTicks);
   }

   static float body(C_74425583 player, float partialTicks) {
      float ahead = ahead(player, partialTicks);
      if (!(player.f_03824457 instanceof C_74425583)) {
         return ahead;
      } else {
         float head = PaperDoll.between(player.f_28781883, player.f_50412996, partialTicks);
         float aside = Math.max(-85.0F, Math.min(85.0F, PaperDoll.wrap(head - ahead)));
         return head - aside + (Math.abs(aside) > 50.0F ? aside * 0.2F : 0.0F);
      }
   }
}
