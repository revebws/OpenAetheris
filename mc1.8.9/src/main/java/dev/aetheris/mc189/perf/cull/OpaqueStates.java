package dev.aetheris.mc189.perf.cull;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;

final class OpaqueStates {
   private static boolean[] table;
   private static boolean leaves;
   private static boolean leaves2;
   private static int uses;

   private OpaqueStates() {
   }

   static boolean ensure() {
      boolean l = C_53524147.f_47832045.m_57757663();
      boolean l2 = C_53524147.f_42535103.m_57757663();
      if (table == null || l != leaves || l2 != leaves2 || ++uses >= 200) {
         boolean[] t = new boolean[65536];

         try {
            for (int v = 0; v < t.length; v++) {
               C_15815210 s = C_81592558.f_04547090.m_06589052(v);
               t[v] = s != null && s.m_41958956().m_57757663();
            }
         } catch (RuntimeException var5) {
            table = null;
            return false;
         }

         table = t;
         leaves = l;
         leaves2 = l2;
         uses = 0;
      }

      return true;
   }

   static boolean opaque(char state) {
      return table[state];
   }
}
