package dev.aetheris.core;

import java.util.function.Predicate;

public final class ProfileTexts {
   private ProfileTexts() {
   }

   public static String copyName(String name, Predicate<String> taken) {
      int i = 2;

      while (true) {
         String end = " " + i;
         String to = name.substring(0, Math.min(name.length(), 32 - end.length())).stripTrailing() + end;
         if (!taken.test(to)) {
            return to;
         }

         i++;
      }
   }

   public static String key(String profile, ProfileStore.Change change) {
      boolean loaded = change != null && change.what() != ProfileStore.Switch.MISSING;
      return "Profile \""
         + profile.replace("§", "")
         + "\" "
         + (
            !loaded
               ? "could not be loaded"
               : (change.what() == ProfileStore.Switch.SAME ? "is loaded already" : "loaded")
                  + (change.sent().isEmpty() ? "" : " without the messages it would send")
         );
   }

   public static String about(String key, String saved, boolean keyBinds) {
      return (key == null ? "" : "Key " + key + ". ") + "Saved " + saved + (keyBinds ? ", with key binds" : "");
   }
}
