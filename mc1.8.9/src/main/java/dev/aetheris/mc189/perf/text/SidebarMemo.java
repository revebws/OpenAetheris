package dev.aetheris.mc189.perf.text;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.ForeignHooks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97595263;

public final class SidebarMemo {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.sidebarMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.sidebarMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   private static final int LINE_BG = 1342177280;
   private static final int TITLE_BG = 1610612736;
   private static final int TEXT = 553648127;
   private static int changes;
   private static C_73166169 board;
   private static C_30593188 objective;
   private static int builtAt = -1;
   private static SidebarMemo.Lines lines;
   private static final TextJoin.Texts texts = new TextJoin.Texts("sidebar");
   private static int left;
   private static int top;
   private static int right;
   private static int bottom;
   private static SidebarMemo.Lines placed;
   private static C_23014920 placedFont;
   private static int placedState;
   private static int placedNick;
   private static int placedWidth;
   private static int placedHeight;
   private static boolean placedNumbers;
   private static boolean placedShadow;
   private static long kept;
   private static long built;
   private static long checks;
   private static long mismatches;
   private static boolean rowOn = !AB;
   private static int row;

   private SidebarMemo() {
   }

   private static void worldLeft() {
      board = null;
      objective = null;
      lines = null;
      placed = null;
      texts.drop();
   }

   public static boolean on() {
      return rowOn && !ForeignHooks.sidebar;
   }

   public static void changed() {
      changes++;
   }

   public static void draw(C_23014920 font, C_30593188 objective, C_43718703 res) {
      SidebarMemo.Lines l = lines(objective);
      boolean numbers = Features.SCOREBOARD.numbers(l.points);
      boolean shadow = Features.SCOREBOARD.shadow();
      if (TextJoin.on()) {
         int state = TextJoin.state(font);
         if (state >= 0) {
            joined(l, font, state, numbers, shadow, res.m_39119333(), res.m_16103615());
            return;
         }
      }

      int n = l.names.length;
      int width = font.m_09235706(l.title);

      for (int i = 0; i < n; i++) {
         width = Math.max(width, font.m_09235706(numbers ? l.widthText[i] : l.names[i]));
      }

      if (n != 0) {
         int fh = font.f_30706543;
         int bottom = res.m_16103615() / 2 + n * fh / 3;
         int top = bottom - n * fh;
         int left = res.m_39119333() - width - 3;
         int right = res.m_39119333() - 3 + 2;
         int lineBg = Features.SCOREBOARD.background(1342177280);
         if (lineBg >>> 24 != 0) {
            C_29058632.m_57734177(left - 2, top - 1, right, bottom, lineBg);
         }

         int titleBg = Features.SCOREBOARD.background(1610612736);
         if (titleBg >>> 24 != 0) {
            C_29058632.m_57734177(left - 2, top - fh - 1, right, top - 1, titleBg);
         }

         for (int i = 0; i < n; i++) {
            int y = bottom - (i + 1) * fh;
            font.m_11445413(l.names[i], left, y, 553648127, shadow);
            if (numbers) {
               font.m_11445413(l.scores[i], right - font.m_09235706(l.scores[i]), y, 553648127, shadow);
            }
         }

         font.m_11445413(l.title, left + width / 2 - font.m_09235706(l.title) / 2, top - fh, 553648127, shadow);
      }
   }

   private static void joined(SidebarMemo.Lines l, C_23014920 font, int state, boolean numbers, boolean shadow, int screenWidth, int screenHeight) {
      int nick = Features.NICK_HIDER.state();
      if (l != placed
         || font != placedFont
         || state != placedState
         || nick != placedNick
         || numbers != placedNumbers
         || shadow != placedShadow
         || screenWidth != placedWidth
         || screenHeight != placedHeight) {
         place(l, font, numbers, shadow, screenWidth, screenHeight);
         placed = l;
         placedFont = font;
         placedState = state;
         placedNick = nick;
         placedNumbers = numbers;
         placedShadow = shadow;
         placedWidth = screenWidth;
         placedHeight = screenHeight;
      }

      if (l.names.length != 0) {
         int titleTop = top - font.f_30706543;
         int lineBg = Features.SCOREBOARD.background(1342177280);
         if (lineBg >>> 24 != 0) {
            C_29058632.m_57734177(left - 2, top - 1, right, bottom, lineBg);
         }

         int titleBg = Features.SCOREBOARD.background(1610612736);
         if (titleBg >>> 24 != 0) {
            C_29058632.m_57734177(left - 2, titleTop - 1, right, top - 1, titleBg);
         }

         texts.draw(font, state);
      }
   }

   private static void place(SidebarMemo.Lines l, C_23014920 font, boolean numbers, boolean shadow, int screenWidth, int screenHeight) {
      int n = l.names.length;
      int titleWidth = font.m_09235706(l.title);
      int width = titleWidth;

      for (int i = 0; i < n; i++) {
         width = Math.max(width, font.m_09235706(numbers ? l.widthText[i] : l.names[i]));
      }

      int fh = font.f_30706543;
      bottom = screenHeight / 2 + n * fh / 3;
      top = bottom - n * fh;
      left = screenWidth - width - 3;
      right = screenWidth - 3 + 2;
      texts.start();

      for (int i = 0; i < n; i++) {
         int y = bottom - (i + 1) * fh;
         texts.add(shown(l.names[i]), left, y, 553648127, shadow);
         if (numbers) {
            texts.add(shown(l.scores[i]), right - font.m_09235706(l.scores[i]), y, 553648127, shadow);
         }
      }

      texts.add(shown(l.title), left + width / 2 - titleWidth / 2, top - fh, 553648127, shadow);
   }

   private static String shown(String text) {
      return Features.NICK_HIDER.apply(text);
   }

   private static SidebarMemo.Lines lines(C_30593188 objective) {
      C_73166169 b = objective.m_41012787();
      if (lines != null && b == board && objective == SidebarMemo.objective && builtAt == changes) {
         if (COUNT) {
            kept++;
            if (CHECK) {
               checks++;
               if (!lines.same(build(b, objective))) {
                  mismatches++;
               }
            }
         }

         return lines;
      } else {
         lines = build(b, objective);
         board = b;
         SidebarMemo.objective = objective;
         builtAt = changes;
         if (COUNT) {
            built++;
         }

         return lines;
      }
   }

   private static SidebarMemo.Lines build(C_73166169 b, C_30593188 objective) {
      Collection<C_25287165> sorted = b.m_58722273(objective);
      List<C_25287165> list = new ArrayList<>(sorted.size());

      for (C_25287165 s : sorted) {
         if (s.m_94164059() != null && !s.m_94164059().startsWith("#")) {
            list.add(s);
         }
      }

      Collection<C_25287165> shown = (Collection<C_25287165>)(list.size() > 15 ? Lists.newArrayList(Iterables.skip(list, sorted.size() - 15)) : list);
      int n = shown.size();
      String[] names = new String[n];
      String[] scores = new String[n];
      String[] widthText = new String[n];
      int[] points = new int[n];
      int i = 0;

      for (C_25287165 sx : shown) {
         String player = sx.m_94164059();
         String name = C_97595263.m_12027240(b.m_42132668(player), player);
         names[i] = name;
         points[i] = sx.m_68168285();
         scores[i] = "" + C_49122968.f_40250287 + points[i];
         widthText[i] = name + ": " + C_49122968.f_40250287 + points[i];
         i++;
      }

      return new SidebarMemo.Lines(objective.m_42112106(), names, scores, widthText, points);
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + kept + "," + built + "," + checks + "," + mismatches;
      mismatches = 0L;
      checks = 0L;
      built = 0L;
      kept = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }

   static {
      WorldEnd.onLeave(SidebarMemo::worldLeft);
   }

   private record Lines(String title, String[] names, String[] scores, String[] widthText, int[] points) {
      boolean same(SidebarMemo.Lines o) {
         return this.title.equals(o.title)
            && Arrays.equals((Object[])this.names, (Object[])o.names)
            && Arrays.equals((Object[])this.scores, (Object[])o.scores)
            && Arrays.equals((Object[])this.widthText, (Object[])o.widthText)
            && Arrays.equals(this.points, o.points);
      }
   }
}
