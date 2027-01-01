package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_72624737;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_72624737.C_57654234;

public final class SceneTagRounds {
   private static final String[] KINDS = new String[]{
      "player's name",
      "stand's name",
      "line under the name",
      "without a team",
      "hidden by its team",
      "out of reach",
      "nobody's name shown (F1)",
      "body hidden behind blocks",
      "other text",
      "other text between two ticks",
      "other team colour",
      "Nick Hider's name",
      "other darkness of the box",
      "no box",
      "text shadow (the client draws)",
      "kept and other tags mixed"
   };
   private static final int PLAYER = 0;
   private static final int STAND = 1;
   private static final int LINE = 2;
   private static final int ALONE = 3;
   private static final int HIDDEN = 4;
   private static final int FAR = 5;
   private static final int F1 = 6;
   private static final int BEHIND = 7;
   private static final int TEXT = 8;
   private static final int BETWEEN = 9;
   private static final int COLOUR = 10;
   private static final int NICK = 11;
   private static final int DARK = 12;
   private static final int NO_BOX = 13;
   private static final int SHADOW = 14;
   private static final int MIXED = 15;
   private static final int MAX = 64;
   private static final int[][] SEEN = new int[64][KINDS.length];
   private static int round = -1;
   private static final Map<C_42232651, String> said = new WeakHashMap<>();
   private static final Map<C_42232651, String> colours = new WeakHashMap<>();
   private static boolean ticked;

   private SceneTagRounds() {
   }

   public static void tick(int now) {
      if (now < 64) {
         round = now;
      }

      ticked = true;
   }

   static void frame(boolean usable) {
      if (round >= 0) {
         int[] n = SEEN[round];
         float box = Features.NAMETAGS.backgroundAlpha();
         n[12] += usable && box != 0.25F && box > 0.0F ? 1 : 0;
         n[13] += usable && box <= 0.0F ? 1 : 0;
         n[14] += !usable && Features.NAMETAGS.shadow() ? 1 : 0;
      }
   }

   static void frameEnds(int kept, int others) {
      ticked = false;
      if (round >= 0 && kept > 0 && others > 0) {
         SEEN[round][15]++;
      }
   }

   static void compared(TickScene.Slot s, int tags) {
      if (round >= 0) {
         int[] n = SEEN[round];
         if (tags == 0) {
            nothing(s, n);
         } else {
            n[s.player != null ? 0 : 1]++;
            n[2] += tags > 1 ? 1 : 0;
            n[7] += SceneTags.bodyHidden(s) ? 1 : 0;
            String text = SceneTags.textOf(s);
            String old = said.put(s.e, text);
            if (old != null && !old.equals(text)) {
               n[8]++;
               n[9] += ticked ? 0 : 1;
            }

            n[11] += Features.NICK_HIDER.isEnabled() && text.contains(Features.NICK_HIDER.nick.get()) ? 1 : 0;
            if (s.player != null) {
               team(s, n);
            }
         }
      }
   }

   private static void team(TickScene.Slot s, int[] n) {
      C_72624737 t = s.player.m_00786958();
      n[3] += t == null ? 1 : 0;
      String now = t instanceof C_97595263 ? ((C_97595263)t).m_92719207() : "";
      String old = colours.put(s.e, now);
      n[10] += old != null && !old.equals(now) ? 1 : 0;
   }

   private static void nothing(TickScene.Slot s, int[] n) {
      if (s.player != null) {
         C_72624737 t = s.player.m_00786958();
         if (s.e.m_10588239(Minecraft.m_20213497().m_64046137().f_95552023) >= 4096.0) {
            n[5]++;
         } else if (t != null && t.m_57369594() != C_57654234.f_06524193) {
            n[4]++;
         } else if (t == null && !Minecraft.m_28306370()) {
            n[6]++;
         }
      }
   }

   static void report() {
      if (round >= 0) {
         int whole = 0;

         for (int r = 0; r < round; r++) {
            StringBuilder b = new StringBuilder();
            List<String> missing = new ArrayList<>();

            for (int i = 0; i < KINDS.length; i++) {
               b.append(i == 0 ? "" : ", ").append(KINDS[i]).append(' ').append(SEEN[r][i]);
               if (SEEN[r][i] == 0) {
                  missing.add(KINDS[i]);
               }
            }

            AetherisClient.LOGGER.info("[tickscene] name tags round {}: {}", r + 1, b);
            if (missing.isEmpty()) {
               whole++;
            } else {
               AetherisClient.LOGGER.warn("[tickscene] name tags round {}: did not happen: {}", r + 1, String.join(", ", missing));
            }
         }

         AetherisClient.LOGGER.info("[tickscene] name tags rounds: {} complete, {} of them with everything", round, whole);
      }
   }
}
