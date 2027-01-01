package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.perf.limits.ParticleCull;
import dev.aetheris.mc189.perf.mixin.diagstand.EntityLivingBaseStandAccessor;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_32594356.C_55814880;

public final class StandCount {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.standCount");
   private static final int WINDOW = 400;
   private static final Map<C_32974152, long[]> LAST = new IdentityHashMap<>();
   private static String failed;
   private static boolean inView;
   private static long tick = Long.MIN_VALUE;
   private static int ticks;
   private static final long[][] COUNT = new long[2][4];
   private static final Map<String, long[]> FAILED = new TreeMap<>();
   private static final Map<String, long[]> CHANGED = new TreeMap<>();
   private static final Map<String, long[]> WRONG = new TreeMap<>();

   private StandCount() {
   }

   public static void before(C_32974152 e) {
      C_64041439 w = e.f_94306729;
      if (w.m_13949261() != tick) {
         tick = w.m_13949261();
         if (++ticks >= 400) {
            report();
         }
      }

      inView = inView(e);
      long blocks = blocks(e);
      failed = condition(e, blocks);
      long[] last = LAST.computeIfAbsent(e, k -> new long[2]);
      last[0] = blocks;
      EntitySnapshot.take(e);
   }

   private static String condition(C_32974152 e, long blocks) {
      EntityLivingBaseStandAccessor a = (EntityLivingBaseStandAccessor)e;
      long[] last = LAST.get(e);
      if (e.getClass() != C_32974152.class) {
         return "class";
      } else if (last == null) {
         return "first tick";
      } else if (a.aetheris$increments() > 0) {
         return "still moving there";
      } else if (e.f_24826402 != 0.0 || e.f_35148123 != 0.0 || e.f_21201587 != 0.0) {
         return "motion";
      } else if (e.f_78826675 != e.f_59999765
         || e.f_31030949 != e.f_90348373
         || e.f_97691941 != e.f_88346412
         || e.f_78826675 != e.f_09368719
         || e.f_31030949 != e.f_93723721
         || e.f_97691941 != e.f_84066837) {
         return "moved last tick";
      } else if (e.f_80130373 == e.f_74900774
         && e.f_03549461 == e.f_45219594
         && e.f_21972499 == e.f_14416847
         && e.f_21972499 == e.f_80130373
         && e.f_50412996 == e.f_28781883) {
         if (e.f_18020014 != 0.0F
            || e.f_47083104 != 0.0F
            || a.aetheris$speedFactor() != 0.0F
            || a.aetheris$prevSpeedFactor() != 0.0F
            || e.f_19026405 != e.f_67244135) {
            return "limbs";
         } else if (e.f_51635995 > 0 || e.f_02385719 > 0 || e.f_74213954 > 0 || e.m_09697920() <= 0.0F || e.f_42219270) {
            return "hurt or dead";
         } else if (a.aetheris$potionsChanged() || !a.aetheris$potions().isEmpty() || e.m_82885919().m_09089969(7) != 0) {
            return "potion";
         } else if (e.m_27780286()) {
            return "sprinting";
         } else if (e.m_26067036() || e.m_57296419() != 300 || e.m_52552341()) {
            return "water or fire";
         } else if (e.f_03824457 != null || e.f_31600557 != null) {
            return "riding";
         } else if (!e.f_68256007
            || e.f_04365121 != C_45510667.m_80489169(e.f_78826675 / 16.0)
            || e.f_41825647 != C_45510667.m_80489169(e.f_31030949 / 16.0)
            || e.f_49167582 != C_45510667.m_80489169(e.f_97691941 / 16.0)) {
            return "chunk";
         } else if (last[1] != stamp(e.m_82885919())) {
            return "synced values";
         } else {
            return blocks != last[0] ? "blocks" : null;
         }
      } else {
         return "turned";
      }
   }

   public static void after(C_32974152 e) {
      List<String> changed = EntitySnapshot.changes(e);
      LAST.get(e)[1] = stamp(e.m_82885919());

      for (int v = 0; v <= (inView ? 1 : 0); v++) {
         COUNT[v][0]++;
         if (failed == null) {
            COUNT[v][1]++;
            if (!changed.isEmpty()) {
               COUNT[v][3]++;
            }
         } else {
            add(FAILED, failed, v);
         }

         if (changed.isEmpty()) {
            COUNT[v][2]++;
         }

         for (String c : changed) {
            add(CHANGED, c, v);
            if (failed == null) {
               add(WRONG, c, v);
            }
         }
      }
   }

   private static void add(Map<String, long[]> map, String key, int v) {
      map.computeIfAbsent(key, k -> new long[2])[v]++;
   }

   private static long stamp(C_61027059 d) {
      long h = 0L;

      for (Object o : EntitySnapshot.watched(d)) {
         h = h * 31L + o.hashCode();
      }

      return h;
   }

   private static long blocks(C_32974152 e) {
      C_82690114 b = e.m_41837471();
      long h = 0L;
      C_55814880 p = new C_55814880();

      for (int x = C_45510667.m_80489169(b.f_87518512 - 0.5); x <= C_45510667.m_80489169(b.f_89130367 + 0.5); x++) {
         for (int y = C_45510667.m_80489169(b.f_80314167 - 0.5); y <= C_45510667.m_80489169(b.f_98553650 + 0.5); y++) {
            for (int z = C_45510667.m_80489169(b.f_85940458 - 0.5); z <= C_45510667.m_80489169(b.f_24562106 + 0.5); z++) {
               h = h * 31L + C_81592558.m_27505127(e.f_94306729.m_77852500(p.m_53471696(x, y, z)));
            }
         }
      }

      return h;
   }

   private static boolean inView(C_42232651 e) {
      C_82690114 b = e.m_41837471();
      float x = (float)((b.f_87518512 + b.f_89130367) / 2.0 - C_47540058.f_37914722);
      float y = (float)((b.f_80314167 + b.f_98553650) / 2.0 - C_47540058.f_59479165);
      float z = (float)((b.f_85940458 + b.f_24562106) / 2.0 - C_47540058.f_68501249);

      for (float[] p : ParticleCull.planes()) {
         if (p[0] * x + p[1] * y + p[2] * z + p[3] < -1.5F) {
            return false;
         }
      }

      return true;
   }

   private static void report() {
      for (int v = 0; v < 2; v++) {
         double n = ticks;
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[stands] per tick %s: %.1f stands, conditions met %.1f, unchanged %.1f, met but changed %.2f; first failed:%s; changed:%s; missing condition for:%s",
                  v == 0 ? "in the world" : "in view",
                  COUNT[v][0] / n,
                  COUNT[v][1] / n,
                  COUNT[v][2] / n,
                  COUNT[v][3] / n,
                  top(FAILED, v, n),
                  top(CHANGED, v, n),
                  top(WRONG, v, n)
               )
            );
         Arrays.fill(COUNT[v], 0L);
      }

      AetherisClient.LOGGER.info("[stands] synced values written on the client thread so far: {}", CaptureFast.dataWrites);
      FAILED.clear();
      CHANGED.clear();
      WRONG.clear();
      LAST.keySet().removeIf(e -> e.f_42219270);
      ticks = 0;
   }

   private static String top(Map<String, long[]> map, int v, double n) {
      StringBuilder s = new StringBuilder();
      map.entrySet()
         .stream()
         .filter(e -> e.getValue()[v] > 0L)
         .sorted((x, y) -> Long.compare(y.getValue()[v], x.getValue()[v]))
         .limit(14L)
         .forEach(e -> s.append(' ').append(e.getKey()).append(' ').append(String.format(Locale.ROOT, "%.2f", e.getValue()[v] / n)).append(','));
      return s.length() == 0 ? " none" : s.toString();
   }
}
