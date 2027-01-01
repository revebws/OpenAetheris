package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.TextSetting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_87604186;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97929192;

public final class NickHider extends Module {
   private static final int MOST_CODES = 16;
   public final TextSetting nick = this.add(new TextSetting("nick", "Shown name", "You", 32)).describe("Shown instead of your account name.");
   Supplier<String> account = NickHider::accountName;
   Supplier<String> player = NickHider::playerName;
   private volatile NickHider.Words words = new NickHider.Words(1, "", "", "");
   private final ThreadLocal<int[]> real = ThreadLocal.withInitial(() -> new int[1]);

   public NickHider() {
      super("nickhider", "Nick Hider", "Shows another name in place of yours, on your screen only.", Category.VISUAL, false);
   }

   private static String accountName() {
      Minecraft mc = Minecraft.m_20213497();
      C_87604186 session = mc == null ? null : mc.m_69521290();
      return session != null && session.m_46001946() != null ? session.m_46001946() : "";
   }

   private static String playerName() {
      Minecraft mc = Minecraft.m_20213497();
      C_97929192 player = mc == null ? null : mc.f_28396371;
      String name = player != null && player.m_37763343() != null ? player.m_37763343().getName() : null;
      return name == null ? "" : name;
   }

   private NickHider.Words words() {
      String a = this.account.get();
      String p = this.player.get();
      String n = this.nick.get();
      NickHider.Words w = this.words;
      if (!n.equals(w.nick) || !a.equals(w.account) || !p.equals(w.player)) {
         synchronized (this) {
            this.words = w = new NickHider.Words(this.words.version + 1, a, p, n);
         }
      }

      return w;
   }

   public int state() {
      return this.isEnabled() ? this.words().version : 0;
   }

   public <T> T real(Supplier<T> work) {
      int[] depth = this.real.get();
      depth[0]++;

      Object var3;
      try {
         var3 = work.get();
      } finally {
         depth[0]--;
      }

      return (T)var3;
   }

   public boolean isReal() {
      return this.real.get()[0] > 0;
   }

   public String apply(String text) {
      if (text != null && this.isEnabled()) {
         NickHider.Words w = this.words();
         long m = w.next(text, 0, null);
         if (m >= 0L && !this.isReal()) {
            StringBuilder b = new StringBuilder(text.length() + 8);

            int from;
            for (from = 0; m >= 0L; m = w.next(text, from, null)) {
               b.append(text, from, start(m)).append(w.nick);
               from = end(m);
               codes(text, start(m), from, b);
            }

            return b.append(text, from, text.length()).toString();
         } else {
            return text;
         }
      } else {
         return text;
      }
   }

   public C_95231345 apply(C_95231345 message) {
      if (message != null && this.isEnabled()) {
         List<C_95231345> parts = new ArrayList<>();
         ((Iterable<C_95231345>)message).iterator().forEachRemaining(parts::add);
         int[] starts = new int[parts.size()];
         StringBuilder all = new StringBuilder();

         for (int i = 0; i < starts.length; i++) {
            starts[i] = all.length();
            all.append(parts.get(i).m_88189027());
         }

         String text = all.toString();
         NickHider.Words w = this.words();
         long m = w.next(text, 0, starts);
         if (m >= 0L && !this.isReal()) {
            C_95231345 shown = new C_69136080("");
            StringBuilder b = new StringBuilder();

            for (int i = 0; i < starts.length; i++) {
               int from = starts[i];
               int to = i + 1 < starts.length ? starts[i + 1] : text.length();
               b.setLength(0);

               while (m >= 0L && start(m) < to) {
                  if (start(m) >= from) {
                     b.append(text, from, start(m)).append(w.nick);
                     from = start(m);
                  }

                  int stop = Math.min(end(m), to);
                  codes(text, from, stop, b);
                  from = stop;
                  if (end(m) > to) {
                     break;
                  }

                  m = w.next(text, end(m), starts);
               }

               b.append(text, from, to);
               C_95231345 part = new C_69136080(b.toString());
               part.m_37197707(parts.get(i).m_07293437().m_62285286());
               shown.m_17670681(part);
            }

            return shown;
         } else {
            return message;
         }
      } else {
         return message;
      }
   }

   private static void codes(String text, int from, int to, StringBuilder out) {
      for (int i = from; i < to; i++) {
         if (text.charAt(i) == 167) {
            out.append(text, i, Math.min(i + 2, to));
            i++;
         }
      }
   }

   public NickHider.Shown shown(String text) {
      if (text != null && this.isEnabled()) {
         NickHider.Words w = this.words();
         long m = w.next(text, 0, null);
         if (m < 0L) {
            return null;
         } else {
            StringBuilder b = new StringBuilder(text.length() + 8);
            List<Integer> spans = new ArrayList<>();

            int from;
            for (from = 0; m >= 0L; m = w.next(text, from, null)) {
               b.append(text, from, start(m));
               int at = b.length();
               b.append(w.nick);
               from = end(m);
               codes(text, start(m), from, b);
               spans.addAll(List.of(start(m), from, at, b.length()));
            }

            b.append(text, from, text.length());
            return new NickHider.Shown(b.toString(), spans.stream().mapToInt(Integer::intValue).toArray());
         }
      } else {
         return null;
      }
   }

   private static int start(long match) {
      return (int)(match >>> 32);
   }

   private static int end(long match) {
      return (int)match;
   }

   private static long find(char[][] names, String text, int from, int[] parts) {
      if (names.length == 0) {
         return -1L;
      } else {
         int i = from;

         for (int n = text.length(); i < n; i++) {
            char c = Character.toLowerCase(text.charAt(i));

            for (char[] name : names) {
               if (c == name[0]) {
                  int end = endOf(name, text, i);
                  if (end >= 0 && (!nameChar(text, i - 1) || begins(parts, i)) && (!nameChar(text, end) || begins(parts, end))) {
                     return (long)i << 32 | end;
                  }
               }
            }
         }

         return -1L;
      }
   }

   private static int endOf(char[] name, String text, int i) {
      int k = 0;
      int codes = 0;
      int n = text.length();

      while (i < n) {
         char c = text.charAt(i);
         if (c == 167 && k > 0) {
            if (++codes > 16) {
               return -1;
            }

            i += 2;
         } else {
            codes = 0;
            if (Character.toLowerCase(c) != name[k]) {
               return -1;
            }

            i++;
            if (++k == name.length) {
               return i;
            }
         }
      }

      return -1;
   }

   private static boolean begins(int[] parts, int i) {
      return parts != null && Arrays.binarySearch(parts, i) >= 0;
   }

   private static boolean nameChar(String text, int i) {
      if (i >= 0 && i < text.length()) {
         if (i >= 1 && text.charAt(i - 1) == 167) {
            return false;
         } else {
            char c = text.charAt(i);
            return c == '_' || c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
         }
      } else {
         return false;
      }
   }

   public static final class Shown {
      public final String text;
      private final int[] spans;

      private Shown(String text, int[] spans) {
         this.text = text;
         this.spans = spans;
      }

      public int shown(int real) {
         return this.map(real, 0, 2);
      }

      public int real(int shown) {
         return this.map(shown, 2, 0);
      }

      private int map(int at, int from, int to) {
         int moved = 0;

         for (int i = 0; i < this.spans.length; i += 4) {
            int start = this.spans[i + from];
            int end = this.spans[i + from + 1];
            if (at <= start) {
               break;
            }

            int length = this.spans[i + to + 1] - this.spans[i + to];
            if (at < end) {
               return this.spans[i + to] + Math.round((float)(at - start) * length / (end - start));
            }

            moved = this.spans[i + to + 1] - end;
         }

         return at + moved;
      }
   }

   private static final class Words {
      final int version;
      final String account;
      final String player;
      final String nick;
      final char[][] names;
      final int[] inNick;

      Words(int version, String account, String player, String nick) {
         this.version = version;
         this.account = account;
         this.player = player;
         this.nick = nick;
         List<char[]> list = new ArrayList<>();

         for (String name : new String[]{account, player}) {
            if (!name.isEmpty() && (list.isEmpty() || !name.equalsIgnoreCase(account))) {
               char[] lower = name.toCharArray();

               for (int i = 0; i < lower.length; i++) {
                  lower[i] = Character.toLowerCase(lower[i]);
               }

               list.add(lower);
            }
         }

         this.names = list.toArray(new char[0][]);
         int[] at = new int[nick.length()];
         int n = 0;

         for (long m = NickHider.find(this.names, nick, 0, null); m >= 0L; m = NickHider.find(this.names, nick, NickHider.end(m), null)) {
            at[n++] = NickHider.start(m);
         }

         this.inNick = Arrays.copyOf(at, n);
      }

      long next(String text, int from, int[] parts) {
         label22:
         while (true) {
            long m = NickHider.find(this.names, text, from, parts);
            if (m >= 0L) {
               for (int in : this.inNick) {
                  int nickAt = NickHider.start(m) - in;
                  if (nickAt >= from && text.startsWith(this.nick, nickAt)) {
                     from = nickAt + this.nick.length();
                     continue label22;
                  }
               }
            }

            return m;
         }
      }
   }
}
