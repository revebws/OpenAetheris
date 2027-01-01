package dev.aetheris.mc189.shaders;

import dev.aetheris.shaders.IdMap;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

final class ShadersItems {
   private final IdMap map;
   private final Map<C_98888256, Boolean> named = new IdentityHashMap<>();
   private final int air;
   final List<String> errors;

   ShadersItems(IdMap map) {
      this.map = map;
      this.errors = map == null ? Collections.emptyList() : map.errors;
      int a = -1;
      if (map != null) {
         for (IdMap.Matcher m : map.matchers) {
            if (m.number == 0 || "minecraft".equals(m.namespace) && "air".equals(m.name)) {
               a = m.id;
               break;
            }
         }
      }

      this.air = a;
   }

   int id(C_88708284 stack) {
      if (stack != null && stack.m_23235460() != null) {
         C_98888256 item = stack.m_23235460();
         int number = C_98888256.m_18004261(item);
         Boolean any = this.map == null ? Boolean.FALSE : this.named.get(item);
         if (Boolean.FALSE.equals(any)) {
            return number;
         } else {
            C_22168528 key = C_98888256.f_01608225.m_55287479(item);
            String ns = key == null ? "" : key.m_28565097().toLowerCase(Locale.ROOT);
            String name = key == null ? "" : key.m_88974028().toLowerCase(Locale.ROOT);
            int meta = stack.m_21098843();
            boolean seen = false;

            for (IdMap.Matcher m : this.map.matchers) {
               boolean same = m.number >= 0 ? m.number == number : ns.equals(m.namespace) && name.equals(m.name);
               if (same) {
                  seen = true;
                  if (m.metas == null || m.metas.contains(meta)) {
                     if (any == null) {
                        this.named.put(item, Boolean.TRUE);
                     }

                     return m.id;
                  }
               }
            }

            if (any == null) {
               this.named.put(item, seen);
            }

            return number;
         }
      } else {
         return this.air;
      }
   }
}
