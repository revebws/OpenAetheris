package dev.aetheris.mc189.screenshot;

import dev.aetheris.hud.ShotMessages;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.ChatEntry;
import dev.aetheris.mc189.features.ChatView;
import dev.aetheris.mc189.gui.ShotPreview;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.perf.gui.HudKeep;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97866173;

public final class ShotChat {
   private static final int SHOWN = 200;
   private static final C_95231345 NOT_YET = new C_69136080("");
   private static C_95231345 taken;
   private static boolean saying;
   private static Supplier<C_95231345> next;
   private static final List<Runnable> held = new ArrayList<>();
   private static List<C_46155730> all;
   private static int scrolled;

   private ShotChat() {
   }

   public static C_95231345 take(Minecraft mc, Supplier<C_95231345> shot) {
      if (!ArcFrame.claimed && (inSight(mc.f_28235293) || ShotPreview.inSight())) {
         if (next == null) {
            next = shot;
         }

         return ofPicture(NOT_YET);
      } else {
         return ofPicture(shot.get());
      }
   }

   static C_95231345 ofPicture(C_95231345 message) {
      taken = message;
      return message;
   }

   public static void print(C_95231345 message, Runnable printer) {
      if (message != taken) {
         printer.run();
      } else {
         taken = null;
         if (message != NOT_YET) {
            if (waiting()) {
               held.add(printer);
            } else {
               say(printer);
            }
         }
      }
   }

   static void say(Runnable printer) {
      saying = true;

      try {
         printer.run();
      } finally {
         saying = false;
      }
   }

   public static boolean saying() {
      return saying;
   }

   public static void frameDrawn(Minecraft mc) {
      if (next != null) {
         Supplier<C_95231345> shot = next;
         next = null;
         C_95231345 message = shot.get();
         held.add(() -> mc.f_28235293.m_20387035().m_01836522(message));
      }

      if (!held.isEmpty()) {
         List<Runnable> now = new ArrayList<>(held);
         held.clear();
         now.forEach(ShotChat::say);
      }
   }

   public static boolean waiting() {
      return next != null || ArcFrame.screenshotWaits();
   }

   public static boolean leaveOut(C_51094326 chat) {
      if (!waiting()) {
         return false;
      } else {
         GuiNewChatAccessor lists = (GuiNewChatAccessor)chat;
         List<C_46155730> drawn = lists.aetheris$drawn();
         int below = lists.aetheris$scrollPos();
         List<C_46155730> rest = new ArrayList<>(drawn.size());
         int left = ShotMessages.without(drawn, ShotChat::about, below, rest);
         if (rest.size() == drawn.size()) {
            return false;
         } else {
            all = new ArrayList<>(drawn);
            scrolled = below;
            replace(drawn, rest);
            lists.aetheris$scrollPos(left);
            HudKeep.changed();
            return true;
         }
      }
   }

   public static void putBack(C_51094326 chat) {
      GuiNewChatAccessor lists = (GuiNewChatAccessor)chat;
      replace(lists.aetheris$drawn(), all);
      lists.aetheris$scrollPos(scrolled);
      all = null;
      HudKeep.changed();
   }

   private static void replace(List<C_46155730> lines, List<C_46155730> by) {
      lines.clear();
      lines.addAll(by);
   }

   private static boolean about(C_46155730 line) {
      ChatEntry entry = ((ChatView.Line)line).aetheris$entry();
      return entry != null && entry.screenshot;
   }

   private static boolean inSight(C_97866173 gui) {
      C_51094326 chat = gui.m_20387035();
      boolean open = chat.m_96530659();
      int now = gui.m_76131799();

      for (C_46155730 line : ((GuiNewChatAccessor)chat).aetheris$drawn()) {
         if (!open && now - line.m_65631873() >= 200) {
            return false;
         }

         if (about(line)) {
            return true;
         }
      }

      return false;
   }
}
