package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.perf.Opt;

public final class PacketMode {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.packetAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.packetCheck");
   public static final boolean PAIR = "entitypacket".equals(System.getProperty("aetheris.abshot.opt"));
   public static final boolean TRACE = AB || CHECK || PAIR;
   private static final boolean ON = Opt.enabled("entitypacket") && !Opt.vkFrameRequested();
   static boolean bypass;
   private static int row;
   public static long packets;
   public static long groups;
   public static long instances;
   public static long singles;
   public static long hits;
   public static long misses;
   public static long checks;
   public static long errors;

   private PacketMode() {
   }

   public static boolean enabled() {
      return ON && !bypass && (!AB || (150 & 1 << row) != 0);
   }

   public static String finish() {
      String fields = ","
         + (enabled() ? 1 : 0)
         + ","
         + packets
         + ","
         + groups
         + ","
         + instances
         + ","
         + singles
         + ","
         + hits
         + ","
         + misses
         + ","
         + checks
         + ","
         + errors
         + ","
         + (CHECK ? 1 : 0);
      row = row + 1 & 7;
      return fields;
   }
}
