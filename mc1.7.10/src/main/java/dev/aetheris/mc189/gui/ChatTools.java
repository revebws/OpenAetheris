package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.features.ChatEntry;
import dev.aetheris.mc189.features.ChatSorter;
import dev.aetheris.mc189.features.ChatTab;
import dev.aetheris.mc189.features.ChatView;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95740812;
import org.lwjgl.input.Mouse;

public final class ChatTools {
   private static final long COPIED_NANOS = 1200000000L;
   private static final Widgets.Input INPUT = new Widgets.Input(64);
   private static boolean open;
   private static int matches;
   private static final long CLIPBOARD_NANOS = 1000000000L;
   private static final long RETRY_NANOS = 20000000L;
   private static String waiting;
   private static long waitingSince;
   private static long nextTry;
   private static long copiedAt;
   private static int copiedX;
   private static int copiedY;
   private static List<ChatTab> tabs = List.of();
   private static float[] tabX = new float[1];
   private static float searchEnd;
   private static final EnumSet<ChatSorter.Kind> UNREAD = EnumSet.noneOf(ChatSorter.Kind.class);
   public static String lastClick = "none";

   private ChatTools() {
   }

   private static ChatView view() {
      return (ChatView)Minecraft.m_20213497().f_28235293.m_20387035();
   }

   public static boolean isSearching() {
      return open;
   }

   public static int matches() {
      return matches;
   }

   public static boolean key(char typed, int key) {
      if (!open) {
         if (key == 15 && C_85740840.m_74343108() && tabbed()) {
            List<ChatTab> all = tabsHere();
            select(all.get(Math.floorMod(all.indexOf(view().aetheris$tab()) + (C_85740840.m_31868779() ? -1 : 1), all.size())));
            return true;
         } else if (searchKey(key) && Features.CHAT.isEnabled() && !inBed()) {
            startSearch();
            return true;
         } else {
            return false;
         }
      } else {
         if (key == 1 || searchKey(key)) {
            close();
         } else if (key == 200 || key == 208 || key == 201 || key == 209) {
            int page = Minecraft.m_20213497().f_28235293.m_20387035().m_81289727() - 1;
            Minecraft.m_20213497().f_28235293.m_20387035().m_43105399(key == 200 ? 1 : (key == 208 ? -1 : (key == 201 ? page : -page)));
         } else if (INPUT.type(typed, key)) {
            matches = view().aetheris$filter(query());
         }

         return true;
      }
   }

   private static boolean inBed() {
      return Minecraft.m_20213497().f_70816363 instanceof C_95740812;
   }

   private static boolean tabbed() {
      return Features.CHAT.tabbed() && !inBed();
   }

   static boolean searchKey(int key) {
      return key == 33 && C_85740840.m_74343108() && !Game.altDown();
   }

   public static void found(int count) {
      matches = count;
   }

   public static void startSearch() {
      open = true;
      INPUT.start("");
      matches = 0;
   }

   private static String query() {
      return INPUT.draft().trim().toLowerCase(Locale.ROOT);
   }

   private static void close() {
      if (open) {
         open = false;
         if (!query().isEmpty()) {
            view().aetheris$filter("");
         }
      }
   }

   public static void closed() {
      close();
      view().aetheris$show(ChatTab.ALL);
      UNREAD.clear();
      copiedAt = 0L;
   }

   private static List<ChatTab> tabsHere() {
      List<ChatTab> out = new ArrayList<>();
      boolean hypixel = Servers.onHypixel(Minecraft.m_20213497());

      for (ChatTab t : ChatTab.values()) {
         if ((t != ChatTab.PARTY && t != ChatTab.GUILD || hypixel) && (t != ChatTab.HIDDEN || Features.CHAT.filtering())) {
            out.add(t);
         }
      }

      return out;
   }

   private static void select(ChatTab tab) {
      view().aetheris$show(tab);
      if (tab == ChatTab.ALL) {
         UNREAD.clear();
      } else if (tab.kind != null) {
         UNREAD.remove(tab.kind);
      }
   }

   public static void elsewhere(ChatSorter.Kind kind) {
      UNREAD.add(kind);
   }

   public static boolean isUnread(ChatSorter.Kind kind) {
      return UNREAD.contains(kind);
   }

   public static int[] tabPoint(ChatTab tab) {
      int i = tabs.indexOf(tab);
      Minecraft mc = Minecraft.m_20213497();
      int f = new ScaledResolution(mc).m_51467571();
      return i < 0 ? null : new int[]{Math.round((tabX[i] + tabX[i + 1]) / 2.0F * f), mc.f_74192110 - Math.round(21.5F * f)};
   }

   private static boolean clickTabs(int mouseX, int mouseY) {
      if (!open && tabbed() && !tabs.isEmpty()) {
         int f = new ScaledResolution(Minecraft.m_20213497()).m_51467571();
         float x = (float)mouseX / f;
         float up = (float)mouseY / f;
         if (!(up < 15.5F) && !(up >= 27.5F) && !(x < tabX[0]) && !(x >= searchEnd)) {
            for (int i = 0; i < tabs.size(); i++) {
               if (x < tabX[i + 1]) {
                  select(tabs.get(i));
                  return true;
               }
            }

            startSearch();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void drawTabs(Paint p, float height, float k) {
      tabs = tabsHere();
      ChatTab now = view().aetheris$tab();
      float size = 7.2F * k;
      float cy = height - 21.5F * k;
      float x = 2.0F * k;
      tabX = new float[tabs.size() + 1];
      tabX[0] = x / k;

      for (int i = 0; i < tabs.size(); i++) {
         x += p.width(tabs.get(i).label, size, 1) + 10.0F * k;
         tabX[i + 1] = x / k;
      }

      searchEnd = tabX[tabs.size()] + 13.0F;
      float mouse = (float)Mouse.getX() / new ScaledResolution(Minecraft.m_20213497()).m_51467571();
      float up = (float)Mouse.getY() / new ScaledResolution(Minecraft.m_20213497()).m_51467571();
      boolean over = up >= 15.5F && up < 27.5F;
      p.round(2.0F * k, cy - 6.0F * k, (searchEnd - 2.0F) * k, 12.0F * k, 3.0F * k, -99873261);

      for (int i = 0; i < tabs.size(); i++) {
         ChatTab t = tabs.get(i);
         float left = tabX[i] * k;
         float w = (tabX[i + 1] - tabX[i]) * k;
         boolean hover = over && mouse >= tabX[i] && mouse < tabX[i + 1];
         if (t == now) {
            p.round(left + k, cy - 5.0F * k, w - 2.0F * k, 10.0F * k, 2.5F * k, Colors.alpha(-9667073, 0.32F));
         } else if (hover) {
            p.round(left + k, cy - 5.0F * k, w - 2.0F * k, 10.0F * k, 2.5F * k, -14209994);
         }

         p.text(t.label, left + 5.0F * k, cy, size, 1, t == now ? -1512463 : (hover ? -1512463 : -6511694));
         if (t.kind != null && UNREAD.contains(t.kind)) {
            p.round(left + w - 4.6F * k, cy - 4.4F * k, 2.6F * k, 2.6F * k, 1.3F * k, -8285953);
         }
      }

      boolean hoverx = over && mouse >= tabX[tabs.size()] && mouse < searchEnd;
      p.icon("search", (searchEnd - 7.0F) * k, cy, 7.0F * k, hoverx ? -1512463 : -6511694);
      p.stroke(2.0F * k, cy - 6.0F * k, (searchEnd - 2.0F) * k, 12.0F * k, 3.0F * k, 1.0F, 620756991);
   }

   public static boolean click(int button) {
      if (button == 0) {
         return clickTabs(Mouse.getEventX(), Mouse.getEventY());
      } else if (button == 1 && Features.CHAT.isEnabled() && Features.CHAT.copy.get()) {
         int x = Mouse.getEventX();
         int y = Mouse.getEventY();
         ChatEntry message = view().aetheris$messageAt(x, y);
         lastClick = x + "," + y + (message == null ? " on nothing" : " on a message");
         if (message == null) {
            return false;
         } else {
            copiedX = x;
            copiedY = y;
            waiting = message.text();
            waitingSince = System.nanoTime();
            copyWaiting(waitingSince);
            return true;
         }
      } else {
         return false;
      }
   }

   private static void copyWaiting(long now) {
      try {
         Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(waiting), null);
         copiedAt = now;
         waiting = null;
      } catch (IllegalStateException var3) {
         nextTry = now + 20000000L;
         if (now - waitingSince > 1000000000L) {
            waiting = null;
         }
      }
   }

   public static void draw() {
      long now = System.nanoTime();
      if (waiting != null && now >= nextTry) {
         copyWaiting(now);
      }

      boolean copied = copiedAt != 0L && now - copiedAt < 1200000000L;
      boolean tabbed = !open && tabbed();
      if (open || copied || tabbed) {
         Minecraft mc = Minecraft.m_20213497();
         float ui = ScaledScreen.scaleFor(mc.f_31800787, mc.f_74192110);
         int factor = new ScaledResolution(mc).m_51467571();
         Paint p = Paint.get();
         GlStateManager.pushMatrix();
         GlStateManager.scale(ui / factor, ui / factor, 1.0F);
         p.begin(ui);
         float height = mc.f_74192110 / ui;
         if (tabbed) {
            drawTabs(p, height, factor / ui);
         }

         if (open) {
            float k = factor / ui;
            float w = 190.0F * k;
            float cy = height - 21.5F * k;
            float size = 7.2F * k;
            float x = 2.0F * k;
            p.round(x, cy - 6.0F * k, w, 12.0F * k, 3.0F * k, -99873261);
            p.stroke(x, cy - 6.0F * k, w, 12.0F * k, 3.0F * k, 1.0F, Colors.alpha(-9667073, 0.7F));
            p.icon("search", x + 7.0F * k, cy, 7.0F * k, -9667073);
            boolean empty = INPUT.draft().isEmpty();
            String count = empty ? "" : (matches == 1 ? "1 message" : matches + " messages");
            float room = w - 24.0F * k - p.width(count, size, 0);
            if (empty) {
               p.text(p.fit("Search every message", room, size, 0), x + 14.0F * k, cy, size, 0, -9209206);
            }

            INPUT.box().draw(p, x + 14.0F * k, cy, room, size, -1512463, 1.0F, now);
            p.textRight(count, x + w - 4.0F * k, cy, size, 0, -6511694);
         }

         if (copied) {
            float t = (float)(now - copiedAt) / 1.2E9F;
            float w = p.width("Copied", 12.0F, 1) + 20.0F;
            float x = Math.min(copiedX / ui + 10.0F, mc.f_31800787 / ui - w - 4.0F);
            float y = height - copiedY / ui - 30.0F;
            p.setAlpha(Math.min(1.0F, (1.0F - t) * 4.0F));
            p.round(x, y, w, 24.0F, 8.0F, -99873261);
            p.stroke(x, y, w, 24.0F, 8.0F, 1.0F, Colors.alpha(-9667073, 0.6F));
            p.text("Copied", x + 10.0F, y + 12.0F, 12.0F, 1, -1512463);
            p.setAlpha(1.0F);
         }

         p.flush();
         GlStateManager.popMatrix();
         Draw.endOverlay();
      }
   }
}
