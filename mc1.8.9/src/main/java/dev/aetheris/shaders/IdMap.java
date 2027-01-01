package dev.aetheris.shaders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class IdMap {
   public final List<IdMap.Matcher> matchers = new ArrayList<>();
   public final Map<String, List<IdMap.Matcher>> layers = new HashMap<>();
   public final List<String> errors = new ArrayList<>();

   public static IdMap read(List<String> lines, String prefix) {
      IdMap m = new IdMap();

      for (String l : lines) {
         int eq = l.indexOf(61);
         if (eq > 0) {
            String key = l.substring(0, eq).trim();
            String value = l.substring(eq + 1).trim();
            if (key.startsWith("layer.")) {
               List<IdMap.Matcher> list = m.layers.computeIfAbsent(key.substring(6), k -> new ArrayList<>());

               for (String tok : value.split("\\s+")) {
                  IdMap.Matcher x = m.parse(-1, tok);
                  if (x != null) {
                     list.add(x);
                  }
               }
            } else if (key.startsWith(prefix + ".")) {
               int id;
               try {
                  id = Integer.parseInt(key.substring(prefix.length() + 1).trim());
               } catch (NumberFormatException var14) {
                  m.errors.add(key + ": not a number");
                  continue;
               }

               for (String tokx : value.split("\\s+")) {
                  IdMap.Matcher x = m.parse(id, tokx);
                  if (x != null) {
                     m.matchers.add(x);
                  }
               }
            }
         }
      }

      return m;
   }

   private IdMap.Matcher parse(int id, String tok) {
      try {
         return this.matcher(id, tok);
      } catch (RuntimeException var4) {
         this.errors.add(tok + ": not understood");
         return null;
      }
   }

   private IdMap.Matcher matcher(int id, String tok) {
      if (tok.isEmpty()) {
         return null;
      } else {
         String[] parts = tok.split(":");
         if (parts.length == 0) {
            throw new IllegalArgumentException(tok);
         } else {
            int i;
            IdMap.Matcher x;
            if (isNumber(parts[0])) {
               x = new IdMap.Matcher(id, null, null, Integer.parseInt(parts[0]));
               i = 1;
            } else if (parts.length >= 2 && !parts[1].contains("=") && !isMetaList(parts[1])) {
               x = new IdMap.Matcher(id, parts[0].toLowerCase(Locale.ROOT), parts[1].toLowerCase(Locale.ROOT), -1);
               i = 2;
            } else {
               x = new IdMap.Matcher(id, "minecraft", parts[0].toLowerCase(Locale.ROOT), -1);
               i = 1;
            }

            for (; i < parts.length; i++) {
               String p = parts[i];
               int e = p.indexOf(61);
               if (e > 0) {
                  Set<String> vals = new HashSet<>();

                  for (String v : p.substring(e + 1).split(",")) {
                     vals.add(v.trim().toLowerCase(Locale.ROOT));
                  }

                  x.properties.put(p.substring(0, e).trim().toLowerCase(Locale.ROOT), vals);
               } else {
                  if (!isMetaList(p)) {
                     this.errors.add(tok + ": not understood");
                     return null;
                  }

                  if (x.metas == null) {
                     x.metas = new HashSet<>();
                  }

                  for (String r : p.split(",")) {
                     int dash = r.indexOf(45);
                     if (dash > 0) {
                        int a = Integer.parseInt(r.substring(0, dash));
                        int b = Integer.parseInt(r.substring(dash + 1));
                        if (b < a) {
                           throw new IllegalArgumentException(tok);
                        }

                        for (int k = a; k <= b && k < 65536; k++) {
                           x.metas.add(k);
                        }
                     } else {
                        x.metas.add(Integer.parseInt(r));
                     }
                  }
               }
            }

            return x;
         }
      }
   }

   private static boolean isNumber(String s) {
      if (s.isEmpty()) {
         return false;
      } else {
         for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
               return false;
            }
         }

         return true;
      }
   }

   private static boolean isMetaList(String s) {
      if (s.isEmpty()) {
         return false;
      } else {
         for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c) && c != ',' && c != '-') {
               return false;
            }
         }

         return Character.isDigit(s.charAt(0));
      }
   }

   public static final class Matcher {
      public final int id;
      public final String namespace;
      public final String name;
      public final int number;
      public final Map<String, Set<String>> properties = new HashMap<>();
      public Set<Integer> metas;

      Matcher(int id, String namespace, String name, int number) {
         this.id = id;
         this.namespace = namespace;
         this.name = name;
         this.number = number;
      }

      public boolean matchesState(int meta, Map<String, String> state) {
         if (this.metas != null && !this.metas.contains(meta)) {
            return false;
         } else {
            for (Entry<String, Set<String>> p : this.properties.entrySet()) {
               String v = state.get(p.getKey());
               if (v == null || !p.getValue().contains(v)) {
                  return false;
               }
            }

            return true;
         }
      }
   }
}
