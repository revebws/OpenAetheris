package dev.aetheris.shaders;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class PropertiesText {
   private static final int MOST_LEVELS = 200;
   private static final int MOST_VALUES = 100000;

   private PropertiesText() {
   }

   public static Map<String, String> macros(String defines) {
      Map<String, String> m = new HashMap<>();

      for (String l : defines.split("\n")) {
         l = l.trim();
         if (l.startsWith("#define ")) {
            String rest = l.substring(8).trim();
            int sp = rest.indexOf(32);
            m.put(sp < 0 ? rest : rest.substring(0, sp), sp < 0 ? "" : rest.substring(sp + 1).trim());
         }
      }

      return m;
   }

   public static List<String> lines(String text, Map<String, String> macros) {
      List<String> out = new ArrayList<>();
      StringBuilder entry = new StringBuilder();
      boolean continued = false;

      for (String l : active(text, macros)) {
         String t = stripLeading(l);
         if (continued || !t.isEmpty() && t.charAt(0) != '#' && t.charAt(0) != '!') {
            continued = endsInBackslash(t);
            entry.append(t, 0, continued ? t.length() - 1 : t.length());
            if (!continued) {
               add(out, entry);
            }
         }
      }

      add(out, entry);
      return out;
   }

   private static void add(List<String> out, StringBuilder entry) {
      String e = entry.toString().trim();
      entry.setLength(0);
      if (!e.isEmpty()) {
         out.add(keyed(e));
      }
   }

   private static String stripLeading(String s) {
      int i = 0;

      while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
         i++;
      }

      return s.substring(i);
   }

   private static boolean endsInBackslash(String s) {
      int n = 0;

      while (n < s.length() && s.charAt(s.length() - 1 - n) == '\\') {
         n++;
      }

      return n % 2 == 1;
   }

   private static String keyed(String e) {
      int i = 0;

      while (i < e.length() && e.charAt(i) != '=' && e.charAt(i) != ':' && !Character.isWhitespace(e.charAt(i))) {
         i += e.charAt(i) == '\\' ? 2 : 1;
      }

      if (i >= e.length()) {
         return e.indexOf(61) >= 0 ? e : e + "=";
      } else {
         int j = i;

         while (j < e.length() && Character.isWhitespace(e.charAt(j))) {
            j++;
         }

         if (j < e.length() && (e.charAt(j) == '=' || e.charAt(j) == ':')) {
            j++;
         }

         return e.substring(0, i) + "=" + e.substring(j).trim();
      }
   }

   private static List<String> active(String text, Map<String, String> macros) {
      Map<String, String> defs = new HashMap<>(macros);
      List<String> out = new ArrayList<>();
      Deque<boolean[]> stack = new ArrayDeque<>();
      boolean active = true;

      for (String l : text.replace("\r", "").split("\n", -1)) {
         String t = l.trim();
         if (t.startsWith("#")) {
            String d = t.substring(1).trim();
            String word = d.split("[\\s(]", 2)[0];
            String arg = d.substring(word.length()).trim();
            switch (word) {
               case "if":
               case "ifdef":
               case "ifndef":
                  boolean v = word.equals("if") ? eval(arg, defs) != 0.0 : word.equals("ifdef") == defs.containsKey(firstWord(arg));
                  stack.push(new boolean[]{active && v, v, active});
                  active = active && v;
                  continue;
               case "elif":
                  if (!stack.isEmpty()) {
                     boolean[] s = stack.peek();
                     boolean v_128 = !s[1] && eval(arg, defs) != 0.0;
                     s[1] |= v_128;
                     s[0] = s[2] && v_128;
                     active = s[0];
                  }
                  continue;
               case "else":
                  if (!stack.isEmpty()) {
                     boolean[] s = stack.peek();
                     boolean v_137 = !s[1];
                     s[1] = true;
                     s[0] = s[2] && v_137;
                     active = s[0];
                  }
                  continue;
               case "endif":
                  if (!stack.isEmpty()) {
                     active = stack.pop()[2];
                  }
                  continue;
               case "define":
                  if (active) {
                     int sp = arg.indexOf(32);
                     defs.put(sp < 0 ? arg : arg.substring(0, sp), sp < 0 ? "" : arg.substring(sp + 1).trim());
                  }
                  continue;
               case "undef":
                  if (active) {
                     defs.remove(firstWord(arg));
                  }
                  continue;
            }
         }

         if (active) {
            out.add(l);
         }
      }

      return out;
   }

   private static String firstWord(String s) {
      String[] w = s.trim().split("\\s+", 2);
      return w.length == 0 ? "" : w[0];
   }

   public static boolean condition(String expr, Map<String, String> defs) {
      Map<String, String> m = new HashMap<>();

      for (Entry<String, String> e : defs.entrySet()) {
         m.put(e.getKey(), e.getValue().isEmpty() ? "1" : e.getValue());
      }

      m.put("true", "1");
      m.put("false", "0");
      return eval(expr, m) != 0.0;
   }

   static double eval(String expr, Map<String, String> defs) {
      try {
         return new PropertiesText.Cond(expr, defs, 0, new int[2]).or();
      } catch (RuntimeException var3) {
         return 0.0;
      }
   }

   private static final class Cond {
      private final String s;
      private final Map<String, String> defs;
      private final int depth;
      private final int[] used;
      private int i;

      Cond(String s, Map<String, String> defs, int depth, int[] used) {
         this.s = s;
         this.defs = defs;
         this.depth = depth;
         this.used = used;
      }

      private void ws() {
         while (this.i < this.s.length() && Character.isWhitespace(this.s.charAt(this.i))) {
            this.i++;
         }
      }

      private boolean eat(String op) {
         this.ws();
         if (this.s.startsWith(op, this.i)) {
            this.i = this.i + op.length();
            return true;
         } else {
            return false;
         }
      }

      double or() {
         double v = this.and();

         while (this.eat("||")) {
            double r = this.and();
            v = v == 0.0 && r == 0.0 ? 0.0 : 1.0;
         }

         return v;
      }

      double and() {
         double v = this.equality();

         while (this.eat("&&")) {
            double r = this.equality();
            v = v != 0.0 && r != 0.0 ? 1.0 : 0.0;
         }

         return v;
      }

      double equality() {
         double v = this.relational();

         while (true) {
            while (!this.eat("==")) {
               if (!this.eat("!=")) {
                  return v;
               }

               v = v != this.relational() ? 1.0 : 0.0;
            }

            v = v == this.relational() ? 1.0 : 0.0;
         }
      }

      double relational() {
         double v = this.additive();

         while (true) {
            while (!this.eat("<=")) {
               if (this.eat(">=")) {
                  v = v >= this.additive() ? 1.0 : 0.0;
               } else if (this.eat("<")) {
                  v = v < this.additive() ? 1.0 : 0.0;
               } else {
                  if (!this.eat(">")) {
                     return v;
                  }

                  v = v > this.additive() ? 1.0 : 0.0;
               }
            }

            v = v <= this.additive() ? 1.0 : 0.0;
         }
      }

      double additive() {
         double v = this.multiplicative();

         while (true) {
            while (!this.eat("+")) {
               if (!this.peekMinus()) {
                  return v;
               }

               this.i++;
               v -= this.multiplicative();
            }

            v += this.multiplicative();
         }
      }

      private boolean peekMinus() {
         this.ws();
         return this.i < this.s.length() && this.s.charAt(this.i) == '-';
      }

      double multiplicative() {
         double v = this.unary();

         while (true) {
            while (!this.eat("*")) {
               if (!this.eat("/")) {
                  if (!this.eat("%")) {
                     return v;
                  }

                  double r = this.unary();
                  v = r == 0.0 ? 0.0 : v % r;
               } else {
                  double r = this.unary();
                  v = r == 0.0 ? 0.0 : (isInt(v) && isInt(r) ? (long)v / (long)r : v / r);
               }
            }

            v *= this.unary();
         }
      }

      private static boolean isInt(double v) {
         return v == Math.rint(v);
      }

      double unary() {
         if (++this.used[1] > 200) {
            throw new IllegalArgumentException("nested too deep");
         } else {
            double v = this.signed();
            this.used[1]--;
            return v;
         }
      }

      private double signed() {
         if (this.eat("!")) {
            return this.unary() == 0.0 ? 1.0 : 0.0;
         } else if (this.eat("-")) {
            return -this.unary();
         } else {
            return this.eat("+") ? this.unary() : this.primary();
         }
      }

      double primary() {
         if (++this.used[0] > 100000) {
            throw new IllegalArgumentException("too long");
         } else {
            this.ws();
            if (this.eat("(")) {
               double v = this.or();
               this.eat(")");
               return v;
            } else {
               int st = this.i;

               while (
                  this.i < this.s.length()
                     && (Character.isLetterOrDigit(this.s.charAt(this.i)) || this.s.charAt(this.i) == '_' || this.s.charAt(this.i) == '.')
               ) {
                  this.i++;
               }

               String w = this.s.substring(st, this.i);
               if (w.isEmpty()) {
                  throw new IllegalArgumentException("expression");
               } else if (!w.equals("defined")) {
                  char c0 = w.charAt(0);
                  if (!Character.isDigit(c0) && c0 != '.') {
                     String v = this.defs.get(w);
                     return v != null && !v.isEmpty() && this.depth <= 16 ? new PropertiesText.Cond(v, this.defs, this.depth + 1, this.used).or() : 0.0;
                  } else {
                     return number(w);
                  }
               } else {
                  boolean paren = this.eat("(");
                  this.ws();
                  int a = this.i;

                  while (this.i < this.s.length() && (Character.isLetterOrDigit(this.s.charAt(this.i)) || this.s.charAt(this.i) == '_')) {
                     this.i++;
                  }

                  String name = this.s.substring(a, this.i);
                  if (paren) {
                     this.eat(")");
                  }

                  return this.defs.containsKey(name) ? 1.0 : 0.0;
               }
            }
         }
      }

      private static double number(String w) {
         String n = w;

         while (!n.isEmpty() && "uUlLfF".indexOf(n.charAt(n.length() - 1)) >= 0) {
            n = n.substring(0, n.length() - 1);
         }

         try {
            return !n.startsWith("0x") && !n.startsWith("0X") ? Double.parseDouble(n) : Long.parseLong(n.substring(2), 16);
         } catch (NumberFormatException var3) {
            return 0.0;
         }
      }
   }
}
