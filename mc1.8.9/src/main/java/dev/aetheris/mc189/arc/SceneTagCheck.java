package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.unmapped.C_32232284;

public final class SceneTagCheck {
   static final boolean ON = TickScene.CHECK;
   static final int PACKET = 0;
   static final int TEAM = 1;
   static final int SCORE = 2;
   static final int NICK = 3;
   static final int GUI = 4;
   static final int ORDER = 5;
   static final int PLACE = 6;
   private static final String[] FAULTS = new String[]{"packet", "team", "score", "nick", "gui", "order", "place"};
   private static final String ASKED = System.getProperty("aetheris.diag.tickSceneTagFault", "");
   private static final int[] MADE = made();
   private static final boolean FAULTY = ON && MADE.length > 0;
   private static final int WITH = 400;
   private static final int WITHOUT = 100;
   private static int fault = -1;
   private static int frame;
   private static final long[] found = new long[FAULTS.length];
   private static long compared;
   private static long differences;
   private static long orders;
   private static long mostKept;
   private static long here;
   private static int logged;
   private static final BitSet drawn = new BitSet();
   private static long lastKey;
   private static String wrong;

   private SceneTagCheck() {
   }

   private static int[] made() {
      List<String> names = Arrays.asList(ASKED.split(","));
      return IntStream.range(0, FAULTS.length).filter(i -> ASKED.equals("all") || names.contains(FAULTS[i])).toArray();
   }

   static boolean faulty(int what) {
      return FAULTY && fault == what;
   }

   static void frame() {
      if (FAULTY) {
         int at = frame++ % 500;
         if (at == 0) {
            fault = MADE[frame / 500 % MADE.length];
         } else if (at == 400) {
            fault = -1;
            SceneTags.changedAll();
         }
      }
   }

   static void kept(int tags) {
      mostKept = Math.max(mostKept, (long)tags);
   }

   static void entity(C_32232284 rm, TickScene.Slot s, double x, double y, double z) {
      String what = SceneTags.compare(rm, s, x, y, z);
      int tags = SceneTags.tagsOf(s);
      compared = compared + Math.max(0, tags);
      if (what != null) {
         differs(s.e.getClass().getSimpleName() + " " + s.e.m_27036738() + ": " + what);
      }

      if (tags >= 0) {
         SceneTagRounds.compared(s, tags);
      }
   }

   private static void differs(String what) {
      if (fault >= 0) {
         found[fault]++;
      } else {
         differences++;
         if (logged++ < 20) {
            AetherisClient.LOGGER.warn("[tickscene] name tags check: {}", what);
         }
      }
   }

   public static void drawnHere() {
      here++;
   }

   public static void begin() {
      drawn.clear();
      lastKey = Long.MAX_VALUE;
      wrong = null;
   }

   public static void draws(float distance, int serial) {
      long key = (long)Float.floatToIntBits(distance) << 32 | serial;
      if (key >= lastKey) {
         wrong = "order";
      }

      lastKey = key;
      if (drawn.get(serial)) {
         wrong = "drawn twice";
      }

      drawn.set(serial);
   }

   public static void end(int met, int others) {
      orders++;
      SceneTagRounds.frameEnds(met - others, others);
      if (wrong == null && (drawn.cardinality() != met || drawn.length() != met)) {
         wrong = drawn.cardinality() + " of " + met + " drawn";
      }

      if (wrong != null) {
         differs("all tags of the frame: " + wrong);
      }
   }

   static void report() {
      if (ON) {
         AetherisClient.LOGGER
            .info(
               "[tickscene] name tags check: {} tags compared, {} frames' orders, {} differences, at most {} kept, {} drawn by the client after all",
               compared,
               orders,
               differences,
               mostKept,
               here
            );
         if (FAULTY) {
            for (int i : MADE) {
               AetherisClient.LOGGER.info("[tickscene] name tags check: fault {}: {}", FAULTS[i], found[i] > 0L ? "found " + found[i] + " times" : "NOT FOUND");
            }
         }

         SceneTagRounds.report();
      }
   }

   static long differences() {
      return differences;
   }

   static long compared() {
      return compared;
   }
}
