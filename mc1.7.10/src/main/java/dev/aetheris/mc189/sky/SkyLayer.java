package dev.aetheris.mc189.sky;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.unmapped.C_22168528;

final class SkyLayer {
   static final int DAY = 24000;
   final C_22168528 texture;
   final SkyLayer.Blend blend;
   final boolean rotate;
   final float speed;
   final float axisX;
   final float axisY;
   final float axisZ;
   final boolean timed;
   final int startIn;
   final int endIn;
   final int startOut;
   final int endOut;
   final boolean clear;
   final boolean rain;
   final boolean thunder;
   final int[] days;
   final int daysLoop;
   final Set<String> biomes;
   final boolean biomesInverted;
   final int[] heights;
   final float transition;
   float condition = -1.0F;
   private static final Pattern RANGE = Pattern.compile("\\(?(-?\\d+)\\)?(?:-\\(?(-?\\d+)\\)?)?");

   private SkyLayer(C_22168528 texture, Properties p) {
      this.texture = texture;
      this.blend = parseBlend(p.getProperty("blend"));
      this.rotate = !"false".equalsIgnoreCase(trim(p.getProperty("rotate")));
      this.speed = parseFloat(p.getProperty("speed"), 1.0F);
      float[] axis = parseAxis(p.getProperty("axis"));
      this.axisX = axis[0];
      this.axisY = axis[1];
      this.axisZ = axis[2];
      int a = parseTime(p.getProperty("startFadeIn"));
      int b = parseTime(p.getProperty("endFadeIn"));
      int d = parseTime(p.getProperty("endFadeOut"));
      int c = parseTime(p.getProperty("startFadeOut"));
      this.timed = a >= 0 && b >= 0 && d >= 0;
      this.startIn = a;
      this.endIn = b;
      this.endOut = d;
      this.startOut = !this.timed ? -1 : (c >= 0 ? c : Math.floorMod(d - span(a, b), 24000));
      String weather = trim(p.getProperty("weather"));
      if (weather != null && !weather.isEmpty()) {
         String w = " " + weather.toLowerCase(Locale.ROOT) + " ";
         this.clear = w.contains(" clear ");
         this.rain = w.contains(" rain ");
         this.thunder = w.contains(" thunder ");
      } else {
         this.clear = true;
         this.rain = false;
         this.thunder = false;
      }

      this.daysLoop = Math.max(1, (int)parseFloat(p.getProperty("daysLoop"), 8.0F));
      this.days = parseDays(p.getProperty("days"));
      String biomeList = trim(p.getProperty("biomes"));
      if (biomeList != null && !biomeList.isEmpty()) {
         this.biomesInverted = biomeList.startsWith("!");
         this.biomes = new HashSet<>();

         for (String token : (this.biomesInverted ? biomeList.substring(1) : biomeList).split("\\s+")) {
            if (!token.isEmpty()) {
               this.biomes.add(normaliseBiome(token));
            }
         }
      } else {
         this.biomes = null;
         this.biomesInverted = false;
      }

      this.heights = parseHeights(p.getProperty("heights"));
      this.transition = Math.max(0.01F, parseFloat(p.getProperty("transition"), 1.0F));
   }

   static SkyLayer parse(C_22168528 texture, Properties p) {
      return new SkyLayer(texture, p);
   }

   float timeFade(long time) {
      if (!this.timed) {
         return 1.0F;
      } else {
         int t = (int)Math.floorMod(time, 24000L);
         int in = span(this.startIn, this.endIn);
         int full = span(this.endIn, this.startOut);
         int out = span(this.startOut, this.endOut);
         int since = span(this.startIn, t);
         if (since <= in) {
            return in == 0 ? 1.0F : (float)since / in;
         } else {
            since -= in;
            if (since <= full) {
               return 1.0F;
            } else {
               since -= full;
               if (since <= out) {
                  return out == 0 ? 0.0F : 1.0F - (float)since / out;
               } else {
                  return 0.0F;
               }
            }
         }
      }
   }

   boolean onDay(long time) {
      return this.days == null ? true : within(this.days, Math.floorMod(Math.floorDiv(time, 24000L), (long)this.daysLoop));
   }

   boolean inBiome(String name, int id) {
      if (this.biomes == null) {
         return true;
      } else {
         boolean hit = this.biomes.contains(normaliseBiome(name)) || this.biomes.contains(Integer.toString(id));
         return hit != this.biomesInverted;
      }
   }

   boolean atHeight(double y) {
      return this.heights == null || within(this.heights, y);
   }

   private static boolean within(int[] ranges, double value) {
      for (int i = 0; i < ranges.length; i += 2) {
         if (value >= ranges[i] && value <= ranges[i + 1]) {
            return true;
         }
      }

      return false;
   }

   float weather(float rainStrength, float thunderStrength) {
      float w = 0.0F;
      if (this.clear) {
         w += 1.0F - rainStrength;
      }

      if (this.rain) {
         w += Math.max(0.0F, rainStrength - thunderStrength);
      }

      if (this.thunder) {
         w += thunderStrength;
      }

      return Math.min(1.0F, w);
   }

   private static int span(int from, int to) {
      return Math.floorMod(to - from, 24000);
   }

   private static String trim(String s) {
      return s == null ? null : s.trim();
   }

   static int parseTime(String s) {
      s = trim(s);
      if (s != null && !s.isEmpty()) {
         int colon = s.indexOf(58);

         try {
            int h = Integer.parseInt((colon < 0 ? s : s.substring(0, colon)).trim());
            int m = colon < 0 ? 0 : Integer.parseInt(s.substring(colon + 1).trim());
            return Math.floorMod(h * 1000 + Math.round(m * 1000 / 60.0F) - 6000, 24000);
         } catch (NumberFormatException var4) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   static SkyLayer.Blend parseBlend(String s) {
      s = trim(s);
      if (s != null) {
         for (SkyLayer.Blend b : SkyLayer.Blend.values()) {
            if (b.name().equalsIgnoreCase(s)) {
               return b;
            }
         }
      }

      return SkyLayer.Blend.ADD;
   }

   private static float parseFloat(String s, float def) {
      s = trim(s);
      if (s != null && !s.isEmpty()) {
         try {
            return Float.parseFloat(s);
         } catch (NumberFormatException var3) {
            return def;
         }
      } else {
         return def;
      }
   }

   private static float[] parseAxis(String s) {
      float[] def = new float[]{0.0F, 0.0F, 1.0F};
      s = trim(s);
      if (s != null && !s.isEmpty()) {
         String[] parts = s.split("\\s+");
         if (parts.length != 3) {
            return def;
         } else {
            try {
               float x = Float.parseFloat(parts[0]);
               float y = Float.parseFloat(parts[1]);
               float z = Float.parseFloat(parts[2]);
               float len = (float)Math.sqrt(x * x + y * y + z * z);
               return len < 1.0E-6F ? def : new float[]{x / len, y / len, z / len};
            } catch (NumberFormatException var7) {
               return def;
            }
         }
      } else {
         return def;
      }
   }

   private static int[] parseDays(String s) {
      s = trim(s);
      if (s != null && !s.isEmpty()) {
         List<Integer> list = new ArrayList<>();

         for (String token : s.split("\\s+")) {
            try {
               int dash = token.indexOf(45, 1);
               int from = Integer.parseInt(dash < 0 ? token : token.substring(0, dash));
               int to = dash < 0 ? from : Integer.parseInt(token.substring(dash + 1));
               list.add(from);
               list.add(to);
            } catch (NumberFormatException var9) {
            }
         }

         return ints(list);
      } else {
         return null;
      }
   }

   private static int[] parseHeights(String s) {
      s = trim(s);
      if (s != null && !s.isEmpty()) {
         List<Integer> list = new ArrayList<>();

         for (String token : s.split("\\s+")) {
            Matcher m = RANGE.matcher(token);
            if (m.matches()) {
               int a = height(m.group(1));
               int b = m.group(2) == null ? a : height(m.group(2));
               list.add(Math.min(a, b));
               list.add(Math.max(a, b));
            }
         }

         return list.isEmpty() ? null : ints(list);
      } else {
         return null;
      }
   }

   private static int height(String digits) {
      return (int)Double.parseDouble(digits);
   }

   private static int[] ints(List<Integer> list) {
      int[] out = new int[list.size()];

      for (int i = 0; i < out.length; i++) {
         out[i] = list.get(i);
      }

      return out;
   }

   static String normaliseBiome(String name) {
      String s = name.toLowerCase(Locale.ROOT);
      int colon = s.indexOf(58);
      if (colon >= 0) {
         s = s.substring(colon + 1);
      }

      StringBuilder b = new StringBuilder(s.length());

      for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         if (c == '+') {
            b.append("plus");
         } else if (Character.isLetterOrDigit(c)) {
            b.append(c);
         }
      }

      return b.toString();
   }

   static enum Blend {
      ADD,
      SUBTRACT,
      MULTIPLY,
      DODGE,
      BURN,
      SCREEN,
      REPLACE,
      OVERLAY,
      ALPHA;
   }
}
