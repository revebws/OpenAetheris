package dev.aetheris.shaders;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class OptionScreens {
   public static final String MAIN = "";
   public static final String PROFILE = "<profile>";
   public static final String EMPTY = "<empty>";
   private final Map<String, List<String>> screens = new LinkedHashMap<>();
   private final Map<String, Integer> columns = new HashMap<>();
   private final Set<String> sliders = new HashSet<>();
   private final Map<String, Map<String, String>> profiles = new LinkedHashMap<>();
   private final Map<String, Set<String>> disabled = new HashMap<>();
   private final Map<String, String> lang = new HashMap<>();
   private final ShaderOptions options;
   private static final String ENGLISH = "en_us";
   private static final int MOST_PROFILES_DEEP = 100;

   private OptionScreens(ShaderOptions options) {
      this.options = options;
   }

   public static OptionScreens read(ShaderPack pack, Map<String, String> macros) throws IOException {
      return read(pack, macros, "en_us");
   }

   public static OptionScreens read(ShaderPack pack, Map<String, String> macros, String language) throws IOException {
      OptionScreens s = new OptionScreens(pack.options());
      Map<String, String> raw = new LinkedHashMap<>();

      for (String l : PropertiesText.lines(pack.properties(), macros)) {
         int eq = l.indexOf(61);
         if (eq > 0) {
            raw.put(l.substring(0, eq).trim(), l.substring(eq + 1).trim());
         }
      }

      Map<String, List<String>> profileTokens = new LinkedHashMap<>();

      for (Entry<String, String> e : raw.entrySet()) {
         String k = e.getKey();
         List<String> tokens = tokens(e.getValue());
         if (k.equals("screen")) {
            s.screens.put("", tokens);
         } else if (k.equals("screen.columns")) {
            s.columns.put("", intOr(e.getValue(), 2));
         } else if (k.startsWith("screen.") && k.endsWith(".columns")) {
            s.columns.put(k.substring(7, k.length() - 8), intOr(e.getValue(), 2));
         } else if (k.startsWith("screen.")) {
            s.screens.put(k.substring(7), tokens);
         } else if (k.equals("sliders")) {
            s.sliders.addAll(tokens);
         } else if (k.startsWith("profile.")) {
            profileTokens.put(k.substring(8), tokens);
         }
      }

      for (String name : profileTokens.keySet()) {
         Map<String, String> values = new LinkedHashMap<>();
         Set<String> off = new HashSet<>();
         resolve(name, profileTokens, values, off, new HashSet<>(), 0);
         s.profiles.put(name, values);
         s.disabled.put(name, off);
      }

      s.labels(pack, "en_us");
      if (language != null && !language.equalsIgnoreCase("en_us")) {
         s.labels(pack, language);
      }

      if (!s.screens.containsKey("")) {
         List<String> all = new ArrayList<>();
         all.add("*");
         s.screens.put("", all);
      }

      return s;
   }

   private void labels(ShaderPack pack, String language) throws IOException {
      for (String f : pack.files().list("shaders/lang")) {
         if (f.equalsIgnoreCase(language + ".lang")) {
            for (String l : pack.files().readText("shaders/lang/" + f).replace("\r", "").split("\n")) {
               int eq = l.indexOf(61);
               if (!l.trim().startsWith("#") && eq > 0) {
                  this.lang.put(l.substring(0, eq).trim(), l.substring(eq + 1));
               }
            }

            return;
         }
      }
   }

   private static List<String> tokens(String v) {
      List<String> out = new ArrayList<>();

      for (String t : v.trim().split("\\s+")) {
         if (!t.isEmpty()) {
            out.add(t);
         }
      }

      return out;
   }

   private static int intOr(String v, int def) {
      try {
         return Math.max(1, Math.min(6, Integer.parseInt(v.trim())));
      } catch (NumberFormatException var3) {
         return def;
      }
   }

   private static void resolve(String name, Map<String, List<String>> all, Map<String, String> out, Set<String> off, Set<String> seen, int deep) {
      List<String> tokens = all.get(name);
      if (tokens != null && deep <= 100 && seen.add(name)) {
         for (String t : tokens) {
            if (t.startsWith("profile.")) {
               resolve(t.substring(8), all, out, off, seen, deep + 1);
            } else if (t.startsWith("!program.")) {
               off.add(t.substring(9));
            } else if (!t.startsWith("program.")) {
               if (t.startsWith("!")) {
                  out.put(t.substring(1), "false");
               } else {
                  int c = t.indexOf(58);
                  int e = t.indexOf(61);
                  int at = c <= 0 || e >= 0 && c >= e ? e : c;
                  if (at > 0) {
                     out.put(t.substring(0, at), t.substring(at + 1));
                  } else {
                     out.put(t, "true");
                  }
               }
            }
         }
      }
   }

   public List<String> entries(String screen) {
      List<String> raw = this.screens.get(screen);
      List<String> out = new ArrayList<>();
      if (raw == null) {
         return out;
      } else {
         for (String t : raw) {
            if (t.equals("*")) {
               Set<String> named = new HashSet<>();

               for (List<String> l : this.screens.values()) {
                  named.addAll(l);
               }

               for (ShaderOptions.Option o : this.options.all().values()) {
                  if (o.changeable() && !named.contains(o.name)) {
                     out.add(o.name);
                  }
               }
            } else if (t.equals("<profile>")) {
               if (!this.profiles.isEmpty()) {
                  out.add(t);
               }
            } else if (!t.equals("<empty>") && (!t.startsWith("[") || !t.endsWith("]"))) {
               ShaderOptions.Option ox = this.options.get(t);
               out.add(ox != null && !ox.ambiguous() ? t : "<empty>");
            } else {
               out.add(t);
            }
         }

         return out;
      }
   }

   public boolean hasScreen(String name) {
      return this.screens.containsKey(name);
   }

   public int columns(String screen, int entries) {
      Integer c = this.columns.get(screen);
      return c != null ? c : (entries > 18 ? 3 : 2);
   }

   public boolean slider(String option) {
      return this.sliders.contains(option);
   }

   List<String> unknown() {
      List<String> out = new ArrayList<>();

      for (Entry<String, Map<String, String>> p : this.profiles.entrySet()) {
         for (Entry<String, String> v : p.getValue().entrySet()) {
            ShaderOptions.Option o = this.options.get(v.getKey());
            if (o == null) {
               out.add("profile option " + v.getKey());
            } else if (!o.values.contains(v.getValue())) {
               out.add("profile value " + v.getKey() + "=" + v.getValue());
            }
         }

         for (String program : this.disabled.get(p.getKey())) {
            if (!ShaderPrograms.isProgram(program.substring(program.indexOf(47) + 1))) {
               out.add("profile program " + program);
            }
         }
      }

      for (List<String> entries : this.screens.values()) {
         for (String t : entries) {
            if (t.startsWith("[") && t.endsWith("]")) {
               if (!this.hasScreen(t.substring(1, t.length() - 1))) {
                  out.add("screen " + t);
               }
            } else if (!t.equals("*") && !t.equals("<profile>") && !t.equals("<empty>") && this.options.get(t) == null) {
               out.add("screen option " + t);
            }
         }
      }

      for (String tx : this.sliders) {
         if (this.options.get(tx) == null) {
            out.add("slider " + tx);
         }
      }

      return out;
   }

   public String optionLabel(String name) {
      return this.lang.getOrDefault("option." + name, name);
   }

   public String optionComment(String name) {
      String c = this.lang.get("option." + name + ".comment");
      if (c != null) {
         return c;
      } else {
         ShaderOptions.Option o = this.options.get(name);
         return o != null && o.comment != null ? ShaderOptions.LIST.matcher(o.comment).replaceAll("").trim() : "";
      }
   }

   public String valueLabel(String name, String value) {
      ShaderOptions.Option o = this.options.get(name);
      String v = this.lang.get("value." + name + "." + value);
      if (v == null) {
         v = o != null && o.isSwitch ? ("true".equals(value) ? "ON" : "OFF") : value;
      }

      return this.lang.getOrDefault("prefix." + name, "") + v + this.lang.getOrDefault("suffix." + name, "");
   }

   public String screenLabel(String name) {
      return this.lang.getOrDefault("screen." + name, name);
   }

   public String screenComment(String name) {
      return this.lang.getOrDefault("screen." + name + ".comment", "");
   }

   public List<String> profiles() {
      return new ArrayList<>(this.profiles.keySet());
   }

   public String profileLabel(String name) {
      return name == null ? "Custom" : this.lang.getOrDefault("profile." + name, name);
   }

   public String profileComment() {
      return this.lang.getOrDefault("profile.comment", "");
   }

   public String currentProfile(ShaderPack pack) {
      for (Entry<String, Map<String, String>> p : this.profiles.entrySet()) {
         boolean all = true;

         for (Entry<String, String> v : p.getValue().entrySet()) {
            String cur = pack.value(v.getKey());
            if (cur != null && !cur.toLowerCase(Locale.ROOT).equals(v.getValue().toLowerCase(Locale.ROOT))) {
               all = false;
               break;
            }
         }

         if (all) {
            return p.getKey();
         }
      }

      return null;
   }

   public Set<String> disabledPrograms(ShaderPack pack) {
      String p = this.currentProfile(pack);
      return p == null ? Collections.emptySet() : this.disabled.get(p);
   }

   public void applyProfile(ShaderPack pack, String name) {
      Map<String, String> values = this.profiles.get(name);
      if (values != null) {
         for (Entry<String, String> v : values.entrySet()) {
            pack.setValue(v.getKey(), v.getValue());
         }
      }
   }
}
