package dev.aetheris.mc189.perf.render;

import dev.aetheris.mc189.AetherisClient;
import java.util.Map;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;

public final class RenderMemo {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.renderMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.renderMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   private static final LongAdder HITS = new LongAdder();
   private static final LongAdder MISSES = new LongAdder();
   private static final LongAdder MISMATCHES = new LongAdder();
   private static boolean rowOn = !AB;
   private static int row;
   private static int missLogs;

   private RenderMemo() {
   }

   public static Object player(Map<?, ?> skinMap, Object skinType, C_42232651 player) {
      if (!rowOn) {
         return skinMap.get(skinType);
      } else {
         RenderMemo.Holder h = (RenderMemo.Holder)player;
         if (h.aetheris$renderOwner() == skinMap && h.aetheris$renderKey() == skinType) {
            Object kept = h.aetheris$render();
            if (COUNT) {
               HITS.increment();
               if (CHECK && skinMap.get(skinType) != kept) {
                  MISMATCHES.increment();
               }
            }

            return kept;
         } else {
            if (COUNT) {
               MISSES.increment();
               if (CHECK) {
                  logMiss(h, skinMap, skinType, player);
               }
            }

            Object r = skinMap.get(skinType);
            h.aetheris$keepRender(skinMap, skinType, r);
            return r;
         }
      }
   }

   public static <T extends C_42232651> C_53593123<T> byClass(C_32232284 rm, Class<? extends C_42232651> cls, C_42232651 entity) {
      if (!rowOn) {
         return rm.m_50518716(cls);
      } else {
         RenderMemo.Holder h = (RenderMemo.Holder)entity;
         if (h.aetheris$renderOwner() == rm && h.aetheris$renderKey() == cls) {
            C_53593123<T> kept = (C_53593123<T>)h.aetheris$render();
            if (COUNT) {
               HITS.increment();
               if (CHECK && rm.m_50518716(cls) != kept) {
                  MISMATCHES.increment();
               }
            }

            return kept;
         } else {
            if (COUNT) {
               MISSES.increment();
               if (CHECK) {
                  logMiss(h, rm, cls, entity);
               }
            }

            C_53593123<T> r = rm.m_50518716(cls);
            if (r != null) {
               h.aetheris$keepRender(rm, cls, r);
            }

            return r;
         }
      }
   }

   private static void logMiss(RenderMemo.Holder h, Object owner, Object key, C_42232651 entity) {
      Object oldOwner = h.aetheris$renderOwner();
      if (oldOwner != null && missLogs < 20) {
         missLogs++;
         Object oldKey = h.aetheris$renderKey();
         AetherisClient.LOGGER
            .info(
               "[rendermemo] miss {} #{}: owner {} ({} -> {}), key {} -> {} (equal {}), thread {}",
               entity.getClass().getSimpleName(),
               entity.m_27036738(),
               oldOwner == owner ? "same" : "changed",
               System.identityHashCode(oldOwner),
               System.identityHashCode(owner),
               oldKey + "@" + System.identityHashCode(oldKey),
               key + "@" + System.identityHashCode(key),
               oldKey != null && oldKey.equals(key),
               Thread.currentThread().getName()
            );
      }
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + HITS.sumThenReset() + "," + MISSES.sumThenReset() + "," + MISMATCHES.sumThenReset();
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }

   public interface Holder {
      Object aetheris$renderOwner();

      Object aetheris$renderKey();

      Object aetheris$render();

      void aetheris$keepRender(Object var1, Object var2, Object var3);
   }
}
