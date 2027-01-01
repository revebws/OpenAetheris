package dev.aetheris.mc189.perf.mesh;

import dev.aetheris.mc189.shaders.Shaders;
import java.nio.IntBuffer;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;

public final class WholeQuads {
   static final int QUAD = 28;
   static final int VERTEX = 7;
   static final int PART = 256;
   private static final ThreadLocal<WholeQuads.Scratch> SCRATCH = ThreadLocal.withInitial(WholeQuads.Scratch::new);
   public static volatile boolean benchOff;
   private static final LongAdder SEEN = new LongAdder();
   private static final LongAdder MOVED = new LongAdder();

   private WholeQuads() {
   }

   public static String counts() {
      return MOVED.sum() + " of " + SEEN.sum() + " quads";
   }

   public static WholeQuads.Scratch take(C_93396801 from) {
      WholeSprites s = WholeAtlas.sprites();
      int quads = from.m_34710145() / 4;
      if (s != null && quads != 0 && !benchOff && !Shaders.tagsChunkBlocks() && !NativeMesh.VERIFY && C_90362304.f_51724203.equals(from.m_94117291())) {
         WholeQuads.Buffer b = (WholeQuads.Buffer)from;
         WholeQuads.Scratch w = SCRATCH.get();
         IntBuffer ints = b.aetheris$ints();
         w.begin();
         int staying = 0;

         for (int q = 0; q < quads; q += 256) {
            int n = Math.min(256, quads - q);
            ints.get(q * 28, w.part, 0, n * 28);
            int stay = w.split(s, n);
            if (staying != q || stay != n) {
               ints.put(staying * 28, w.part, 0, stay * 28);
            }

            staying += stay;
         }

         SEEN.add(quads);
         if (w.moved == 0) {
            return null;
         } else {
            MOVED.add(w.moved);
            w.all = staying == 0;
            b.aetheris$keepQuads(staying);
            return w;
         }
      } else {
         return null;
      }
   }

   public interface Buffer {
      IntBuffer aetheris$ints();

      void aetheris$keepQuads(int var1);

      void aetheris$addQuads(int[] var1, int var2);
   }

   public static final class Scratch extends WholeSplit {
      private boolean all;

      Scratch() {
         super(new int[7168]);
      }

      public boolean all() {
         return this.all;
      }

      public void into(C_93396801 to) {
         ((WholeQuads.Buffer)to).aetheris$addQuads(this.move, this.moved);
      }
   }
}
