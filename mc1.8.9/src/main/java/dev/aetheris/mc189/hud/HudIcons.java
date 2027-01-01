package dev.aetheris.mc189.hud;

import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.AetherisClient;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;

public final class HudIcons {
   private static final C_22168528 ICONS = new C_22168528("textures/gui/icons.png");
   private static final C_22168528 EFFECTS = new C_22168528("textures/gui/container/inventory.png");
   private static boolean noGlint;
   public static boolean apart;

   private HudIcons() {
   }

   public static boolean hideGlint() {
      return noGlint;
   }

   public static void item(HudCanvas c, C_88708284 stack, float x, float y, float size, boolean glint) {
      if (stack != null && !(size <= 0.0F)) {
         if (c instanceof HudIcons.Bridge bridge) {
            bridge.gameDraw(() -> drawItem(stack, x, y, size, glint));
         } else if (c instanceof McHudCanvas) {
            drawItem(stack, x, y, size, glint);
         }
      }
   }

   public static void items(HudCanvas c, C_88708284[] stacks, int from, float[] x, float[] y, boolean glint) {
      int first = from;

      while (first < stacks.length && stacks[first] == null) {
         first++;
      }

      if (first != stacks.length) {
         if (!apart) {
            int start = first;
            if (c instanceof HudIcons.Bridge bridge) {
               bridge.gameDraw(() -> drawItems(stacks, start, x, y, glint));
            } else if (c instanceof McHudCanvas) {
               drawItems(stacks, start, x, y, glint);
            }
         } else {
            for (int i = first; i < stacks.length; i++) {
               item(c, stacks[i], x[i], y[i], 16.0F, glint);
            }
         }
      }
   }

   private static void drawItems(C_88708284[] stacks, int from, float[] x, float[] y, boolean glint) {
      boolean previous = noGlint;

      try {
         noGlint = !glint;
         beforeItems();
         C_84615110 renderer = Minecraft.m_20213497().m_84598725();

         for (int i = from; i < stacks.length; i++) {
            if (stacks[i] != null) {
               C_37925375.m_55305366();

               try {
                  C_37925375.m_36201038(x[i], y[i], 0.0F);
                  renderer.m_28591838(stacks[i], 0, 0);
               } finally {
                  C_37925375.m_23590488();
               }
            }
         }
      } finally {
         noGlint = previous;
         afterItems();
      }
   }

   private static void drawItem(C_88708284 stack, float x, float y, float size, boolean glint) {
      boolean previous = noGlint;
      C_37925375.m_55305366();

      try {
         noGlint = !glint;
         C_37925375.m_36201038(x, y, 0.0F);
         C_37925375.m_77345436(size / 16.0F, size / 16.0F, 1.0F);
         beforeItems();
         Minecraft.m_20213497().m_84598725().m_28591838(stack, 0, 0);
      } finally {
         noGlint = previous;
         afterItems();
         C_37925375.m_23590488();
      }
   }

   private static void beforeItems() {
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_33736929();
      C_37925375.m_62426402();
      C_37925375.m_64123799();
      C_14999373.m_28358909();
   }

   private static void afterItems() {
      C_14999373.m_94129982();
      C_37925375.m_73776498();
      C_37925375.m_21251773();
      C_37925375.m_65692258();
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static float pixels(float length) {
      Minecraft mc = Minecraft.m_20213497();
      return (float)(length * mc.f_31800787 / AetherisClient.hud().resolution(mc).m_31221441());
   }

   public static void picture(HudCanvas c, int texture, float x, float y, float size, int argb) {
      if (c instanceof HudIcons.Bridge bridge) {
         bridge.gameDraw(() -> drawPicture(texture, x, y, size, argb));
      } else if (c instanceof McHudCanvas) {
         drawPicture(texture, x, y, size, argb);
      }
   }

   private static void drawPicture(int texture, float x, float y, float size, int argb) {
      C_37925375.m_33736929();
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      C_37925375.m_64365553((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, (argb >>> 24) / 255.0F);
      C_37925375.m_20466433(texture);
      C_37925375.m_55305366();
      C_37925375.m_36201038(x, y, 0.0F);
      C_37925375.m_77345436(size, size, 1.0F);
      C_29058632.m_38144770(0, 0, 0.0F, 0.0F, 1, 1, 1.0F, 1.0F);
      C_37925375.m_23590488();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void effect(HudCanvas c, int index, float x, float y, float size) {
      if (index >= 0) {
         sprite(c, EFFECTS, index % 8 * 18, 198 + index / 8 * 18, 18, 18, x, y, size, size);
      }
   }

   public static void sprite(HudCanvas c, int u, int v, int sw, int sh, float x, float y, float w, float h) {
      sprite(c, ICONS, u, v, sw, sh, x, y, w, h);
   }

   private static void sprite(HudCanvas c, C_22168528 atlas, int u, int v, int sw, int sh, float x, float y, float w, float h) {
      if (!(w <= 0.0F) && !(h <= 0.0F) && sw > 0 && sh > 0) {
         if (c instanceof HudIcons.Bridge bridge) {
            bridge.gameDraw(() -> drawSprite(atlas, u, v, sw, sh, x, y, w, h));
         } else if (c instanceof McHudCanvas) {
            drawSprite(atlas, u, v, sw, sh, x, y, w, h);
         }
      }
   }

   private static void drawSprite(C_22168528 atlas, int u, int v, int sw, int sh, float x, float y, float w, float h) {
      C_37925375.m_33736929();
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.m_20213497().m_65924382().m_69671809(atlas);
      C_37925375.m_55305366();
      C_37925375.m_36201038(x, y, 0.0F);
      C_37925375.m_77345436(w / sw, h / sh, 1.0F);
      C_29058632.m_38144770(0, 0, u, v, sw, sh, 256.0F, 256.0F);
      C_37925375.m_23590488();
   }

   public interface Bridge {
      void gameDraw(Runnable var1);
   }
}
