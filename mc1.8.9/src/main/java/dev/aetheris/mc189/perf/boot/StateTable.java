package dev.aetheris.mc189.perf.boot;

import java.util.Collection;
import java.util.Set;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_35946071;
import net.minecraft.unmapped.C_48336468;
import net.minecraft.unmapped.C_61281688;
import net.minecraft.unmapped.C_63351054;
import net.minecraft.unmapped.C_69512333;

public final class StateTable {
   private static final Set<Class<?>> PLAIN = Set.of(C_48336468.class, C_63351054.class, C_61281688.class, C_69512333.class);
   private static final int MAX_STATES = 1048576;
   private final Object[] properties;
   private final Object[][] values;
   private final int[] strides;
   private final C_15815210[] states;

   private StateTable(Object[] properties, Object[][] values, int[] strides, int size) {
      this.properties = properties;
      this.values = values;
      this.strides = strides;
      this.states = new C_15815210[size];
   }

   public static StateTable of(Collection<? extends C_35946071> properties) {
      Object[] p = properties.toArray();
      Object[][] values = new Object[p.length][];
      int[] strides = new int[p.length];
      long size = 1L;
      int i = p.length - 1;

      while (i >= 0) {
         if (p[i] != null && PLAIN.contains(p[i].getClass())) {
            for (int j = i + 1; j < p.length; j++) {
               if (p[i].equals(p[j])) {
                  return null;
               }
            }

            values[i] = ((C_35946071)p[i]).m_38031315().toArray();
            strides[i] = (int)size;
            size *= values[i].length;
            if (size != 0L && size <= 1048576L) {
               i--;
               continue;
            }

            return null;
         }

         return null;
      }

      return new StateTable(p, values, strides, (int)size);
   }

   public int size() {
      return this.states.length;
   }

   public void put(int index, C_15815210 state) {
      this.states[index] = state;
   }

   public C_15815210 neighbour(int index, Object property, Object value) {
      int p = find(this.properties, property);
      if (p < 0) {
         return null;
      } else {
         Object[] all = this.values[p];
         int v = find(all, value);
         if (v < 0) {
            return null;
         } else {
            int stride = this.strides[p];
            int own = index / stride % all.length;
            return v == own ? null : this.states[index + (v - own) * stride];
         }
      }
   }

   private static int find(Object[] in, Object what) {
      for (int i = 0; i < in.length; i++) {
         if (in[i] == what) {
            return i;
         }
      }

      for (int ix = 0; ix < in.length; ix++) {
         if (in[ix].equals(what)) {
            return ix;
         }
      }

      return -1;
   }
}
