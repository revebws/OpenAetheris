package dev.aetheris.mc189.compat;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.diag.CompatCat;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.shaders.Shaders;
import java.nio.ByteBuffer;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class ShadowBatch {
   public static final boolean ON = Opt.batchAsked("shadowbatch");
   public static boolean on = true;
   private static final C_22168528 SHADOW = new C_22168528("textures/misc/shadow.png");
   private static final int SOURCE_INTS = 6;
   private static final int BATCH_INTS = 7;
   private static C_96603444 batch;
   private static boolean collecting;
   private static boolean keeping;
   private static int lightmap;
   private static int kept;
   private static int[][] chunks = new int[65][];

   private ShadowBatch() {
   }

   public static boolean begin() {
      if (on && CompatRecorder.full() && !EntityCapture.MAIN.capturing && !Shaders.active()) {
         collecting = true;
         keeping = false;
         kept = 0;
         return true;
      } else {
         return false;
      }
   }

   public static boolean next(float s, float t, boolean fire, C_82920792 textures) {
      if (!collecting) {
         return false;
      } else {
         keeping = !fire && whole(s) && whole(t);
         if (!keeping) {
            flush(textures);
            return false;
         } else {
            lightmap = (int)t << 16 | (int)s & 65535;
            return true;
         }
      }
   }

   public static void end(C_82920792 textures) {
      if (collecting) {
         flush(textures);
         collecting = false;
         keeping = false;
      }
   }

   public static void draw(C_96603444 tessellator) {
      C_93396801 wr = tessellator.m_74061400();
      if (keeping && wr.m_06051074() == 7 && wr.m_94117291() == C_90362304.f_70949019) {
         wr.m_21091689();
         int vertices = wr.m_34710145();
         if (vertices > 0) {
            int[] chunk = chunk(vertices);
            ByteBuffer src = wr.m_95686520();
            int v = 0;

            for (int o = 0; v < vertices; v++) {
               int at = v * 6 * 4;

               for (int k = 0; k < 6; k++) {
                  chunk[o++] = src.getInt(at + k * 4);
               }

               chunk[o++] = lightmap;
            }

            C_93396801 out = batchRenderer();
            if (kept == 0) {
               out.m_90389466(7, C_90362304.f_53443463);
            }

            out.m_55598325(chunk);
            kept++;
         }

         wr.m_69412163();
      } else {
         tessellator.m_70070273();
      }
   }

   private static void flush(C_82920792 textures) {
      if (kept != 0) {
         kept = 0;
         boolean tag = CompatCat.ON;
         if (tag) {
            CompatCat.push(26, CompatRecorder.scopeDepth());
         }

         try {
            C_37925375.m_94088189();
            C_37925375.m_12614319(770, 771);
            textures.m_69671809(SHADOW);
            C_37925375.m_94091499(false);
            batch.m_70070273();
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            C_37925375.m_72824863();
            C_37925375.m_94091499(true);
         } finally {
            if (tag) {
               CompatCat.pop();
            }
         }
      }
   }

   private static C_93396801 batchRenderer() {
      if (batch == null) {
         batch = new C_96603444(16384);
      }

      return batch.m_74061400();
   }

   private static int[] chunk(int vertices) {
      if (vertices < chunks.length) {
         int[] c = chunks[vertices];
         if (c == null) {
            c = chunks[vertices] = new int[vertices * 7];
         }

         return c;
      } else {
         return new int[vertices * 7];
      }
   }

   private static boolean whole(float v) {
      return v >= -32768.0F && v <= 32767.0F && (int)v == v;
   }
}
