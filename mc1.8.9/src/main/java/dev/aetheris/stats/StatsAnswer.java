package dev.aetheris.stats;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Locale;
import java.util.UUID;

public final class StatsAnswer {
   private static final int[] SKYWARS_FIRST = new int[]{0, 10, 25, 50, 75, 100, 250, 500, 750, 1000, 1250, 1500, 1750, 2000, 2500, 3000, 3500, 4000, 4500};
   private static final int SKYWARS_LEVEL = 5000;
   private static final int[] BED_WARS_FIRST = new int[]{500, 1000, 2000, 3500};
   private static final int BED_WARS_LEVEL = 5000;
   private static final int BED_WARS_PRESTIGE = 487000;
   private static final int LONGEST = 24;
   private static final String[] COLORS = new String[]{
      "BLACK",
      "DARK_BLUE",
      "DARK_GREEN",
      "DARK_AQUA",
      "DARK_RED",
      "DARK_PURPLE",
      "GOLD",
      "GRAY",
      "DARK_GRAY",
      "BLUE",
      "GREEN",
      "AQUA",
      "RED",
      "LIGHT_PURPLE",
      "YELLOW",
      "WHITE"
   };

   private StatsAnswer() {
   }

   public static boolean unknownAccount(String body) {
      JsonObject root = object(body);
      return root != null && isTrue(root, "success") && root.has("player") && root.get("player").isJsonNull();
   }

   public static PlayerStats read(UUID id, String body) {
      JsonObject root = object(body);
      JsonObject player = root != null && isTrue(root, "success") ? child(root, "player") : null;
      if (player != null && id.toString().replace("-", "").equalsIgnoreCase(text(player, "uuid").replace("-", ""))) {
         JsonObject stats = child(player, "stats");
         return new PlayerStats(
            text(player, "displayname"), rank(player), level(player), bedWars(player, child(stats, "Bedwars")), skyWars(child(stats, "SkyWars"))
         );
      } else {
         return null;
      }
   }

   private static PlayerStats.BedWars bedWars(JsonObject player, JsonObject bw) {
      long stars = number(child(player, "achievements"), "bedwars_level");
      long experience = number(bw, "Experience");
      if (stars < 0L && experience >= 0L) {
         stars = bedWarsStars(experience);
      }

      return new PlayerStats.BedWars(
         small(stars),
         number(bw, "final_kills_bedwars"),
         number(bw, "final_deaths_bedwars"),
         number(bw, "kills_bedwars"),
         number(bw, "deaths_bedwars"),
         number(bw, "wins_bedwars"),
         number(bw, "losses_bedwars"),
         number(bw, "winstreak")
      );
   }

   private static PlayerStats.SkyWars skyWars(JsonObject sw) {
      long experience = number(sw, "skywars_experience");
      int level = experience < 0L ? -1 : skyWarsLevel(experience);
      String shown = "";

      for (String key : new String[]{"levelFormattedWithBrackets", "levelFormatted"}) {
         String text = StatsText.clean(text(sw, key));
         if (shown.isEmpty() && !text.isEmpty() && text.length() <= 48 && levelIn(text) == level) {
            shown = key.equals("levelFormatted") ? StatsText.color(text) + "[" + text + StatsText.color(text) + "]" : text;
         }
      }

      return new PlayerStats.SkyWars(level, shown, number(sw, "kills"), number(sw, "deaths"), number(sw, "wins"), number(sw, "losses"));
   }

   private static int levelIn(String text) {
      String digits = StatsText.plain(text).replaceAll("[^0-9]", "");
      return !digits.isEmpty() && digits.length() <= 6 ? Integer.parseInt(digits) : -1;
   }

   public static int skyWarsLevel(long experience) {
      long left = experience;

      for (int i = 0; i < SKYWARS_FIRST.length; i++) {
         if (left < SKYWARS_FIRST[i]) {
            return i;
         }

         left -= SKYWARS_FIRST[i];
      }

      return small(SKYWARS_FIRST.length + left / 5000L);
   }

   public static int bedWarsStars(long experience) {
      long stars = experience / 487000L * 100L;
      long left = experience % 487000L;

      for (int cost : BED_WARS_FIRST) {
         if (left < cost) {
            return small(stars);
         }

         left -= cost;
         stars++;
      }

      return small(stars + left / 5000L);
   }

   private static int level(JsonObject player) {
      JsonElement e = player.get("networkExp");

      try {
         double experience = e != null && e.isJsonPrimitive() ? e.getAsDouble() : -1.0;
         return experience >= 0.0 && experience < 1.0E15 ? Math.max(1, (int)((Math.sqrt(2.0 * experience + 30625.0) - 125.0) / 50.0)) : -1;
      } catch (NumberFormatException var4) {
         return -1;
      }
   }

   private static String rank(JsonObject player) {
      String prefix = StatsText.clean(text(player, "prefix"));
      if (!StatsText.plain(prefix).isBlank() && prefix.length() <= 48) {
         return prefix.trim();
      } else {
         String staff = text(player, "rank").toUpperCase(Locale.ROOT);
         if (staff.equals("YOUTUBER")) {
            return "§c[§fYOUTUBE§c]";
         } else if (!staff.equals("STAFF") && !staff.equals("ADMIN") && !staff.equals("GAME_MASTER") && !staff.equals("MODERATOR")) {
            String plus = colorOf(text(player, "rankPlusColor"), "§c");
            if (text(player, "monthlyPackageRank").equalsIgnoreCase("SUPERSTAR")) {
               String c = colorOf(text(player, "monthlyRankColor"), "§6");
               return c + "[MVP" + plus + "++" + c + "]";
            } else {
               String bought = text(player, "newPackageRank");
               if (bought.isEmpty() || bought.equalsIgnoreCase("NONE")) {
                  bought = text(player, "packageRank");
               }

               String var5 = bought.toUpperCase(Locale.ROOT);

               return switch (var5) {
                  case "MVP_PLUS" -> "§b[MVP" + plus + "+§b]";
                  case "MVP" -> "§b[MVP]";
                  case "VIP_PLUS" -> "§a[VIP§6+§a]";
                  case "VIP" -> "§a[VIP]";
                  default -> "";
               };
            }
         } else {
            return "§c[STAFF]";
         }
      }
   }

   private static String colorOf(String name, String otherwise) {
      for (int i = 0; i < COLORS.length; i++) {
         if (COLORS[i].equalsIgnoreCase(name)) {
            return "§" + Integer.toHexString(i);
         }
      }

      return otherwise;
   }

   private static int small(long v) {
      return (int)Math.min(v, 1000000L);
   }

   private static JsonObject object(String body) {
      try {
         JsonElement e = new JsonParser().parse(body);
         return e.isJsonObject() ? e.getAsJsonObject() : null;
      } catch (StackOverflowError | RuntimeException var2) {
         return null;
      }
   }

   private static JsonObject child(JsonObject o, String key) {
      JsonElement e = o == null ? null : o.get(key);
      return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
   }

   private static String text(JsonObject o, String key) {
      JsonElement e = o == null ? null : o.get(key);
      return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
   }

   private static boolean isTrue(JsonObject o, String key) {
      return text(o, key).equalsIgnoreCase("true");
   }

   private static long number(JsonObject o, String key) {
      JsonElement e = o == null ? null : o.get(key);

      try {
         double v = e != null && e.isJsonPrimitive() ? e.getAsDouble() : -1.0;
         return v >= 0.0 && v < 1.0E15 ? (long)v : -1L;
      } catch (NumberFormatException var5) {
         return -1L;
      }
   }
}
