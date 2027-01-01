package dev.aetheris.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;

public final class HeightLimits {
   private static final String MAP = "map:";
   private static final int LONGEST = 48;
   private static final String[] TOO_HIGH = new String[]{
      "height limit", "build limit", "build height", "maximum height", "max height", "too high", "any higher"
   };
   private final Map<String, Map<String, Integer>> servers = new TreeMap<>();

   public static String map(String line) {
      String s = line.replaceAll("§.", "").replaceAll("[^\\p{L}\\p{N}\\p{Punct} ]", "").trim();
      if (!s.toLowerCase(Locale.ROOT).startsWith("map:")) {
         return null;
      } else {
         String name = s.substring("map:".length()).trim();
         return !name.isEmpty() && name.length() <= 48 ? name : null;
      }
   }

   public static boolean refuses(String line) {
      String s = line.toLowerCase(Locale.ROOT);
      if (s.indexOf(58) < 0 && s.length() < 100) {
         for (String part : TOO_HIGH) {
            if (s.contains(part)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public int of(String server, String map) {
      Map<String, Integer> maps = this.servers.get(server);
      Integer y = maps == null ? null : maps.get(map);
      return y == null ? -1 : y;
   }

   public boolean refused(String server, String map, int y) {
      int known = this.of(server, map);
      if (y >= 0 && (known < 0 || known > y)) {
         this.servers.computeIfAbsent(server, k -> new TreeMap<>()).put(map, y);
         return true;
      } else {
         return false;
      }
   }

   public boolean allowed(String server, String map, int y) {
      int known = this.of(server, map);
      if (known >= 0 && known <= y) {
         this.servers.get(server).remove(map);
         return true;
      } else {
         return false;
      }
   }

   public JsonObject toJson() {
      JsonObject out = new JsonObject();
      this.servers.forEach((server, maps) -> {
         JsonObject of = new JsonObject();
         maps.forEach(of::addProperty);
         if (!maps.isEmpty()) {
            out.add(server, of);
         }
      });
      return out;
   }

   public void load(JsonObject in) {
      for (Entry<String, JsonElement> server : in.entrySet()) {
         if (server.getValue().isJsonObject()) {
            for (Entry<String, JsonElement> map : server.getValue().getAsJsonObject().entrySet()) {
               JsonElement y = map.getValue();
               if (y.isJsonPrimitive() && y.getAsJsonPrimitive().isNumber() && y.getAsDouble() >= 0.0 && y.getAsDouble() <= 256.0) {
                  this.refused(server.getKey(), map.getKey(), y.getAsInt());
               }
            }
         }
      }
   }
}
