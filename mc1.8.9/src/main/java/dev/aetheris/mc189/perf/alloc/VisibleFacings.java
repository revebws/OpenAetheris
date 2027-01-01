package dev.aetheris.mc189.perf.alloc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.bench.TurnProbe;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_17262725;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_32594356.C_55814880;

public final class VisibleFacings {
   private static final boolean[] SEEN = new boolean[4096];
   private static final int[] QUEUE = new int[4096];
   private static final SectionFaces<C_28786548> CACHE = new SectionFaces<>(C_28786548.class);
   private static final boolean REUSE = !Boolean.getBoolean("aetheris.noalloc.disableFaceCache");
   private static final boolean CHECK = Boolean.getBoolean("aetheris.noalloc.check");
   private static int checked;

   private VisibleFacings() {
   }

   private static Set<C_28786548> vanilla(C_14917579 chunk, C_32594356 pos) {
      C_17262725 graph = new C_17262725();
      C_32594356 origin = new C_32594356(pos.m_32364273() >> 4 << 4, pos.m_62825721() >> 4 << 4, pos.m_23514936() >> 4 << 4);

      for (C_55814880 p : C_32594356.m_84075973(origin, origin.m_78204897(15, 15, 15))) {
         if (chunk.m_16393782(p).m_57757663()) {
            graph.m_70208903(p);
         }
      }

      return graph.m_05318218(pos);
   }

   public static Set<C_28786548> compute(C_64041439 world, C_32594356 pos) {
      int ox = pos.m_32364273() >> 4 << 4;
      int oy = pos.m_62825721() >> 4 << 4;
      int oz = pos.m_23514936() >> 4 << 4;
      C_14917579 chunk = world.m_27928573(ox >> 4, oz >> 4);
      int start = pos.m_32364273() & 15 | (pos.m_62825721() & 15) << 8 | (pos.m_23514936() & 15) << 4;
      if (REUSE && (!TurnProbe.ON || TurnProbe.GRID || TurnProbe.fast) && !CHECK && chunk.getClass() == C_14917579.class && oy >= 0 && oy < 256) {
         C_56057114 section = chunk.m_38475086()[oy >> 4];
         char[] data = section == null ? null : section.m_62107772();
         if (section == null || data != null) {
            EnumSet<C_28786548> faces = section == null ? EnumSet.allOf(C_28786548.class) : CACHE.get(data, start);
            if (faces == null) {
               faces = flood(chunk, pos, oy, start);
               CACHE.remember(data, start, faces);
            }

            if (TurnProbe.ON && !TurnProbe.GRID && TurnProbe.CHECK) {
               TurnProbe.tests++;
               EnumSet<C_28786548> reference = flood(chunk, pos, oy, start);
               if (!faces.equals(reference)) {
                  TurnProbe.mismatches++;
               }

               return reference;
            }

            return faces;
         }
      }

      return flood(chunk, pos, oy, start);
   }

   private static EnumSet<C_28786548> flood(C_14917579 chunk, C_32594356 pos, int oy, int start) {
      boolean[] seen = SEEN;
      Arrays.fill(seen, false);

      for (int y = 0; y < 16; y++) {
         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               C_81592558 block = chunk.m_91143625(x, oy + y, z);
               if (block.m_57757663()) {
                  seen[x | y << 8 | z << 4] = true;
               }
            }
         }
      }

      EnumSet<C_28786548> out = EnumSet.noneOf(C_28786548.class);
      int[] queue = QUEUE;
      int head = 0;
      int tail = 0;
      queue[tail++] = start;
      seen[start] = true;

      while (head < tail) {
         int i = queue[head++];
         int xx = i & 15;
         int y = i >> 8 & 15;
         int z = i >> 4 & 15;
         if (xx == 0) {
            out.add(C_28786548.f_22873477);
         } else if (xx == 15) {
            out.add(C_28786548.f_13837784);
         }

         if (y == 0) {
            out.add(C_28786548.f_49145803);
         } else if (y == 15) {
            out.add(C_28786548.f_59813843);
         }

         if (z == 0) {
            out.add(C_28786548.f_85894169);
         } else if (z == 15) {
            out.add(C_28786548.f_69435489);
         }

         int n;
         if (y != 0 && !seen[n = i - 256]) {
            seen[n] = true;
            queue[tail++] = n;
         }

         if (y != 15 && !seen[n = i + 256]) {
            seen[n] = true;
            queue[tail++] = n;
         }

         if (z != 0 && !seen[n = i - 16]) {
            seen[n] = true;
            queue[tail++] = n;
         }

         if (z != 15 && !seen[n = i + 16]) {
            seen[n] = true;
            queue[tail++] = n;
         }

         if (xx != 0 && !seen[n = i - 1]) {
            seen[n] = true;
            queue[tail++] = n;
         }

         if (xx != 15 && !seen[n = i + 1]) {
            seen[n] = true;
            queue[tail++] = n;
         }
      }

      if (CHECK) {
         Set<C_28786548> ref = vanilla(chunk, pos);
         if (!ref.equals(out)) {
            AetherisClient.LOGGER.warn("[noalloc] visible facings differ at {}: vanilla {} vs {}", pos, ref, out);
         } else if (checked++ == 0) {
            AetherisClient.LOGGER.info("[noalloc] visible facings match vanilla ({})", out);
         }
      }

      return out;
   }
}
