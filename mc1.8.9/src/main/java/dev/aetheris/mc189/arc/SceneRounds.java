package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;

public final class SceneRounds {
   private static final String[] KINDS = new String[]{
      "sneaks",
      "spectator",
      "rides",
      "dies",
      "hurt",
      "burns",
      "invisible",
      "swings",
      "sleeps",
      "enchanted armour",
      "dyed armour",
      "plain armour",
      "no armour",
      "enchanted item",
      "plain item",
      "teleported",
      "in the viewer's team",
      "slim arms",
      "cape",
      "uses an item",
      "stand turns",
      "stand with a head"
   };
   private static final List<String> TODAY = List.of("spectator", "burns", "invisible", "sleeps");
   private static final int FIRST = 0;
   private static final int BEHIND = 1;
   private static final int FRONT = 2;
   private static final int RELOADED = 3;
   private static final int DEAD = 4;
   private static final int RISEN = 5;
   private static final int ELSEWHERE = 6;
   private static final int BACK = 7;
   private static final String[] VIEWER = new String[]{
      "first person", "camera behind", "camera in front", "after the reload", "dead", "after the death", "another dimension", "back from there"
   };
   private static final int MAX = 64;
   private static final int[][] SEEN = new int[64][KINDS.length];
   private static final int[][] COMPARED = new int[64][KINDS.length];
   private static final int[][] WHERE = new int[64][VIEWER.length];
   private static final int[][] COMPARED_THERE = new int[64][VIEWER.length];
   private static int round = -1;
   private static int last;
   private static int where;

   private SceneRounds() {
   }

   public static void tick(Minecraft mc, int now, boolean begins) {
      if (now < 64 && mc.f_26407825 != null && mc.f_28396371 != null) {
         round = now;
         if (begins) {
            last = 0;
         }

         boolean dead = mc.f_28396371.f_42219270 || mc.f_28396371.m_09697920() <= 0.0F;
         boolean elsewhere = mc.f_26407825.f_00524883.m_94051470() != 0;
         if (where == 4 && !dead) {
            last = 5;
         } else if (where == 6 && !elsewhere) {
            last = 7;
         }

         int view = mc.f_58088711.f_33865429;
         where = elsewhere ? 6 : (dead ? 4 : (view == 1 ? 1 : (view == 2 ? 2 : last)));
         WHERE[now][where]++;

         for (C_42232651 e : mc.f_26407825.f_97717459) {
            if (e != mc.f_28396371) {
               count(e, SEEN[now]);
            }
         }
      }
   }

   public static void reloaded() {
      last = 3;
   }

   static void compared(C_42232651 e) {
      if (round >= 0) {
         count(e, COMPARED[round]);
         COMPARED_THERE[round][where]++;
      }
   }

   private static void count(C_42232651 e, int[] n) {
      if (e instanceof C_40996800 p) {
         player(p, n);
      } else if (e instanceof C_32974152 a) {
         n[20] += a.f_80130373 != a.f_74900774 ? 1 : 0;
         n[21] += a.m_92665564(4) != null ? 1 : 0;
      }
   }

   private static void player(C_40996800 p, int[] n) {
      n[0] += p.m_40164672() ? 1 : 0;
      n[2] += p.f_03824457 != null ? 1 : 0;
      n[3] += p.f_74213954 > 0 ? 1 : 0;
      n[4] += p.f_51635995 > 0 ? 1 : 0;
      n[5] += p.m_52552341() ? 1 : 0;
      n[6] += p.m_69151229() ? 1 : 0;
      n[7] += p.f_02492148 ? 1 : 0;
      n[8] += p.m_18110524() ? 1 : 0;
      armour(p, n);
      C_88708284 held = p.m_68650840();
      if (held != null) {
         n[held.m_37020759() ? 13 : 14]++;
      }

      n[15] += Math.abs(p.f_78826675 - p.f_09368719) > 2.0 ? 1 : 0;
      n[16] += p.m_49692479(Minecraft.m_20213497().f_28396371) ? 1 : 0;
      n[19] += p.m_14571956() ? 1 : 0;
      if (p instanceof C_23527099 c) {
         n[1] += c.m_13836848() ? 1 : 0;
         n[17] += "slim".equals(c.m_63406370()) ? 1 : 0;
         n[18] += c.m_73214921() != null ? 1 : 0;
      }
   }

   private static void armour(C_74425583 p, int[] n) {
      boolean any = false;
      boolean enchanted = false;
      boolean dyed = false;
      boolean plain = false;

      for (int i = 1; i <= 4; i++) {
         C_88708284 st = p.m_92665564(i);
         if (st != null && st.m_23235460() instanceof C_97645581 armour) {
            any = true;
            enchanted |= st.m_37020759();
            dyed |= armour.m_12416499(st);
            plain |= !st.m_37020759() && !armour.m_12416499(st);
         }
      }

      n[9] += enchanted ? 1 : 0;
      n[10] += dyed ? 1 : 0;
      n[11] += plain ? 1 : 0;
      n[12] += any ? 0 : 1;
   }

   static void report() {
      if (round >= 0) {
         int whole = 0;

         for (int r = 0; r < round; r++) {
            List<String> missing = new ArrayList<>();
            String kinds = line(KINDS, SEEN[r], COMPARED[r], missing);
            String viewer = line(VIEWER, WHERE[r], COMPARED_THERE[r], missing);
            AetherisClient.LOGGER.info("[tickscene] check round {}: entity ticks/comparisons: {}", r + 1, kinds);
            AetherisClient.LOGGER.info("[tickscene] check round {}: viewer's ticks/comparisons: {}", r + 1, viewer);
            if (missing.isEmpty()) {
               whole++;
            } else {
               AetherisClient.LOGGER.warn("[tickscene] check round {}: did not happen: {}", r + 1, String.join(", ", missing));
            }
         }

         AetherisClient.LOGGER.info("[tickscene] check rounds: {} complete, {} of them with every event", round, whole);
      }
   }

   private static String line(String[] names, int[] happened, int[] compared, List<String> missing) {
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < names.length; i++) {
         b.append(i == 0 ? "" : ", ").append(names[i]).append(' ').append(happened[i]).append('/').append(compared[i]);
         if (happened[i] == 0) {
            missing.add(names[i]);
         } else if (compared[i] == 0 && !TODAY.contains(names[i]) && !names[i].equals(VIEWER[6])) {
            missing.add(names[i] + " (happened, not compared)");
         }
      }

      return b.toString();
   }
}
