package dev.aetheris.mc189.arc;

import net.minecraft.unmapped.C_00308750;
import net.minecraft.unmapped.C_03289195;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_63638640;

public interface ArcEntityFlags {
   int ALWAYS = 256;
   int STAND = 512;

   int aetheris$arcFlags();

   int aetheris$arcFire();

   int aetheris$arcArrows();

   int aetheris$arcMask();

   static int mask(Class<? extends C_42232651> c) {
      return ArcEntityFlags.Masks.MASK.get(c);
   }

   public static final class Masks {
      static final ClassValue<Integer> MASK = new ClassValue<Integer>() {
         protected Integer computeValue(Class<?> c) {
            int m = 1;
            if (!c.getName().startsWith("net.minecraft.")
               || C_63638640.class.isAssignableFrom(c)
               || C_00308750.class.isAssignableFrom(c)
               || C_03289195.class.isAssignableFrom(c)) {
               m |= 256;
            }

            if (C_40996800.class.isAssignableFrom(c)) {
               m |= 32;
            }

            if (c == C_32974152.class) {
               m |= 512;
            }

            return m;
         }
      };

      private Masks() {
      }
   }
}
