package dev.aetheris.stats;

import java.util.Locale;

public final class StatsText {
   private static final char STAR = '✫';
   private static final char SKYWARS_STAR = '✯';
   private static final String[] RAINBOW = new String[]{"§c", "§6", "§e", "§a", "§b", "§d", "§5"};
   private static final String BED_WARS = "7f6b234d95";
   private static final String SKYWARS = "7f6b2349d5";
   private static final String UNKNOWN = "§7-";

   private StatsText() {
   }

   public static String level(PlayerStats s, Game game) {
      if (game == Game.BED_WARS) {
         return bracketed(s.bedWars().stars(), 100, "7f6b234d95", '✫');
      } else {
         PlayerStats.SkyWars sw = s.skyWars();
         return sw.shown().isEmpty() ? bracketed(sw.level(), 10, "7f6b2349d5", '✯') : sw.shown().trim();
      }
   }

   private static String bracketed(int level, int prestige, String colors, char star) {
      if (level < 0) {
         return "§7[-]";
      } else if (level < prestige * colors.length()) {
         return "§" + colors.charAt(level / prestige) + "[" + level + star + "]";
      } else {
         String digits = Integer.toString(level);
         StringBuilder b = new StringBuilder("§5[");

         for (int i = 0; i < digits.length(); i++) {
            b.append(RAINBOW[i % RAINBOW.length]).append(digits.charAt(i));
         }

         return b.append(RAINBOW[digits.length() % RAINBOW.length]).append(star).append("§5]").toString();
      }
   }

   public static double fkdr(PlayerStats s) {
      return PlayerStats.ratio(s.bedWars().finalKills(), s.bedWars().finalDeaths());
   }

   public static double kdr(PlayerStats s, Game game) {
      return game == Game.BED_WARS
         ? PlayerStats.ratio(s.bedWars().kills(), s.bedWars().deaths())
         : PlayerStats.ratio(s.skyWars().kills(), s.skyWars().deaths());
   }

   public static String value(PlayerStats s, Game game, StatsText.Value value) {
      boolean bed = game == Game.BED_WARS;
      PlayerStats.BedWars bw = s.bedWars();
      PlayerStats.SkyWars sw = s.skyWars();

      return switch (value) {
         case FKDR -> bed ? ratio(fkdr(s), 1.0) : value(s, game, StatsText.Value.KDR);
         case KDR -> ratio(kdr(s, game), bed ? 2.0 : 1.5);
         case WLR -> ratio(bed ? PlayerStats.ratio(bw.wins(), bw.losses()) : PlayerStats.ratio(sw.wins(), sw.losses()), bed ? 1.0 : 3.0);
         case WINS -> count(bed ? bw.wins() : sw.wins());
         case KILLS -> count(bed ? bw.finalKills() : sw.kills());
         case STREAK -> bed ? count(bw.streak()) : "§7-";
         case LEVEL -> count(s.level());
      };
   }

   private static String ratio(double v, double strength) {
      if (Double.isNaN(v)) {
         return "§7-";
      } else {
         double is = v * strength;
         String color = is < 1.0 ? "§8" : (is < 2.0 ? "§7" : (is < 3.0 ? "§a" : (is < 5.0 ? "§2" : (is < 7.5 ? "§e" : (is < 12.0 ? "§c" : "§4")))));
         return color + String.format(Locale.ROOT, v < 100.0 ? "%.2f" : "%.0f", v);
      }
   }

   private static String count(long v) {
      return v < 0L ? "§7-" : "§f" + String.format(Locale.ROOT, "%,d", v);
   }

   public static String row(PlayerStats s, Game game, String row, String name, boolean ranks, StatsText.Value value, String format) {
      if (s.isNick()) {
         return row + " §7: §cNick";
      } else if (!format.isBlank()) {
         return own(s, game, row, name, format);
      } else {
         String rank = ranks && !s.rank().isEmpty() && plain(row).indexOf(91) < 0 ? s.rank() + " " : "";
         return level(s, game) + " " + rank + "§r" + row + " §7: " + value(s, game, value);
      }
   }

   private static String own(PlayerStats s, Game game, String row, String name, String format) {
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < format.length(); i++) {
         char c = format.charAt(i);
         if (c == '&' && i + 1 < format.length() && isCode(format.charAt(i + 1))) {
            b.append('§').append(Character.toLowerCase(format.charAt(++i)));
         } else {
            int end = c == '%' ? format.indexOf(37, i + 1) : -1;
            String token = end < 0 ? null : token(s, game, row, name, format.substring(i + 1, end).toUpperCase(Locale.ROOT));
            if (token == null) {
               b.append(c);
            } else {
               b.append(token);
               i = end;
            }
         }
      }

      return b.toString();
   }

   private static String token(PlayerStats s, Game game, String row, String name, String token) {
      return switch (token) {
         case "STAR", "STARS" -> level(s, game);
         case "RANK" -> s.rank();
         case "NAME", "USERNAME" -> colorBefore(row, name) + name;
         case "ROW" -> row;
         case "FKDR" -> value(s, game, StatsText.Value.FKDR);
         case "KDR" -> value(s, game, StatsText.Value.KDR);
         case "WLR" -> value(s, game, StatsText.Value.WLR);
         case "WINS" -> value(s, game, StatsText.Value.WINS);
         case "KILLS" -> value(s, game, StatsText.Value.KILLS);
         case "STREAK" -> value(s, game, StatsText.Value.STREAK);
         case "LEVEL" -> value(s, game, StatsText.Value.LEVEL);
         default -> null;
      };
   }

   public static String colorBefore(String text, String name) {
      int at = text.indexOf(name);
      String before = at < 0 ? text : text.substring(0, at);
      int i = before.length() - 2;

      while (true) {
         label33: {
            if (i >= 0) {
               if (before.charAt(i) != 167) {
                  break label33;
               }

               char c = Character.toLowerCase(before.charAt(i + 1));
               if (c != 'r') {
                  if (c >= '0' && c <= '9' || c >= 'a' && c <= 'f') {
                     return "§" + c;
                  }
                  break label33;
               }
            }

            return "§f";
         }

         i--;
      }
   }

   public static boolean hidden(String row) {
      return row.indexOf("§k") >= 0 || row.indexOf("§K") >= 0;
   }

   static String color(String text) {
      return text.length() > 1 && text.charAt(0) == 167 ? text.substring(0, 2) : "§7";
   }

   public static String plain(String text) {
      StringBuilder b = new StringBuilder(text.length());

      for (int i = 0; i < text.length(); i++) {
         if (text.charAt(i) == 167) {
            i++;
         } else {
            b.append(text.charAt(i));
         }
      }

      return b.toString();
   }

   static String clean(String text) {
      StringBuilder b = new StringBuilder(text.length());

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if ((c == 167 || c == '&') && i + 1 < text.length() && isCode(text.charAt(i + 1))) {
            char code = Character.toLowerCase(text.charAt(++i));
            if (code != 'k') {
               b.append('§').append(code);
            }
         } else if (c >= ' ' && c != 167 && c != 127) {
            b.append(c);
         }
      }

      return b.toString();
   }

   private static boolean isCode(char c) {
      return "0123456789abcdefklmnor".indexOf(Character.toLowerCase(c)) >= 0;
   }

   public static enum Value {
      FKDR("FKDR"),
      KDR("KDR"),
      WLR("WLR"),
      WINS("Wins"),
      KILLS("Kills"),
      STREAK("Winstreak"),
      LEVEL("Hypixel level");

      private final String label;

      private Value(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
