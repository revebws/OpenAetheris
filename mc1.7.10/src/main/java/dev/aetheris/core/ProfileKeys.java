package dev.aetheris.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;

public final class ProfileKeys {
   private final TreeMap<String, Integer> keys = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
   private String last;
   private Runnable changeListener = () -> {};

   void setChangeListener(Runnable listener) {
      this.changeListener = listener == null ? () -> {} : listener;
   }

   public int get(String profile) {
      return this.keys.getOrDefault(profile, 0);
   }

   public void set(String profile, int key) {
      Integer before = key == 0 ? this.keys.remove(profile) : this.keys.put(profile, key);
      if (key != (before == null ? 0 : before)) {
         this.changeListener.run();
      }
   }

   public List<String> with(int key) {
      List<String> out = new ArrayList<>();
      this.keys.forEach((profile, k) -> {
         if (key != 0 && k == key) {
            out.add(profile);
         }
      });
      return out;
   }

   public String pressed(int key) {
      List<String> profiles = this.with(key);
      if (profiles.isEmpty()) {
         return null;
      } else {
         int next = 0;

         for (int i = 0; i + 1 < profiles.size(); i++) {
            if (profiles.get(i).equalsIgnoreCase(this.last)) {
               next = i + 1;
            }
         }

         this.last = profiles.get(next);
         return this.last;
      }
   }

   public void profileDeleted(String profile) {
      this.set(profile, 0);
   }

   public void profileRenamed(String from, String to) {
      if (from.equalsIgnoreCase(this.last)) {
         this.last = to;
      }

      Integer key = this.keys.remove(from);
      if (key != null) {
         this.keys.put(to, key);
         this.changeListener.run();
      }
   }

   JsonObject save() {
      JsonObject out = new JsonObject();

      for (Entry<String, Integer> e : this.keys.entrySet()) {
         out.addProperty(e.getKey(), e.getValue());
      }

      return out;
   }

   void load(JsonElement in) {
      this.keys.clear();
      if (in != null && in.isJsonObject()) {
         for (Entry<String, JsonElement> e : in.getAsJsonObject().entrySet()) {
            if (!e.getKey().trim().isEmpty()
               && e.getValue().isJsonPrimitive()
               && e.getValue().getAsJsonPrimitive().isNumber()
               && (int)e.getValue().getAsDouble() != 0) {
               this.keys.put(e.getKey(), (int)e.getValue().getAsDouble());
            }
         }
      }
   }
}
