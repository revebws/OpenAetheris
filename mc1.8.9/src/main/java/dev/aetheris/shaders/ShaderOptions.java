package dev.aetheris.shaders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ShaderOptions {
   static final Set<String> CONST_OPTIONS = new HashSet<>(
      Arrays.asList(
         "shadowMapResolution",
         "shadowDistance",
         "shadowDistanceRenderMul",
         "shadowIntervalSize",
         "generateShadowMipmap",
         "generateShadowColorMipmap",
         "shadowHardwareFiltering",
         "shadowHardwareFiltering0",
         "shadowHardwareFiltering1",
         "shadowtex0Mipmap",
         "shadowtexMipmap",
         "shadowtex1Mipmap",
         "shadowcolor0Mipmap",
         "shadowColor0Mipmap",
         "shadowcolor1Mipmap",
         "shadowColor1Mipmap",
         "shadowtex0Nearest",
         "shadowtexNearest",
         "shadow0MinMagNearest",
         "shadowtex1Nearest",
         "shadow1MinMagNearest",
         "shadowcolor0Nearest",
         "shadowColor0Nearest",
         "shadowColor0MinMagNearest",
         "shadowcolor1Nearest",
         "shadowColor1Nearest",
         "shadowColor1MinMagNearest",
         "wetnessHalflife",
         "drynessHalflife",
         "eyeBrightnessHalflife",
         "centerDepthHalflife",
         "sunPathRotation",
         "ambientOcclusionLevel",
         "superSamplingLevel",
         "noiseTextureResolution"
      )
   );
   private static final Pattern SWITCH = Pattern.compile("^\\s*+(//)?+\\s*+#define\\s++(\\w++)\\s*+(//.*+)?+$");
   private static final Pattern VALUE = Pattern.compile("^\\s*+#define\\s++(\\w++)\\s++(-?+[\\w.+-]++)\\s*+(//.*+)?+$");
   private static final Pattern CONST = Pattern.compile("^\\s*+const\\s++(int|float|bool)\\s++(\\w++)\\s*+=\\s*+(-?+[\\w.+-]++)\\s*+;\\s*+(//.*+)?+$");
   private static final Pattern TESTED = Pattern.compile("#\\s*+ifn?def\\s++(\\w++)");
   static final Pattern LIST = Pattern.compile("\\[([^\\[\\]]*+)\\]");
   private final Map<String, ShaderOptions.Option> options = new LinkedHashMap<>();

   public static boolean blursMotion(Map<String, String> defines) {
      for (Entry<String, String> d : defines.entrySet()) {
         String name = d.getKey().replace("_", "").toLowerCase(Locale.ROOT);
         if (name.equals("motionblur")
            || name.equals("motionblurring")
            || name.equals("enablemotionblur")
            || name.equals("motionblurenabled")
            || name.equals("cameramotionblur")) {
            String v = d.getValue();
            if (!v.equals("0") && !v.equals("0.0") && !v.equalsIgnoreCase("false") && !v.equalsIgnoreCase("off")) {
               return true;
            }
         }
      }

      return false;
   }

   public void scan(String source) {
      Set<String> tested = new HashSet<>();
      Matcher t = TESTED.matcher(source);

      while (t.find()) {
         tested.add(t.group(1));
      }

      for (String line : source.split("\n", -1)) {
         String l = line.endsWith("\r") ? line.substring(0, line.length() - 1) : line;
         if (l.indexOf(35) >= 0 || l.contains("const")) {
            Matcher m = VALUE.matcher(l);
            if (m.matches()) {
               String comment = m.group(3);
               this.add(new ShaderOptions.Option(m.group(1), false, m.group(2), values(m.group(2), comment), tooltip(comment), false));
            } else {
               m = SWITCH.matcher(l);
               if (m.matches()) {
                  String name = m.group(2);
                  if (tested.contains(name)) {
                     boolean on = m.group(1) == null;
                     this.add(new ShaderOptions.Option(name, true, on ? "true" : "false", Arrays.asList("false", "true"), tooltip(m.group(3)), false));
                  }
               } else {
                  m = CONST.matcher(l);
                  if (m.matches() && CONST_OPTIONS.contains(m.group(2))) {
                     String comment = m.group(4);
                     boolean bool = m.group(1).equals("bool");
                     List<String> vals = bool ? Arrays.asList("false", "true") : values(m.group(3), comment);
                     this.add(new ShaderOptions.Option(m.group(2), bool, m.group(3), vals, tooltip(comment), true));
                  }
               }
            }
         }
      }
   }

   private void add(ShaderOptions.Option o) {
      ShaderOptions.Option old = this.options.get(o.name);
      if (old == null) {
         this.options.put(o.name, o);
      } else if (!old.defaultValue.equals(o.defaultValue)) {
         old.ambiguous = true;
      } else if (old.values.size() < 2 && o.values.size() > 1) {
         o.ambiguous = old.ambiguous;
         this.options.put(o.name, o);
      }
   }

   private static List<String> values(String def, String comment) {
      List<String> out = new ArrayList<>();
      if (comment != null) {
         Matcher m = LIST.matcher(comment);
         if (m.find()) {
            for (String v : m.group(1).trim().split("\\s+")) {
               if (!v.isEmpty() && !out.contains(v)) {
                  out.add(v);
               }
            }
         }
      }

      if (!out.contains(def)) {
         out.add(def);
      }

      return Collections.unmodifiableList(out);
   }

   private static String tooltip(String comment) {
      if (comment == null) {
         return "";
      } else {
         String c = comment.substring(2);
         c = LIST.matcher(c).replaceAll("");
         return c.trim();
      }
   }

   public Map<String, ShaderOptions.Option> all() {
      return Collections.unmodifiableMap(this.options);
   }

   public ShaderOptions.Option get(String name) {
      return this.options.get(name);
   }

   public String apply(String source, Map<String, String> values) {
      if (values.isEmpty()) {
         return source;
      } else {
         StringBuilder out = new StringBuilder(source.length() + 64);

         for (String line : source.split("\n", -1)) {
            out.append(this.applyLine(line, values)).append('\n');
         }

         out.setLength(out.length() - 1);
         return out.toString();
      }
   }

   private String applyLine(String line, Map<String, String> values) {
      if (line.indexOf(35) < 0 && !line.contains("const")) {
         return line;
      } else {
         Matcher m = VALUE.matcher(line);
         if (m.matches()) {
            String v = this.chosen(m.group(1), values);
            return v == null ? line : line.substring(0, m.start(2)) + v + line.substring(m.end(2));
         } else {
            m = SWITCH.matcher(line);
            if (m.matches()) {
               String v = this.chosen(m.group(2), values);
               if (v == null) {
                  return line;
               } else {
                  String comment = m.group(3) == null ? "" : " " + m.group(3);
                  return (v.equals("true") ? "#define " : "// #define ") + m.group(2) + comment;
               }
            } else {
               m = CONST.matcher(line);
               if (m.matches()) {
                  String v = this.chosen(m.group(2), values);
                  return v == null ? line : line.substring(0, m.start(3)) + v + line.substring(m.end(3));
               } else {
                  return line;
               }
            }
         }
      }
   }

   private String chosen(String name, Map<String, String> values) {
      ShaderOptions.Option o = this.options.get(name);
      if (o != null && !o.ambiguous) {
         String v = values.get(name);
         return v != null && !v.equals(o.defaultValue) && o.values.contains(v) ? v : null;
      } else {
         return null;
      }
   }

   public static final class Option {
      public final String name;
      public final boolean isSwitch;
      public final String defaultValue;
      public final List<String> values;
      public final String comment;
      public final boolean isConst;
      boolean ambiguous;

      Option(String name, boolean isSwitch, String defaultValue, List<String> values, String comment, boolean isConst) {
         this.name = name;
         this.isSwitch = isSwitch;
         this.defaultValue = defaultValue;
         this.values = values;
         this.comment = comment;
         this.isConst = isConst;
      }

      public boolean changeable() {
         return !this.ambiguous && this.values.size() > 1;
      }

      public boolean ambiguous() {
         return this.ambiguous;
      }
   }
}
