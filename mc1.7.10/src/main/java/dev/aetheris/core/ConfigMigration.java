package dev.aetheris.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.module.GuiScaleModule;

public final class ConfigMigration {
   private static final String[] MOVED = new String[]{
      "hold", "sword", "noShake", "shake", "scaleX", "scaleY", "scaleZ", "leftHand", "bucket", "hideTitles", "moveTitles", "titleX", "titleY"
   };

   private ConfigMigration() {
   }

   private static void motionBlur(JsonObject mods) {
      JsonObject module = object(mods, "motionblur");
      JsonObject old = module == null ? null : object(module, "settings");
      if (old != null && old.has("strength")) {
         if (!old.has("length")) {
            old.addProperty("length", blurLength(number(old, "strength", 50.0)));
         }

         old.remove("strength");
      }
   }

   static int blurLength(double strength) {
      double percent = Math.max(10.0, Math.min(100.0, strength));
      double fade = Math.log(0.725) / Math.log(0.5 + 0.45 * percent / 100.0);
      return (int)Math.round(Math.min(100.0, 16.0 * fade));
   }

   static void placeWhileMining(JsonObject mods) {
      JsonObject module = object(mods, "placewhilemining");
      if (module != null && !mods.has("placefirst")) {
         module.remove("onAtFirst");
         module.addProperty("enabled", true);
         mods.add("placefirst", module);
      }
   }

   private static void keystrokes(JsonObject mods) {
      JsonObject module = object(mods, "keystrokes");
      JsonObject own = module == null ? null : object(module, "settings");
      if (own != null && !own.has("pressedFill") && !bool(own, "background", true)) {
         own.addProperty("pressedFill", false);
      }
   }

   public static void modules(JsonObject mods) {
      motionBlur(mods);
      mods.remove("placewhilemining");
      keystrokes(mods);
      JsonObject anim = object(mods, "animations");
      JsonObject old = anim == null ? null : object(anim, "settings");
      if (old != null && legacy(old)) {
         boolean on = bool(anim, "enabled", false);
         double shake = bool(old, "noShake", false) ? 0.0 : number(old, "shake", 100.0) / 100.0;
         if (on && shake < 1.0 && !mods.has("hurtcam")) {
            JsonObject hurtCam = module(mods, "hurtcam");
            hurtCam.addProperty("enabled", true);
            settings(hurtCam).addProperty("intensity", Math.max(0.0, shake));
         }

         double sx = number(old, "scaleX", 1.0);
         double sy = number(old, "scaleY", 1.0);
         double sz = number(old, "scaleZ", 1.0);
         boolean left = bool(old, "leftHand", false);
         boolean bucket = bool(old, "bucket", false);
         if (on && (sx != 1.0 || sy != 1.0 || sz != 1.0 || left || bucket)) {
            JsonObject itemSize = module(mods, "itemsize");
            JsonObject s = settings(itemSize);
            putIfAbsent(s, "width", percent(sx));
            putIfAbsent(s, "height", percent(sy));
            putIfAbsent(s, "depth", percent(sz));
            if (!s.has("leftHand")) {
               s.addProperty("leftHand", left);
            }

            if (!s.has("bucket")) {
               s.addProperty("bucket", bucket);
            }

            itemSize.addProperty("enabled", true);
         }

         boolean hide = bool(old, "hideTitles", false);
         double tx = number(old, "titleX", 0.0);
         double ty = number(old, "titleY", 0.0);
         boolean move = bool(old, "moveTitles", false) && (tx != 0.0 || ty != 0.0);
         if (on && (hide || move)) {
            JsonObject title = module(mods, "title");
            JsonObject sxx = settings(title);
            if (!bool(title, "enabled", false)) {
               sxx.addProperty("scale", 100);
            }

            if (hide) {
               sxx.addProperty("title", false);
               sxx.addProperty("subtitle", false);
            }

            if (move) {
               sxx.addProperty("x", tx);
               sxx.addProperty("y", ty);
            }

            title.addProperty("enabled", true);
         }

         if (!old.has("items")) {
            old.addProperty("items", bool(old, "hold", true));
         }

         if (!on) {
            old.addProperty("drops", false);
         }

         for (String key : MOVED) {
            old.remove(key);
         }
      }
   }

   static boolean hotbar(JsonObject root, ModuleManager manager) {
      if (manager.get("guiscale") instanceof GuiScaleModule module) {
         JsonObject overlay = object(root, "overlay");
         JsonObject hotbar = overlay == null ? null : object(overlay, "hotbar");
         JsonObject mods = object(root, "modules");
         if (hotbar != null && hotbar.has("scale") && mods != null) {
            double scale = Math.max(0.4F, Math.min(4.0, number(hotbar, "scale", 1.0)));
            hotbar.remove("scale");
            if (!Double.isNaN(scale) && !(Math.abs(scale - 1.0) < 0.001)) {
               mods.add("guiscale", module.withHotbar(object(mods, "guiscale"), scale));
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   static boolean beforeGuiScale(JsonObject root, ModuleManager manager) {
      JsonObject mods = object(root, "modules");
      return manager.get("guiscale") != null && object(root, "overlay") != null && mods != null && !mods.has("guiscale");
   }

   static boolean guiScaleOn(JsonObject root) {
      JsonObject mods = object(root, "modules");
      JsonObject module = mods == null ? null : object(mods, "guiscale");
      JsonElement on = module == null ? null : module.get("enabled");
      return on != null && on.isJsonPrimitive() && on.getAsBoolean();
   }

   private static boolean legacy(JsonObject settings) {
      for (String key : MOVED) {
         if (settings.has(key)) {
            return true;
         }
      }

      return false;
   }

   private static int percent(double scale) {
      return (int)Math.max(10L, Math.min(300L, Math.round(scale * 100.0)));
   }

   private static void putIfAbsent(JsonObject o, String key, int value) {
      if (!o.has(key)) {
         o.addProperty(key, value);
      }
   }

   private static JsonObject module(JsonObject mods, String id) {
      JsonObject m = object(mods, id);
      if (m == null) {
         m = new JsonObject();
         m.addProperty("enabled", false);
         mods.add(id, m);
      }

      return m;
   }

   private static JsonObject settings(JsonObject module) {
      JsonObject s = object(module, "settings");
      if (s == null) {
         s = new JsonObject();
         module.add("settings", s);
      }

      return s;
   }

   private static JsonObject object(JsonObject parent, String key) {
      JsonElement e = parent.get(key);
      return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
   }

   private static boolean bool(JsonObject o, String key, boolean fallback) {
      JsonElement e = o.get(key);
      return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : fallback;
   }

   private static double number(JsonObject o, String key, double fallback) {
      JsonElement e = o.get(key);
      return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsDouble() : fallback;
   }
}
