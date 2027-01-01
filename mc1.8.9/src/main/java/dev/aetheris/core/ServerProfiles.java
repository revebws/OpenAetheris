package dev.aetheris.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;

public final class ServerProfiles {
   public static final String ELSEWHERE = "*";
   public static final String KEEP = "";
   private final Map<String, String> ties = new LinkedHashMap<>();
   private String loaded;
   private Runnable changeListener = () -> {};

   void setChangeListener(Runnable listener) {
      this.changeListener = listener == null ? () -> {} : listener;
   }

   public String loaded() {
      return this.loaded;
   }

   void loaded(String profile) {
      if (!Objects.equals(profile, this.loaded)) {
         this.loaded = profile;
         this.changeListener.run();
      }
   }

   public Map<String, String> all() {
      return Collections.unmodifiableMap(this.ties);
   }

   public String get(String key) {
      return this.ties.get(key);
   }

   public void tie(String key, String profile) {
      if (key != null && !key.isEmpty()) {
         String before = profile == null ? this.ties.remove(key) : this.ties.put(key, profile);
         if (profile == null ? before != null : !profile.equals(before)) {
            this.changeListener.run();
         }
      }
   }

   public String forServer(String typed) {
      String key = ServerAddress.key(typed);

      while (!key.isEmpty()) {
         String profile = this.ties.get(key);
         if (profile != null) {
            return profile.equals("") ? null : profile;
         }

         int dot = key.indexOf(46);
         if (dot < 0 || key.indexOf(58) >= 0) {
            break;
         }

         key = key.substring(dot + 1);
      }

      return this.ties.get("*");
   }

   public void profileDeleted(String profile) {
      if (this.ties.values().removeIf(p -> p.equalsIgnoreCase(profile))) {
         this.changeListener.run();
      }
   }

   public void profileRenamed(String from, String to) {
      boolean tied = from.equalsIgnoreCase(this.loaded);
      if (tied) {
         this.loaded = to;
      }

      for (Entry<String, String> e : this.ties.entrySet()) {
         if (e.getValue().equalsIgnoreCase(from)) {
            e.setValue(to);
            tied = true;
         }
      }

      if (tied) {
         this.changeListener.run();
      }
   }

   JsonObject save() {
      JsonObject out = new JsonObject();

      for (Entry<String, String> e : this.ties.entrySet()) {
         out.addProperty(e.getKey(), e.getValue());
      }

      return out;
   }

   void load(JsonElement in) {
      this.ties.clear();
      if (in != null && in.isJsonObject()) {
         for (Entry<String, JsonElement> e : in.getAsJsonObject().entrySet()) {
            if (!e.getKey().isEmpty() && e.getValue().isJsonPrimitive()) {
               String profile = e.getValue().getAsString();
               if (!profile.trim().isEmpty() || profile.equals("") && !e.getKey().equals("*")) {
                  this.ties.put(e.getKey(), profile);
               }
            }
         }
      }
   }
}
