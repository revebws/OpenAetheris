package dev.aetheris.mc189.features;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_97147141;

public final class ChatFace {
   private static final int SIZE = 8;
   private static final int ROOM = 10;
   private static boolean used;
   private final C_97147141 writer;
   private final String before;
   private final String gap;
   private float x = -1.0F;

   ChatFace(C_97147141 writer, String before, int spaceWidth) {
      this.writer = writer;
      this.before = before;
      this.gap = " ".repeat((10 + Math.max(1, spaceWidth) - 1) / Math.max(1, spaceWidth));
      used = true;
   }

   public static boolean used() {
      return used;
   }

   String before() {
      return this.before;
   }

   String gap() {
      return this.gap;
   }

   String without(String text) {
      String head = this.before + this.gap;
      return text.startsWith(head) ? this.before + text.substring(head.length()) : text;
   }

   void moved() {
      this.x = -1.0F;
   }

   public void draw(C_23014920 font, float x, float y, int alpha) {
      if (this.x < 0.0F) {
         this.x = font.m_09235706(this.before);
      }

      Minecraft.m_20213497().m_65924382().m_69671809(this.writer.getLocationSkin());
      GlStateManager.color(1.0F, 1.0F, 1.0F, alpha / 255.0F);
      int left = Math.round(x + this.x);
      int top = Math.round(y);
      C_29058632.m_83816474(left, top, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
      C_29058632.m_83816474(left, top, 40.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
