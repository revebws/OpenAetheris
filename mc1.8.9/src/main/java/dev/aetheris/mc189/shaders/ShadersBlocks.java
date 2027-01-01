package dev.aetheris.mc189.shaders;

import dev.aetheris.shaders.IdMap;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_35946071;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;

final class ShadersBlocks {
   private final int[] table = new int[65536];
   final List<String> errors;
   final boolean separateAo;
   final float aoLevel;
   private final C_77523700[] layers;
   final boolean movesToSolid;
   private static final String[] LAYER_NAMES = new String[]{"solid", "cutout", "cutout_mipped", "translucent"};
   private static final C_77523700[] LAYERS = new C_77523700[]{C_77523700.f_21649834, C_77523700.f_49326711, C_77523700.f_85080407, C_77523700.f_89803079};

   ShadersBlocks(IdMap map, boolean separateAo, float aoLevel) {
      this.separateAo = separateAo;
      this.aoLevel = Float.isNaN(aoLevel) ? 1.0F : Math.max(0.0F, Math.min(1.0F, aoLevel));
      this.errors = (List<String>)(map == null ? new ArrayList<>() : map.errors);
      Map<String, List<IdMap.Matcher>> byName = new HashMap<>();
      Map<Integer, List<IdMap.Matcher>> byNumber = new HashMap<>();
      if (map != null) {
         for (IdMap.Matcher m : map.matchers) {
            if (m.number >= 0) {
               byNumber.computeIfAbsent(m.number, k -> new ArrayList<>()).add(m);
            } else {
               byName.computeIfAbsent(m.namespace + ":" + m.name, k -> new ArrayList<>()).add(m);
            }
         }
      }

      Map<String, String> props = new HashMap<>();

      for (C_81592558 b : C_81592558.f_83036452) {
         int bid = C_81592558.m_63461719(b);
         if (bid >= 0 && bid < 4096) {
            C_22168528 key = C_81592558.f_83036452.m_55287479(b);
            String name = key == null ? "" : (key.m_28565097() + ":" + key.m_88974028()).toLowerCase(Locale.ROOT);
            List<IdMap.Matcher> named = byName.get(name);
            List<IdMap.Matcher> numbered = byNumber.get(bid);
            int rt = b.m_43136364();
            int type = rt < 0 ? 0 : rt & 3;

            for (int meta = 0; meta < 16; meta++) {
               int id = bid;
               if (named != null || numbered != null) {
                  props.clear();

                  try {
                     C_15815210 s = b.m_28027445(meta);

                     for (Entry<C_35946071, Comparable> p : s.m_74675380().entrySet()) {
                        String v = p.getKey().m_58167554(p.getValue());
                        props.put(p.getKey().m_22168822().toLowerCase(Locale.ROOT), v.toLowerCase(Locale.ROOT));
                     }
                  } catch (RuntimeException var22) {
                     props.clear();
                  }

                  IdMap.Matcher hit = first(named, meta, props);
                  IdMap.Matcher hit2 = first(numbered, meta, props);
                  if (hit2 != null && (hit == null || map.matchers.indexOf(hit2) < map.matchers.indexOf(hit))) {
                     hit = hit2;
                  }

                  if (hit != null) {
                     id = hit.id;
                  }
               }

               this.table[bid << 4 | meta] = (id >= 0 && id <= 65534 ? id : '\uffff') | type << 16;
            }
         }
      }

      this.layers = map == null ? null : layers(map);
      this.movesToSolid = this.layers != null && Arrays.asList(this.layers).contains(C_77523700.f_21649834);
   }

   private static C_77523700[] layers(IdMap map) {
      C_77523700[] out = null;

      for (int i = 0; i < LAYER_NAMES.length; i++) {
         List<IdMap.Matcher> list = map.layers.get(LAYER_NAMES[i]);
         if (list != null) {
            for (IdMap.Matcher m : list) {
               C_81592558 b = m.number >= 0 ? C_81592558.m_64320102(m.number) : C_81592558.f_83036452.m_65457132(new C_22168528(m.namespace, m.name));
               int bid = b == null ? -1 : C_81592558.m_63461719(b);
               if (bid > 0 && bid < 4096) {
                  if (out == null) {
                     out = new C_77523700[4096];
                  }

                  out[bid] = LAYERS[i];
               }
            }
         }
      }

      return out;
   }

   C_77523700 layer(C_81592558 b) {
      C_77523700[] l = this.layers;
      if (l == null) {
         return null;
      } else {
         int bid = C_81592558.m_63461719(b);
         return bid > 0 && bid < 4096 && l[bid] != null && !b.m_57757663() ? l[bid] : null;
      }
   }

   String dump() {
      StringBuilder sb = new StringBuilder();

      for (C_81592558 b : C_81592558.f_83036452) {
         int bid = C_81592558.m_63461719(b);
         if (bid >= 0 && bid < 4096) {
            for (int meta = 0; meta < 16; meta++) {
               int v = this.table[bid << 4 | meta];
               if ((v & 65535) != bid) {
                  sb.append(C_81592558.f_83036452.m_55287479(b))
                     .append(':')
                     .append(meta)
                     .append(' ')
                     .append(v & 65535)
                     .append(' ')
                     .append(v >>> 16)
                     .append('\n');
               }
            }
         }
      }

      return sb.toString();
   }

   private static IdMap.Matcher first(List<IdMap.Matcher> list, int meta, Map<String, String> props) {
      if (list != null) {
         for (IdMap.Matcher m : list) {
            if (m.matchesState(meta, props)) {
               return m;
            }
         }
      }

      return null;
   }

   int id(C_15815210 state) {
      C_81592558 b = state.m_41958956();
      int bid = C_81592558.m_63461719(b);
      if (bid >= 0 && bid < 4096) {
         int v = this.table[bid << 4 | b.m_14593609(state) & 15] & 65535;
         return v == 65535 ? -1 : v;
      } else {
         return -1;
      }
   }

   void tag(C_93396801 wr, int from, C_15815210 state, C_32594356 pos) {
      int to = wr.m_34710145();
      if (to > from && wr.m_94117291() == C_90362304.f_51724203) {
         C_81592558 b = state.m_41958956();
         int bid = C_81592558.m_63461719(b);
         int info = bid >= 0 && bid < 4096 ? this.table[bid << 4 | b.m_14593609(state) & 15] : '\uffff';
         info |= (pos.m_32364273() & 15) << 18 | (pos.m_62825721() & 15) << 22 | (pos.m_23514936() & 15) << 26;
         ByteBuffer bb = wr.m_95686520();
         int stride = 28;

         for (int v = from; v + 3 < to; v += 4) {
            int at = v * 28 + 15;
            if (this.separateAo) {
               byte a0 = bb.get(at);
               byte a1 = bb.get(at + 28);
               byte a2 = bb.get(at + 56);
               byte a3 = bb.get(at + 84);
               int c1 = at + 28 - 3;
               bb.put(c1, a0);
               bb.put(c1 + 1, a1);
               bb.put(c1 + 2, a2);
               bb.put(at + 56 - 3, a3);
            }

            bb.put(at, (byte)info);
            bb.put(at + 28, (byte)(info >>> 8));
            bb.put(at + 56, (byte)(info >>> 16));
            bb.put(at + 84, (byte)(info >>> 24));
         }
      }
   }
}
