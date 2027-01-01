package dev.aetheris.mc189.perf.frame;

import java.util.UUID;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;

public final class SpecMemo {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.specMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.specMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   public static boolean acrossFrames = !"false".equalsIgnoreCase(System.getProperty("aetheris.specmemo.acrossFrames"));
   private static int version = -1;
   private static int serial;
   private static int frame;
   private static boolean rowOn = !AB;
   private static int row;
   private static long hits;
   private static long lookups;
   private static long mismatches;

   private SpecMemo() {
   }

   public static void beginFrame() {
      int s = serial + 1;
      serial = s == 0 ? 1 : s;
      frame = rowOn ? serial : 0;
   }

   public static void endFrame() {
      frame = 0;
   }

   public static int frame() {
      return frame;
   }

   public static int keepKey() {
      return acrossFrames ? version : frame;
   }

   public static void listChanged() {
      version = version == Integer.MIN_VALUE ? -1 : version - 1;
   }

   public static C_97147141 hit(C_97147141 kept, C_88014908 handler, UUID id) {
      if (COUNT) {
         hits++;
         if (CHECK && handler.m_00890679(id) != kept) {
            mismatches++;
         }
      }

      return kept;
   }

   public static void lookup() {
      if (COUNT) {
         lookups++;
      }
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + hits + "," + lookups + "," + mismatches;
      mismatches = 0L;
      lookups = 0L;
      hits = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }
}
