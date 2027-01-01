package dev.aetheris.mc189.compat;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.perf.Opt;
import java.util.List;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_85259637;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_96603444;

public final class ModelBatch {
   public static final boolean ON = Opt.batchAsked("modelbatch");
   public static boolean on = true;
   private static final C_28786548[] FACINGS = C_28786548.values();

   private ModelBatch() {
   }

   public static boolean draw(C_41102159 model, float brightness, float red, float green, float blue) {
      if (on && CompatRecorder.full() && !EntityCapture.MAIN.capturing) {
         C_96603444 tessellator = C_96603444.m_23865043();
         C_93396801 wr = tessellator.m_74061400();
         boolean begun = false;

         for (C_28786548 facing : FACINGS) {
            begun = add(wr, model.m_14859469(facing), brightness, red, green, blue, begun);
         }

         begun = add(wr, model.m_89748930(), brightness, red, green, blue, begun);
         if (begun) {
            tessellator.m_70070273();
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean add(C_93396801 wr, List<C_85259637> quads, float brightness, float red, float green, float blue, boolean begun) {
      int i = 0;

      for (int n = quads.size(); i < n; i++) {
         C_85259637 quad = quads.get(i);
         if (!begun) {
            wr.m_90389466(7, C_90362304.f_97182414);
            begun = true;
         }

         wr.m_55598325(quad.m_02641246());
         if (quad.m_19123181()) {
            wr.m_07834991(red * brightness, green * brightness, blue * brightness);
         } else {
            wr.m_07834991(brightness, brightness, brightness);
         }

         C_93816630 normal = quad.m_22904726().m_50026159();
         wr.m_87372788(normal.m_32364273(), normal.m_62825721(), normal.m_23514936());
      }

      return begun;
   }
}
