package dev.aetheris.mc189.perf.gui;

import dev.aetheris.mc189.perf.vertex.QuadWords;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class GuiBatch {
   private static final float UV = 0.00390625F;
   public static boolean enabled = true;
   private static boolean active;
   private static boolean open;
   private static boolean flushing;
   private static boolean inOverlay;
   private static int overlayDraws;
   private static int batchedQuads;
   private static int lastOverlayDraws = -1;
   private static int lastBatchedQuads = -1;

   private GuiBatch() {
   }

   public static void begin() {
      if (open) {
         flush();
      }

      active = enabled;
   }

   public static void end() {
      active = false;
      if (open) {
         flush();
      }
   }

   static boolean pause() {
      boolean was = active;
      end();
      return was;
   }

   static void resume(boolean was) {
      active = was;
   }

   public static boolean quad(int x, int y, int u, int v, int w, int h, float z) {
      if (!active) {
         return false;
      } else {
         C_93396801 wr = C_96603444.m_23865043().m_74061400();
         if (!open) {
            wr.m_90389466(7, C_90362304.f_42968381);
            open = true;
         }

         batchedQuads++;
         if (QuadWords.icon(wr, x, y, x + w, y + h, z, (u + 0) * 0.00390625F, (v + 0) * 0.00390625F, (u + w) * 0.00390625F, (v + h) * 0.00390625F)) {
            return true;
         } else {
            wr.m_07150154(x + 0, y + h, z).m_37170459((u + 0) * 0.00390625F, (v + h) * 0.00390625F).m_27858740();
            wr.m_07150154(x + w, y + h, z).m_37170459((u + w) * 0.00390625F, (v + h) * 0.00390625F).m_27858740();
            wr.m_07150154(x + w, y + 0, z).m_37170459((u + w) * 0.00390625F, (v + 0) * 0.00390625F).m_27858740();
            wr.m_07150154(x + 0, y + 0, z).m_37170459((u + 0) * 0.00390625F, (v + 0) * 0.00390625F).m_27858740();
            if (QuadWords.CHECK) {
               QuadWords.iconWritten(wr);
            }

            return true;
         }
      }
   }

   public static void beforeBegin() {
      if (inOverlay) {
         overlayDraws++;
      }

      if (open && !flushing) {
         flush();
      }
   }

   private static void flush() {
      flushing = true;
      open = false;

      try {
         C_96603444.m_23865043().m_70070273();
      } finally {
         flushing = false;
      }
   }

   public static void overlayStart() {
      if (active || open) {
         end();
      }

      inOverlay = true;
      overlayDraws = 0;
      batchedQuads = 0;
   }

   public static void overlayEnd() {
      if (active || open) {
         end();
      }

      inOverlay = false;
      lastOverlayDraws = overlayDraws;
      lastBatchedQuads = batchedQuads;
   }

   public static int lastOverlayDraws() {
      return lastOverlayDraws;
   }

   public static int lastBatchedQuads() {
      return lastBatchedQuads;
   }
}
