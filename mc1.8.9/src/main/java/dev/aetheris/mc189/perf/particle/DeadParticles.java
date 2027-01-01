package dev.aetheris.mc189.perf.particle;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.TickCost;
import dev.aetheris.mc189.perf.Opt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_47540058;

public final class DeadParticles {
   public static final boolean ORDER = Opt.enabled("deadorder");
   private static final int FEW = 8;
   private static final boolean SWITCHED = TickCost.switched("deadorder");
   private static boolean on = true;
   private static boolean twice;
   private static boolean check = Boolean.getBoolean("aetheris.diag.deadOrderCheck");
   private static long ordered;
   private static long leftOver;
   private static long removed;
   private static long mismatches;
   private static boolean fault;

   private DeadParticles() {
   }

   public static void pair(boolean use) {
      on = use;
   }

   public static void added(C_47540058 fx) {
      if (((DeadParticles.Added)fx).aetheris$addedBefore() && !twice) {
         twice = true;
         AetherisClient.LOGGER.info("[deadorder] off, dead particles are looked up by id: a {} was added a second time", fx.getClass().getName());
      }
   }

   public static boolean remove(List<C_47540058> list, Collection<?> dead) {
      List<C_47540058> vanilla = null;
      if (check) {
         vanilla = new ArrayList<>(list);
         vanilla.removeAll(dead);
      }

      long t0 = TickCost.begin();
      boolean changed = on && !twice && TickCost.use(ORDER, SWITCHED) ? inOrder(list, dead) : byId(list, dead);
      TickCost.end(TickCost.Item.DEAD_PARTICLES, t0);
      if (vanilla != null) {
         compare(list, vanilla);
      }

      return changed;
   }

   static boolean inOrder(List<C_47540058> list, Collection<?> dead) {
      int n = dead.size();
      if (n == 0) {
         return false;
      } else {
         DeadParticles.Walk walk = new DeadParticles.Walk(dead.toArray(), fault ? n - 1 : n);
         boolean changed = list.removeIf(walk);
         ordered++;
         removed = removed + walk.next;
         if (walk.next < walk.end) {
            leftOver++;
            changed |= byId(list, dead);
         }

         return changed;
      }
   }

   static boolean byId(List<C_47540058> list, Collection<?> dead) {
      int n = dead.size();
      if (n < 8) {
         return list.removeAll(dead);
      } else {
         int[] ids = new int[n];
         int i = 0;

         for (Object o : dead) {
            ids[i++] = ((C_47540058)o).m_27036738();
         }

         Arrays.sort(ids);
         return list.removeIf(fx -> Arrays.binarySearch(ids, fx.m_27036738()) >= 0);
      }
   }

   private static void compare(List<C_47540058> list, List<C_47540058> vanilla) {
      boolean same = list.size() == vanilla.size();

      for (int i = 0; same && i < list.size(); i++) {
         same = list.get(i) == vanilla.get(i);
      }

      if (!same && mismatches++ < 5L) {
         AetherisClient.LOGGER.warn("[deadorder] {} particles stay, vanilla keeps {}", list.size(), vanilla.size());
      }
   }

   public static void test(boolean use, boolean wrong) {
      check = use || Boolean.getBoolean("aetheris.diag.deadOrderCheck");
      fault = wrong;
      twice = false;
      mismatches = 0L;
      removed = 0L;
      leftOver = 0L;
      ordered = 0L;
   }

   public static long[] testCounts() {
      return new long[]{ordered, leftOver, removed, mismatches};
   }

   public static String offReason() {
      return !ORDER ? "switched off by property" : (twice ? "a particle was added a second time" : null);
   }

   public interface Added {
      boolean aetheris$addedBefore();
   }

   private static final class Walk implements Predicate<C_47540058> {
      private final Object[] dead;
      private final int end;
      private int next;

      Walk(Object[] dead, int end) {
         this.dead = dead;
         this.end = end;
      }

      public boolean test(C_47540058 fx) {
         if (this.next < this.end && fx == this.dead[this.next]) {
            this.next++;
            return true;
         } else {
            return false;
         }
      }
   }
}
