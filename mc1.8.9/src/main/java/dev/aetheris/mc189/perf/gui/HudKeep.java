package dev.aetheris.mc189.perf.gui;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.compat.KeptDraws;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.font.FontGate;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.shaders.Shaders;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03408293;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_20396934;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23459903;
import net.minecraft.unmapped.C_26036426;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_28545193;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_48216712;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_53729405;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_78776045;
import net.minecraft.unmapped.C_81132206;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_97866173;
import net.minecraft.unmapped.C_70759607.C_20916865;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class HudKeep {
   public static final boolean ON = Opt.hudKeepRequested();
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.hudKeepAB");
   private static final boolean CHECK_ALL = Boolean.getBoolean("aetheris.diag.hudKeepCheck");
   public static final boolean CHECK = CHECK_ALL || Boolean.getBoolean("aetheris.uitest");
   public static final boolean COUNT = AB || CHECK_ALL;
   private static boolean comparing = CHECK_ALL;
   private static boolean gpuOn;
   public static final int HOTBAR = 0;
   public static final int BOSS = 1;
   public static final int STATS = 2;
   public static final int JUMP = 3;
   public static final int EXPERIENCE = 4;
   public static final int ITEM_NAME = 5;
   public static final int SIDEBAR = 6;
   public static final int CHAT = 7;
   private static final String[] NAMES = new String[]{"hotbar", "boss bar", "hearts", "horse jump", "experience", "item name", "sidebar", "chat"};
   private static final int MAX_COPIES = 3;
   private static final HudKeep.Part[] parts = new HudKeep.Part[NAMES.length];
   private static final RecordTurn turn = new RecordTurn(NAMES.length);
   private static int epoch;
   private static int tasks;
   private static int packets;
   private static boolean frame;
   private static HudKeep.Part open;
   private static boolean checking;
   private static boolean drawing;
   private static String moving;
   private static int gate;
   private static C_97866173 gui;
   private static C_51094326 chat;
   private static C_23014920 font;
   private static C_84615110 items;
   private static String said;
   private static boolean pairOff;
   private static boolean rowOn = !AB;
   private static int row;
   private static long used;
   private static long made;
   private static long ran;
   private static long checked;
   private static long mismatches;
   private static final Map<String, Integer> logged = new HashMap<>();
   private static final Map<String, Integer> reasons = new TreeMap<>();
   public static final String HEADER = ",hud_keep,hud_used,hud_made,hud_ran,hud_checked,hud_differs,hud_us,hud_tick_frames,hud_tick_us,hud_tick_overlay_us,hud_tick_frame_us,hud_after_us,hud_tick_hotbar,hud_tick_boss,hud_tick_stats,hud_tick_jump,hud_tick_xp,hud_tick_name,hud_tick_sidebar,hud_tick_chat";

   private HudKeep() {
   }

   public static boolean start(boolean integrated) {
      return gpuOn = ON && (!integrated || Opt.hudKeepAsked());
   }

   public static String state() {
      return gpuOn ? "on" : (ON ? "off (integrated GPU)" : (Opt.hudKeepPossible() ? "off by default" : "off"));
   }

   public static void changed() {
      epoch++;
   }

   public static void tickStart() {
      epoch++;
      turn.tick();
      if (COUNT) {
         HudKeepTime.tickStart();
      }
   }

   public static void tickEnd() {
      if (COUNT) {
         HudKeepTime.tickEnd();
      }
   }

   public static void task() {
      tasks++;
   }

   public static void packet(C_03562565<?> packet, Minecraft mc) {
      packets++;
      if (!harmless(packet, mc)) {
         epoch++;
      }
   }

   private static boolean harmless(C_03562565<?> p, Minecraft mc) {
      if (!(p instanceof C_48216712)
         && !(p instanceof C_10010951)
         && !(p instanceof C_27971442)
         && !(p instanceof C_14614014)
         && !(p instanceof C_26036426)
         && !(p instanceof C_23459903)
         && !(p instanceof C_18608044)
         && !(p instanceof C_03408293)
         && !(p instanceof C_78776045)
         && !(p instanceof C_20396934)
         && !(p instanceof C_81132206)
         && !(p instanceof C_53729405)) {
         C_40996800 me = mc.f_28396371;
         if (me == null || me.f_03824457 != null || mc.m_67314413() != me) {
            return false;
         } else if (p instanceof C_42699272 m) {
            return m.m_15683224() != me.m_27036738();
         } else if (p instanceof C_28545193 a) {
            return a.m_97023265() != me.m_27036738();
         } else if (p instanceof C_21829382 e) {
            return e.m_17125344() != me.m_27036738();
         } else if (p instanceof C_44929569 a) {
            return a.m_18157545() != me.m_27036738();
         } else {
            return p instanceof C_70759607 l ? l.m_57710028() == C_20916865.f_34018823 : p instanceof C_97598839;
         }
      } else {
         return true;
      }
   }

   public static void overlayStart(Minecraft mc, C_97866173 overlay, C_84615110 itemRenderer) {
      if (tasks != packets) {
         epoch++;
      }

      tasks = 0;
      packets = 0;
      open = null;
      drawing = comparing && !drawing;
      frame = gpuOn
         && (comparing || rowOn && !pairOff)
         && mc.f_70816363 == null
         && !Replay.active()
         && !Shaders.active()
         && CompatRecorder.full()
         && CompatRecorder.enabled
         && gate(mc, overlay, itemRenderer);
      if (frame) {
         turn.start(epoch, comparing);
      } else {
         epoch++;
      }

      if (COUNT) {
         HudKeepTime.overlayStart();
      }
   }

   public static void overlayEnd() {
      abandon();
      frame = false;
      if (COUNT) {
         HudKeepTime.overlayEnd();
      }
   }

   public static boolean begin(int part, Object object, long number) {
      if (COUNT) {
         HudKeepTime.partStart();
      }

      if (!frame) {
         return false;
      } else {
         abandon();
         HudKeep.Part p = parts[part];
         boolean same = p.epoch == epoch && !p.stale && p.number == number && (p.object == object || object != null && object.equals(p.object));
         if (same && p.live) {
            ran++;
            return false;
         } else if (!same && !turn.records(part)) {
            ran++;
            return false;
         } else {
            boolean batching = GuiBatch.pause();
            if (p.kept == null) {
               p.kept = new KeptDraws();
            }

            String why = same ? null : "changed";
            if (same && !p.kept.valid()) {
               why = "mesh released";
            } else if (same) {
               why = p.kept.mismatch();
            }

            if (why == null) {
               if (comparing && !drawing) {
                  if (p.now == null) {
                     p.now = new KeptDraws();
                  }

                  if (p.now.start()) {
                     open = p;
                     checking = true;
                     moving = null;
                  }

                  GuiBatch.resume(batching);
                  return false;
               }

               if (comparing) {
                  drawn(p, p.kept.drawChecked());
                  used++;
                  return true;
               }

               if (p.kept.draw()) {
                  used++;
                  return true;
               }

               why = "no room";
            }

            if (same) {
               if (COUNT) {
                  reason(p, "again: " + why);
               }

               p.stale = true;
               if (!turn.records(part)) {
                  ran++;
                  GuiBatch.resume(batching);
                  return false;
               }
            }

            if (p.epoch == epoch) {
               if (++p.copies > 3) {
                  live(p, "start state changes");
               }
            } else {
               p.copies = 1;
               p.live = false;
            }

            p.epoch = epoch;
            p.stale = false;
            p.object = object;
            p.number = number;
            if (!p.live && p.kept.start()) {
               open = p;
               checking = false;
               moving = null;
            }

            ran++;
            GuiBatch.resume(batching);
            return false;
         }
      }
   }

   public static boolean recording(int part) {
      return open == parts[part];
   }

   public static void moving(String why) {
      if (open != null) {
         moving = why;
      }
   }

   public static void random() {
      if (open != null) {
         moving = "obfuscated text";
      }
   }

   public static void end(int part) {
      if (COUNT) {
         HudKeepTime.partEnd(part);
      }

      HudKeep.Part p = open;
      if (p != null && p == parts[part]) {
         GuiBatch.end();
         open = null;
         if (checking) {
            check(p);
         } else {
            String why = p.kept.finish();
            if (moving != null) {
               why = moving;
            }

            if (why != null) {
               p.kept.drop();
               live(p, why);
            } else {
               made++;
            }
         }
      }
   }

   public static void recordAgain(int part) {
      HudKeep.Part p = parts[part];
      if (p.epoch == epoch) {
         p.epoch = epoch - 1;
      }
   }

   private static void abandon() {
      HudKeep.Part p = open;
      if (p != null) {
         open = null;
         GuiBatch.end();
         if (!checking) {
            p.kept.drop();
            live(p, "cancelled");
         }
      }
   }

   private static void live(HudKeep.Part p, String why) {
      p.live = true;
      if (COUNT) {
         reason(p, "every frame: " + why);
      }
   }

   private static void reason(HudKeep.Part p, String why) {
      reasons.merge(p.name + " " + why, 1, Integer::sum);
   }

   private static void drawn(HudKeep.Part p, String why) {
      checked++;
      if (why != null) {
         differs(p, "DRAWN WRONG", why);
      }
   }

   private static void differs(HudKeep.Part p, String what, String why) {
      mismatches++;
      String kind = p.name + " " + what + ": " + why.split(":")[0];
      reasons.merge(kind, 1, Integer::sum);
      if (logged.merge(kind, 1, Integer::sum) <= 3) {
         AetherisClient.LOGGER.warn("[hudkeep] check: {} {}: {}", p.name, what, why);
      }
   }

   private static void check(HudKeep.Part p) {
      String why = p.now.finish();
      if (why == null && moving != null) {
         why = moving;
      }

      if (why == null) {
         why = p.kept.compare(p.now);
      }

      checked++;
      if (why != null) {
         differs(p, "DIFFERS", why);
         p.epoch = epoch - 1;
      }
   }

   private static boolean gate(Minecraft mc, C_97866173 overlay, C_84615110 itemRenderer) {
      if (gate == 0 || overlay != gui || overlay.m_20387035() != chat || mc.f_21497584 != font || itemRenderer != items) {
         gui = overlay;
         chat = overlay.m_20387035();
         font = mc.f_21497584;
         items = itemRenderer;
         epoch++;
         String other = other(mc);
         gate = other == null ? 1 : 2;
         if (String.valueOf(other).equals(said)) {
            return gate == 1;
         }

         said = String.valueOf(other);
         if (other == null) {
            AetherisClient.LOGGER.info("[hudkeep] on: only known mixins on the overlay, chat, text and item drawing{}", CHECK ? " (check mode)" : "");
         } else {
            AetherisClient.LOGGER.info("[hudkeep] off: {}", other);
         }
      }

      return gate == 1;
   }

   private static String other(Minecraft mc) {
      if (!Opt.enabled("fontbatch")) {
         return "opt fontbatch is off (obfuscated text would not be noticed)";
      } else if (!FontGate.OPEN) {
         return "text is not kept (see [font])";
      } else if (mc.f_28235293 != gui || gui.getClass() != C_97866173.class) {
         return "the overlay is " + mc.f_28235293.getClass().getName();
      } else if (chat.getClass() != C_51094326.class) {
         return "the chat is " + chat.getClass().getName();
      } else if (font.getClass() != C_23014920.class) {
         return "the font is " + font.getClass().getName();
      } else if (items.getClass() != C_84615110.class) {
         return "the item drawing is " + items.getClass().getName();
      } else {
         try {
            StringBuilder unknown = new StringBuilder();

            for (Class<?> c : HudKeepMixins.CLASSES) {
               for (IMixinInfo mixin : MixinTargets.on(c)) {
                  String name = mixin.getClassName().replace('/', '.');
                  if (!HudKeepMixins.KNOWN.contains(name)) {
                     unknown.append(unknown.length() == 0 ? "unknown mixins: " : ", ").append(name).append(" on ").append(c.getName());
                  }
               }
            }

            return unknown.length() == 0 ? null : unknown.toString();
         } catch (Throwable var7) {
            return "mixin class info not readable (" + var7 + ")";
         }
      }
   }

   public static boolean keeps() {
      return gpuOn && gate == 1;
   }

   public static boolean comparing() {
      return comparing;
   }

   public static void compare(boolean on) {
      comparing = CHECK && (on || CHECK_ALL);
      mismatches = 0L;
      checked = 0L;
      used = 0L;
      reasons.clear();
      logged.clear();
   }

   public static long[] compared() {
      return new long[]{used, checked, mismatches};
   }

   public static String reasons() {
      return reasons.toString();
   }

   public static void pair(boolean on) {
      pairOff = !on;
   }

   public static String finishRow() {
      String f = "," + (rowOn && gate == 1 ? 1 : 0) + "," + used + "," + made + "," + ran + "," + checked + "," + mismatches + HudKeepTime.finishRow();
      mismatches = 0L;
      checked = 0L;
      ran = 0L;
      made = 0L;
      used = 0L;
      row = row + 1 & 7;
      if (AB) {
         rowOn = (150 & 1 << row) != 0;
      }

      if (row == 0 && !reasons.isEmpty()) {
         AetherisClient.LOGGER.info("[hudkeep] last 8 rows: {}; copies {}", reasons, sizes());
         reasons.clear();
      }

      return f;
   }

   private static String sizes() {
      StringBuilder s = new StringBuilder();

      for (HudKeep.Part p : parts) {
         if (p.kept != null && p.kept.valid()) {
            s.append(s.length() > 0 ? ", " : "").append(p.name).append(' ').append(p.kept.draws()).append(" draws ").append(p.kept.bytes()).append(" bytes");
         }
      }

      return s.toString();
   }

   static {
      for (int i = 0; i < parts.length; i++) {
         parts[i] = new HudKeep.Part(NAMES[i]);
      }
   }

   private static final class Part {
      final String name;
      KeptDraws kept;
      int epoch = -1;
      boolean live;
      boolean stale;
      Object object;
      long number;
      int copies;
      KeptDraws now;

      Part(String name) {
         this.name = name;
      }
   }
}
