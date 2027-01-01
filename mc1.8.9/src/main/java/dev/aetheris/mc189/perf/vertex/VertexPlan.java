package dev.aetheris.mc189.perf.vertex;

import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_28271920;
import net.minecraft.unmapped.C_28271920.C_83569783;

public final class VertexPlan {
   public static final byte OTHER = 0;
   public static final byte FLOATS = 1;
   public static final byte BYTES = 2;
   public final int stride;
   public final int[] offset;
   public final byte[] kind;
   public final int[] next;
   public final C_28271920[] element;

   public VertexPlan(C_26773790 format) {
      int n = format.m_60147241();
      this.stride = format.m_87337626();
      this.offset = new int[n];
      this.kind = new byte[n];
      this.next = new int[n];
      this.element = new C_28271920[n];

      for (int i = 0; i < n; i++) {
         this.offset[i] = format.m_06243885(i);
         this.element[i] = format.m_51565595(i);
      }

      for (int i = 0; i < n; i++) {
         int to = i;
         int steps = 0;

         do {
            to = (to + 1) % n;
         } while (this.element[to].m_75237303() == C_83569783.f_08309305 && ++steps <= n);

         this.next[i] = to;
         if (steps <= n) {
            this.kind[i] = switch (this.element[i].m_49920987()) {
               case f_74826271 -> 1;
               case f_51876560, f_45355406 -> 2;
               default -> 0;
            };
         }
      }
   }

   public interface Holder {
      VertexPlan aetheris$plan();
   }
}
