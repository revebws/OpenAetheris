package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.perf.particle.ParticleJob;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15548308;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_61027059.C_95179189;

public final class EntitySnapshot {
   private static final Map<Class<?>, List<Field>> FIELDS = new HashMap<>();
   private static final CountingRandom OWN = new CountingRandom();
   private static final CountingRandom WORLD = new CountingRandom();
   private static Field ownRandom;
   private static Field worldRandom;
   private static List<Field> fields;
   private static Object[] before;
   private static Object[] watched;
   private static Random own;
   private static Random world;
   private static int particles;
   private static String idField;

   private EntitySnapshot() {
   }

   public static void take(C_42232651 e) {
      fields = FIELDS.computeIfAbsent(e.getClass(), EntitySnapshot::fields);
      before = read(e);
      watched = watched(e.m_82885919());
      particles = particles();

      try {
         own = (Random)ownRandom.get(e);
         world = e.f_94306729.f_33453426;
         ownRandom.set(e, OWN.of(own));
         worldRandom.set(e.f_94306729, WORLD.of(world));
      } catch (IllegalAccessException var2) {
         throw new IllegalStateException(var2);
      }
   }

   public static List<String> changes(C_42232651 e) {
      try {
         ownRandom.set(e, own);
         worldRandom.set(e.f_94306729, world);
      } catch (IllegalAccessException var5) {
         throw new IllegalStateException(var5);
      }

      List<String> changed = new ArrayList<>();
      Object[] now = read(e);

      for (int i = 0; i < now.length; i++) {
         if (!same(before[i], now[i])) {
            Field f = fields.get(i);
            changed.add(f.getDeclaringClass().getSimpleName() + "." + f.getName());
         }
      }

      if (!Arrays.equals(watched, watched(e.m_82885919()))) {
         changed.add("synced value");
      }

      if (OWN.draws() + WORLD.draws() > 0L) {
         changed.add("random numbers");
      }

      if (particles() != particles) {
         changed.add("particles");
      }

      before = null;
      return changed;
   }

   public static String text(C_42232651 e) {
      StringBuilder s = new StringBuilder();
      List<Field> all = FIELDS.computeIfAbsent(e.getClass(), EntitySnapshot::fields);
      fields = all;
      Object[] v = read(e);

      for (int i = 0; i < v.length; i++) {
         if (!(v[i] instanceof Number) && !(v[i] instanceof Boolean) && !(v[i] instanceof C_82690114) && !(v[i] instanceof String)) {
            s.append(v[i] == null ? "null " : "set ");
         } else if (!all.get(i).getName().equals(idField)) {
            s.append(v[i]).append(' ');
         }
      }

      for (C_95179189 o : e.m_82885919().m_64545226()) {
         s.append(o.m_34487317()).append('=').append(text(o.m_25249027())).append(' ');
      }

      return s.toString();
   }

   private static String text(Object o) {
      return o instanceof C_15548308 r
         ? r.m_82604465() + "/" + r.m_27513670() + "/" + r.m_74382738()
         : (o instanceof C_88708284 i ? i.m_33380262() : String.valueOf(o));
   }

   private static List<Field> fields(Class<?> type) {
      List<Field> all = new ArrayList<>();

      for (Class<?> c = type; c != Object.class; c = c.getSuperclass()) {
         for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.getName().contains("aetheris$")) {
               f.setAccessible(true);
               if (c == C_42232651.class && f.getType() == Random.class) {
                  ownRandom = f;
               }

               if (c == C_42232651.class && f.getType() == int.class && idField == null) {
                  idField = f.getName();
               }

               all.add(f);
            }
         }
      }

      for (Field fx : C_64041439.class.getDeclaredFields()) {
         if (fx.getType() == Random.class && !Modifier.isStatic(fx.getModifiers())) {
            fx.setAccessible(true);
            worldRandom = fx;
         }
      }

      return all;
   }

   private static Object[] read(C_42232651 e) {
      try {
         Object[] v = new Object[fields.size()];

         for (int i = 0; i < v.length; i++) {
            Object o = fields.get(i).get(e);
            v[i] = o instanceof Object[] array ? ids(array) : (o instanceof Map<?, ?> m ? m.toString() : o);
         }

         return v;
      } catch (IllegalAccessException var6) {
         throw new IllegalStateException(var6);
      }
   }

   private static List<Integer> ids(Object[] array) {
      List<Integer> ids = new ArrayList<>(array.length);

      for (Object o : array) {
         ids.add(System.identityHashCode(o));
      }

      return ids;
   }

   private static boolean same(Object a, Object b) {
      if (a == b) {
         return true;
      } else {
         return a instanceof C_82690114 x && b instanceof C_82690114 y
            ? x.f_87518512 == y.f_87518512
               && x.f_80314167 == y.f_80314167
               && x.f_85940458 == y.f_85940458
               && x.f_89130367 == y.f_89130367
               && x.f_98553650 == y.f_98553650
               && x.f_24562106 == y.f_24562106
            : (a instanceof Number || a instanceof Boolean || a instanceof List || a instanceof String) && a.equals(b);
      }
   }

   static Object[] watched(C_61027059 d) {
      List<C_95179189> all = d.m_64545226();
      Object[] v = new Object[all.size() * 3 + 1];
      int i = 0;

      for (C_95179189 o : all) {
         v[i++] = o.m_34487317();
         v[i++] = o.m_25249027() instanceof Number n ? n : System.identityHashCode(o.m_25249027());
         v[i++] = o.m_39370854();
      }

      v[i] = d.m_40584087();
      return v;
   }

   private static int particles() {
      int n = 0;

      for (List<C_47540058>[] layer : ((ParticleJob.Layers)Minecraft.m_20213497().f_49464910).aetheris$fxLayers()) {
         n += layer[0].size() + layer[1].size();
      }

      return n;
   }
}
