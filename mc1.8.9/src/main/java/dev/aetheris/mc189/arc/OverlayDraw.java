package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;

public final class OverlayDraw {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.overlayDrawAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.overlayDrawCheck");
   public static final boolean COUNT = AB || CHECK;
   public static final boolean ON = Opt.enabled("overlaydraw");
   private static final boolean ASKED = Boolean.getBoolean("aetheris.opt.overlaydraw");
   private static boolean usable;
   static boolean live;
   private static boolean rowOn = !AB;
   private static boolean pairOn = true;
   private static int row;
   static long paired;
   static long derived;
   static long aborts;
   static long checked;
   static long mismatches;
   private static int logged;

   private OverlayDraw() {
   }

   static boolean start(ArcEntity a) {
      String why = !ON
         ? null
         : (
            !a.paired()
               ? "the renderer does not draw paired models"
               : (
                  !CaptureFast.ON
                     ? "opt capfast is off"
                     : (
                        RingDirect.ON
                           ? "opt ringdirect is on"
                           : (
                              EntitySort.ON
                                 ? "opt entitysort is on"
                                 : (
                                    ModelDirect.CHECK
                                       ? "modelDirectCheck is on"
                                       : (
                                          CompatRecorder.deferAvailable() && !ASKED && !AB && !CHECK
                                             ? "integrated GPU (-Daetheris.opt.overlaydraw=true turns it on)"
                                             : null
                                       )
                                 )
                           )
                     )
               )
         );
      usable = ON && why == null;
      if (ON) {
         AetherisClient.LOGGER.info("[overlaydraw] {}", usable ? "on" : "off: " + why);
      }

      apply();
      return usable;
   }

   public static void pair(boolean on) {
      pairOn = on;
      apply();
   }

   private static void apply() {
      live = usable && rowOn && pairOn;
   }

   static void unpaired(String what) {
      aborts++;
      if (logged < 8) {
         logged++;
         AetherisClient.LOGGER.warn("[overlaydraw] not paired, recorded the vanilla way: {}", what);
      }
   }

   static void mismatch(String what) {
      mismatches++;
      if (logged < 8) {
         logged++;
         AetherisClient.LOGGER.warn("[overlaydraw] check: {}", what);
      }
   }

   public static String finishRow() {
      String s = "," + (live ? 1 : 0) + "," + paired + "," + derived + "," + aborts + "," + checked + "," + mismatches;
      paired = 0L;
      derived = 0L;
      aborts = 0L;
      checked = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 >>> row & 1) != 0;
         apply();
      }

      return s;
   }

   public static String header() {
      return ",overlay_draw,od_paired,od_derived,od_aborts,od_checked,od_mismatches";
   }

   static void checkPass(InstanceGroups.Group[] used, int size) {
      int[] rec = new int[16];

      for (int i = 0; i < size; i++) {
         InstanceGroups.Group g = used[i];
         if (g.base != null) {
            InstanceGroups.Group b = (InstanceGroups.Group)g.base;
            int j = 0;
            boolean bad = false;

            for (int k = 0; k < b.count && !bad; k++) {
               InstanceGroups.read(b, k, rec, 0);
               if ((rec[15] & 4) != 0) {
                  rec[15] &= -5;
                  checked++;
                  if (j >= g.shadowCount) {
                     mismatch("group " + g.model + ": more paired base records than overlay records (" + g.shadowCount + ")");
                     bad = true;
                     break;
                  }

                  for (int w = 0; w < 16; w++) {
                     if (rec[w] != g.shadow[j * 16 + w]) {
                        mismatch("group " + g.model + " instance " + j + " word " + w + ": base " + rec[w] + ", overlay " + g.shadow[j * 16 + w]);
                        bad = true;
                        break;
                     }
                  }

                  j++;
               }
            }

            if (!bad && j != g.shadowCount) {
               mismatch("group " + g.model + ": " + j + " paired base records, " + g.shadowCount + " overlay records");
            }

            g.shadowCount = 0;
         }
      }
   }
}
