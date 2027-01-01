package net.minecraft.client.gui;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.NickHider;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_50927867;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;

public final class GuiUtilRenderComponents {
   private GuiUtilRenderComponents() {
   }

   public static List<C_95231345> splitText(C_95231345 message, int width, C_23014920 font, boolean dropSpace, boolean colors) {
      NickHider nick = Features.NICK_HIDER;
      if (nick.isEnabled() && !nick.isReal()) {
         C_95231345 shown = nick.apply(message);
         return nick.real(() -> cut(shown, width, font, dropSpace, colors));
      } else {
         return cut(message, width, font, dropSpace, colors);
      }
   }

   private static List<C_95231345> cut(C_95231345 message, int width, C_23014920 font, boolean dropSpace, boolean colors) {
      ArrayDeque<GuiUtilRenderComponents.Piece> left = new ArrayDeque<>();

      for (Object part : message) {
         C_95231345 p = (C_95231345)part;
         left.add(new GuiUtilRenderComponents.Piece(p.m_88189027(), p.m_07293437()));
      }

      boolean plain = !colors && !Minecraft.m_20213497().f_58088711.f_35975266;
      List<C_95231345> lines = new ArrayList<>();
      C_95231345 line = new C_69136080("");
      int used = 0;

      while (!left.isEmpty()) {
         GuiUtilRenderComponents.Piece piece = left.poll();
         String text = piece.style.m_14407900() + piece.text;
         if (plain) {
            text = C_49122968.m_43649046(text);
         }

         boolean ends = false;
         int end = text.indexOf(10);
         if (end >= 0) {
            left.addFirst(new GuiUtilRenderComponents.Piece(text.substring(end + 1), piece.style));
            text = text.substring(0, end);
            ends = true;
         }

         int wide = font.m_09235706(text);
         if (used + wide > width) {
            String fits = font.m_46611978(text, width - used, false);
            if (fits.isEmpty() && used == 0) {
               fits = text;
            }

            String over = text.substring(fits.length());
            if (!over.isEmpty()) {
               int space = fits.lastIndexOf(32);
               if (space >= 0 && font.m_09235706(text.substring(0, space)) > 0) {
                  fits = text.substring(0, space);
                  over = text.substring(dropSpace ? space + 1 : space);
               }

               if (ends) {
                  GuiUtilRenderComponents.Piece after = left.poll();
                  over = over + "\n" + after.text;
               }

               left.addFirst(new GuiUtilRenderComponents.Piece(over, piece.style));
            }

            text = fits;
            wide = font.m_09235706(fits);
            ends = true;
         }

         if (used + wide <= width) {
            line.m_17670681(new C_69136080(text).m_37197707(piece.style.m_59589448()));
            used += wide;
         } else {
            ends = true;
         }

         if (ends) {
            lines.add(line);
            line = new C_69136080("");
            used = 0;
         }
      }

      lines.add(line);
      return lines;
   }

   private record Piece(String text, C_50927867 style) {
   }
}
