package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.compat.ModelBatch;
import dev.aetheris.mc189.compat.ShadowBatch;
import dev.aetheris.mc189.perf.clouds.CloudCull;
import dev.aetheris.mc189.perf.clouds.CloudFastCull;
import dev.aetheris.mc189.perf.clouds.CloudPasses;

public final class BatchAb {
   public static final String NAME = System.getProperty("aetheris.diag.batchAB", "").trim();
   public static final boolean AB = !NAME.isEmpty();
   private static int row;
   private static int applied = -1;
   private static int set = -1;

   private BatchAb() {
   }

   public static int side() {
      return applied;
   }

   static void apply(ArcRenderer r) {
      if (AB && r != null) {
         boolean want = (150 & 1 << row) != 0;
         if (set != (want ? 1 : 0)) {
            set = want ? 1 : 0;
            boolean all = "all".equals(NAME);
            boolean ok = true;
            if (all || "modelbatch".equals(NAME)) {
               ModelBatch.on = want;
            }

            if (all || "shadowbatch".equals(NAME)) {
               ShadowBatch.on = want;
            }

            if ("cloudequal".equals(NAME)) {
               CloudPasses.equalOn = want;
            }

            if ("cloudscissor".equals(NAME)) {
               CloudCull.scissorOn = want;
            }

            if ("cloudfastcull".equals(NAME)) {
               CloudFastCull.on = want;
            }

            if ("cloudbytecolour".equals(NAME)) {
               CloudPasses.floatColour = !want;
            }

            if (all || "labeldirect".equals(NAME)) {
               ok = r.tune(28, want ? 1L : 0L);
            } else if ("labelgpu".equals(NAME)) {
               ok = r.tune(29, want ? 1L : 0L);
            } else if (!"modelbatch".equals(NAME)
               && !"shadowbatch".equals(NAME)
               && !"cloudequal".equals(NAME)
               && !"cloudscissor".equals(NAME)
               && !"cloudfastcull".equals(NAME)
               && !"cloudbytecolour".equals(NAME)) {
               ok = false;
            }

            applied = ok ? (want ? 1 : 0) : -1;
         }
      }
   }

   public static String finish() {
      String f = "," + (applied < 0 ? "" : Integer.toString(applied));
      row = row + 1 & 7;
      return f;
   }
}
