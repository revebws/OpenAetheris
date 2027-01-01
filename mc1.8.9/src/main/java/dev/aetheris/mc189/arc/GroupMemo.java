package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;

public final class GroupMemo {
   public static final boolean ON = CaptureFast.ON && Opt.enabled("groupmemo");
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.groupMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.groupMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   static boolean on = ON && !AB;
   private static boolean rowOn = !AB;
   private static boolean pairOn = true;
   private static int row;
   static long hits;
   static long misses;
   private static long mismatches;
   private static int logged;

   private GroupMemo() {
   }

   static void check(InstanceGroups.Group kept, int model, int texture, int flags) {
      InstanceGroups.Group g = InstanceGroups.lookup(model, texture, flags);
      if (g != kept) {
         mismatches++;
         if (logged < 20) {
            logged++;
            AetherisClient.LOGGER.warn("[groupmemo] check: kept group differs for model {} texture {} flags {}", model, texture, flags);
         }
      }
   }

   public static void pair(boolean on) {
      pairOn = on;
      GroupMemo.on = ON && rowOn && pairOn;
   }

   public static String finishRow() {
      String f = "," + (on ? 1 : 0) + "," + hits + "," + misses + "," + mismatches;
      hits = 0L;
      misses = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 >>> row & 1) != 0;
         on = ON && rowOn && pairOn;
      }

      return f;
   }

   public static final class Groups {
      InstanceGroups.Group[] groups = new InstanceGroups.Group[16];
      int epoch = -1;
   }

   public interface Holder {
      GroupMemo.Groups aetheris$groupMemo();
   }
}
