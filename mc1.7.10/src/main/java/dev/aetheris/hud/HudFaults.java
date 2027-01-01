package dev.aetheris.hud;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class HudFaults {
   static final long NOTE_NANOS = 8000000000L;
   private static final Map<HudItem, Long> OUT = new IdentityHashMap<>();

   private HudFaults() {
   }

   public static boolean isOut(HudItem item) {
      return !OUT.isEmpty() && OUT.containsKey(item);
   }

   public static void leaveOut(HudItem item) {
      OUT.putIfAbsent(item, 0L);
   }

   public static String note(HudItem item, long nanoTime) {
      Long since = OUT.isEmpty() ? null : OUT.get(item);
      if (since == null) {
         return null;
      } else {
         if (since == 0L) {
            OUT.put(item, since = nanoTime == 0L ? 1L : nanoTime);
         }

         return nanoTime - since < 8000000000L ? item.getName() + " had an error. It is off until you restart the game." : null;
      }
   }

   public static List<String> names() {
      List<String> names = new ArrayList<>();

      for (HudItem item : OUT.keySet()) {
         names.add(item.getName());
      }

      return names;
   }

   public static void clear() {
      OUT.clear();
   }
}
