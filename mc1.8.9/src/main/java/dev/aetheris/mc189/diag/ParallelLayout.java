package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import sun.misc.Unsafe;

public final class ParallelLayout {
   private static final Unsafe U = unsafe();
   private static final boolean NARROW = U.arrayIndexScale(Object[].class) == 4;
   private static final int SHIFT = shift();

   private ParallelLayout() {
   }

   private static Unsafe unsafe() {
      try {
         Field f = Unsafe.class.getDeclaredField("theUnsafe");
         f.setAccessible(true);
         return (Unsafe)f.get(null);
      } catch (ReflectiveOperationException var1) {
         throw new IllegalStateException(var1);
      }
   }

   private static long raw(Object o) {
      Object[] h = new Object[]{o};
      long base = U.arrayBaseOffset(Object[].class);
      return NARROW ? U.getInt(h, base) & 4294967295L : U.getLong(h, base);
   }

   private static int shift() {
      if (!NARROW) {
         return 0;
      } else {
         for (int i = 0; i < 8; i++) {
            long[] a = new long[1];
            long[] b = new long[1];
            long d = raw(b) - raw(a);
            if (d == 3L) {
               return 3;
            }

            if (d == 24L) {
               return 0;
            }
         }

         return 3;
      }
   }

   static long address(Object o) {
      return raw(o) << SHIFT;
   }

   static long size(Object o) {
      Class<?> c = o.getClass();
      long s;
      if (c.isArray()) {
         s = U.arrayBaseOffset(c) + (long)Array.getLength(o) * U.arrayIndexScale(c);
      } else {
         s = 16L;

         for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
               if (!Modifier.isStatic(f.getModifiers())) {
                  long end = U.objectFieldOffset(f) + width(f.getType());
                  s = Math.max(s, end);
               }
            }
         }
      }

      return s + 7L & -8L;
   }

   private static int width(Class<?> t) {
      if (t == long.class || t == double.class) {
         return 8;
      } else if (t == int.class || t == float.class) {
         return 4;
      } else if (t == short.class || t == char.class) {
         return 2;
      } else if (t != byte.class && t != boolean.class) {
         return NARROW ? 4 : 8;
      } else {
         return 1;
      }
   }

   public static void dump(String when, Object... named) {
      List<String> out = new ArrayList<>();

      for (int i = 0; i + 1 < named.length; i += 2) {
         String name = (String)named[i];
         Object o = named[i + 1];
         if (o != null) {
            boolean statics = o instanceof Class;
            if (!statics) {
               out.add(line(name, o));
            }

            for (Class<?> k = statics ? (Class)o : o.getClass(); k != null && k != Object.class; k = statics ? null : k.getSuperclass()) {
               for (Field f : k.getDeclaredFields()) {
                  if (Modifier.isStatic(f.getModifiers()) == statics && !f.getType().isPrimitive()) {
                     try {
                        f.setAccessible(true);
                        Object v = f.get(statics ? null : o);
                        if (v != null && !(v instanceof Class) && !(v instanceof String)) {
                           out.add(line(name + "." + f.getName(), v));
                        }
                     } catch (RuntimeException | ReflectiveOperationException var13) {
                     }
                  }
               }
            }
         }
      }

      StringBuilder b = new StringBuilder("[arc] parallel layout ").append(when).append(" shift ").append(SHIFT);

      for (String s : out) {
         b.append("\n  ").append(s);
      }

      AetherisClient.LOGGER.info(b.toString());
   }

   private static String line(String name, Object o) {
      return Long.toHexString(address(o)) + " " + size(o) + " " + name + " " + o.getClass().getSimpleName();
   }
}
