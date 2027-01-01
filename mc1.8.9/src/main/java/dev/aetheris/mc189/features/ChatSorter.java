package dev.aetheris.mc189.features;

import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class ChatSorter {
   private static final String RANK = "\\[[A-Z+]{2,10}\\] ";
   private static final String NAME = "\\w{1,16}";
   private static final Pattern PRIVATE = Pattern.compile("(?:From|To) (?:\\[[A-Z+]{2,10}\\] )?\\w{1,16}: .*", 32);
   private static final Pattern ARROW = Pattern.compile("\\[(?:me -> .{1,40}|.{1,40} -> me)\\] .*", 34);
   private static final Pattern RANKED = Pattern.compile("(?:.* )?\\[[A-Z+]{2,10}\\] \\w{1,16}");
   private static final Pattern PARTY_WORD = Pattern.compile("\\bparty\\b", 2);

   private ChatSorter() {
   }

   static int writerEnd(String text) {
      int colon = text.indexOf(": ");
      int open = text.indexOf(60);
      int close = open < 0 ? -1 : text.indexOf("> ", open);
      boolean named = close > 0 && (colon < 0 || close < colon) && text.indexOf(32, open) > close;
      return named ? close : colon;
   }

   static String writer(String text) {
      int end = writerEnd(text);
      return end <= 0 ? null : (text.charAt(end) == '>' ? text.substring(text.indexOf(60) + 1, end) : name(text.substring(0, end)));
   }

   static boolean hasWord(String lowerText, String lowerWord, int from) {
      boolean head = word(lowerWord.charAt(0));
      boolean tail = word(lowerWord.charAt(lowerWord.length() - 1));

      for (int at = lowerText.indexOf(lowerWord, from); at >= 0; at = lowerText.indexOf(lowerWord, at + 1)) {
         int end = at + lowerWord.length();
         if ((!head || at == 0 || !word(lowerText.charAt(at - 1))) && (!tail || end == lowerText.length() || !word(lowerText.charAt(end)))) {
            return true;
         }
      }

      return false;
   }

   private static boolean word(char c) {
      return c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_';
   }

   public static ChatSorter.Kind kind(String text, String key, boolean hypixel, Predicate<String> online) {
      if (key != null) {
         if (key.startsWith("commands.message.display.")) {
            return ChatSorter.Kind.PRIVATE;
         }

         if (key.equals("chat.type.text") || key.equals("chat.type.emote") || key.equals("chat.type.announcement")) {
            return ChatSorter.Kind.PLAYERS;
         }
      }

      if (!ARROW.matcher(text).matches() && (!hypixel || !PRIVATE.matcher(text).matches())) {
         if (hypixel) {
            if (text.startsWith("Party > ") || text.startsWith("P > ")) {
               return ChatSorter.Kind.PARTY;
            }

            if (text.startsWith("Guild > ") || text.startsWith("G > ") || text.startsWith("Officer > ") || text.startsWith("O > ")) {
               return ChatSorter.Kind.GUILD;
            }
         }

         int end = writerEnd(text);
         if (end > 0) {
            String writer = text.substring(0, end);
            return text.charAt(end) != '>' && !online.test(name(writer)) && (!hypixel || !RANKED.matcher(writer).matches())
               ? ChatSorter.Kind.GAME
               : ChatSorter.Kind.PLAYERS;
         } else {
            return hypixel && PARTY_WORD.matcher(text).find() ? ChatSorter.Kind.PARTY : ChatSorter.Kind.GAME;
         }
      } else {
         return ChatSorter.Kind.PRIVATE;
      }
   }

   static String name(String writer) {
      int end = trimmed(writer, writer.length());
      int start = 0;

      while (start < end && writer.charAt(start) <= ' ') {
         start++;
      }

      while (end > start && writer.charAt(end - 1) == ']') {
         int tag = writer.lastIndexOf(91, end - 1);
         if (tag <= start) {
            break;
         }

         end = trimmed(writer, tag);
      }

      return writer.substring(Math.max(start, writer.lastIndexOf(32, end - 1) + 1), end);
   }

   private static int trimmed(String text, int end) {
      while (end > 0 && text.charAt(end - 1) <= ' ') {
         end--;
      }

      return end;
   }

   public static enum Kind {
      GAME,
      PLAYERS,
      PARTY,
      GUILD,
      PRIVATE;
   }

   public static enum Preset {
      LOBBY("(?: >>> )?\\[[A-Z+]{2,10}\\] \\w{1,16} [a-z]+(?: [a-z]+)? the lobby!(?: <<<)?"),
      FRIENDS("Friend > \\w{1,16} (?:joined|left)\\."),
      GUILD("Guild > \\w{1,16} (?:joined|left)\\."),
      PARTY("(?:\\[[A-Z+]{2,10}\\] )?\\w{1,16} (?:joined|has left) the party\\."),
      GIFTS(
         "[^\\w ]{1,3} (?:\\[[A-Z+]{2,10}\\] )?\\w{1,16} gifted (?:the [A-Z+]+ rank|\\d+ Days? of [A-Z+]+) to \\w{1,16}! [^\\w ]{1,3}|They have gifted \\d+ ranks? so far!"
      ),
      REWARDS("You have \\d+ unclaimed (?:leveling|achievement) rewards?!|Click here to view them!"),
      WATCHDOG(
         "\\[WATCHDOG ANNOUNCEMENT\\]|Watchdog has banned [\\d,]+ players? in the last 7 days\\.|Staff have banned an additional [\\d,]+ in the last 7 days\\.|Blacklisted modifications are a bannable offense!"
      ),
      DIVIDERS("\\s*(?:-{10,}\\s*)?");

      private final Pattern pattern;

      private Preset(String pattern) {
         this.pattern = Pattern.compile(pattern);
      }

      public boolean matches(String text) {
         return this.pattern.matcher(text).matches();
      }
   }
}
