package dev.aetheris.mc1710.perf.chunks;

import dev.aetheris.mc1710.perf.Opt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_68333747;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ChunkList {
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.chunkListCheck");
   public static boolean abOff;
   public static final boolean ENABLED = Opt.enabled("chunklist");
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final int LAYERS = 2;
   private static final C_68333747[][] LISTS = new C_68333747[2][];
   private static C_68333747[] source;
   private static boolean dirty = true;
   private static boolean empty0;
   private static boolean empty1;
   private static long rebuilds;
   private static long checks;
   private static long mismatches;
   private static long lastReport;

   private ChunkList() {
   }

   public static void markDirty() {
      dirty = true;
   }

   public static void before(boolean[] layerEmpty) {
      empty0 = layerEmpty[0];
      empty1 = layerEmpty[1];
   }

   public static void after(boolean[] layerEmpty) {
      if (layerEmpty[0] != empty0 || layerEmpty[1] != empty1) {
         dirty = true;
      }
   }

   public static C_68333747[] forLayer(C_68333747[] sorted, int layer) {
      if (layer >= 0 && layer < 2) {
         if (dirty || sorted != source) {
            for (int l = 0; l < 2; l++) {
               LISTS[l] = build(sorted, l);
            }

            source = sorted;
            dirty = false;
            rebuilds++;
         } else if (CHECK) {
            check(sorted, layer);
         }

         return LISTS[layer];
      } else {
         return null;
      }
   }

   private static C_68333747[] build(C_68333747[] sorted, int layer) {
      List<C_68333747> out = new ArrayList<>(sorted.length / 2);

      for (C_68333747 chunk : sorted) {
         if (!chunk.f_73431419[layer]) {
            out.add(chunk);
         }
      }

      return out.toArray(new C_68333747[0]);
   }

   private static void check(C_68333747[] sorted, int layer) {
      C_68333747[] expected = build(sorted, layer);
      C_68333747[] kept = LISTS[layer];
      boolean same = expected.length == kept.length;

      for (int i = 0; same && i < expected.length; i++) {
         same = expected[i] == kept[i];
      }

      checks++;
      if (!same) {
         mismatches++;
      }

      long now = System.nanoTime();
      if (now - lastReport > 10000000000L) {
         lastReport = now;
         LOGGER.info("[chunklist] check: {} lists compared, {} differed, {} rebuilds", checks, mismatches, rebuilds);
      }
   }
}
