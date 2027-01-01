package dev.aetheris.mc189.shaders;

import dev.aetheris.shaders.IdMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_72103717;

final class ShadersEntities {
   private final Map<String, Integer> byName = new HashMap<>();
   private final Map<Integer, Integer> byNumber = new HashMap<>();
   private final Map<Class<?>, Integer> byClass = new IdentityHashMap<>();
   final List<String> errors;

   ShadersEntities(IdMap map) {
      this.errors = map == null ? Collections.emptyList() : map.errors;
      if (map != null) {
         for (IdMap.Matcher m : map.matchers) {
            if (m.number >= 0) {
               this.byNumber.putIfAbsent(m.number, m.id);
            } else if ("minecraft".equals(m.namespace)) {
               this.byName.putIfAbsent(m.name, m.id);
            }
         }
      }
   }

   int id(C_42232651 e) {
      Class<?> c = e.getClass();
      Integer v = this.byClass.get(c);
      if (v == null) {
         v = this.lookup(e);
         this.byClass.put(c, v);
      }

      return v;
   }

   private int lookup(C_42232651 e) {
      int number = C_72103717.m_73828329(e);
      String name = C_72103717.m_81044490(e);
      if (name != null) {
         Integer v = this.byName.get(name.toLowerCase(Locale.ROOT));
         if (v != null) {
            return v;
         }
      }

      Integer v = this.byNumber.get(number);
      return v != null ? v : number;
   }
}
