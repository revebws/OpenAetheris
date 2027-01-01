package dev.aetheris.stats;

import java.util.List;
import java.util.Locale;

public enum Game {
   BED_WARS,
   SKYWARS;

   public static Game of(String title) {
      String s = StatsText.plain(title).toUpperCase(Locale.ROOT).replace(" ", "");
      return s.startsWith("BEDWARS") ? BED_WARS : (s.startsWith("SKYWARS") ? SKYWARS : null);
   }

   public Game.Stage stage(List<String> lines) {
      int teams = 0;

      for (String line : lines) {
         String s = StatsText.plain(line).replaceAll("[^\\p{L}\\p{N}\\p{Punct} ]", "").trim().toLowerCase(Locale.ROOT);
         if (!s.matches("players: ?\\d+/\\d+.*") && !s.startsWith("starting in") && !s.startsWith("waiting")) {
            if (this != SKYWARS || !s.startsWith("players left:") && !s.startsWith("teams left:")) {
               if (this == BED_WARS && s.matches("[a-z] [a-z]+:.*")) {
                  teams++;
               }
               continue;
            }

            return Game.Stage.PLAYING;
         }

         return Game.Stage.WAITING;
      }

      return teams >= 2 ? Game.Stage.PLAYING : Game.Stage.LOBBY;
   }

   public boolean begins(String line) {
      String s = line.trim();
      return this == BED_WARS
         ? s.startsWith("Protect your bed and destroy the enemy beds")
         : s.startsWith("Cages opened!") || s.startsWith("Gather resources and equipment on your");
   }

   public static enum Stage {
      LOBBY,
      WAITING,
      PLAYING;
   }
}
