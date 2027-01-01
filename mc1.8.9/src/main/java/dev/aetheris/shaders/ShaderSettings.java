package dev.aetheris.shaders;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class ShaderSettings {
   public static final float[] QUALITY = new float[]{0.5F, 0.70710677F, 1.0F, 1.4142135F, 2.0F};
   public static final String[] QUALITY_LABELS = new String[]{"0.5x", "0.7x", "1x", "1.4x", "2x"};
   public static final float[] HAND_DEPTH = new float[]{0.0625F, 0.125F, 0.25F};
   public static final String[] HAND_DEPTH_LABELS = new String[]{"0.5x", "1x", "2x"};
   public static final int[] ANTIALIASING = new int[]{0, 2, 4};
   public static final String[] ANTIALIASING_LABELS = new String[]{"Off", "FXAA 2x", "FXAA 4x"};
   public static final int DEFAULT = -1;
   public static final int OFF = 0;
   public static final int ON = 1;
   public String pack = "";
   public int antialiasing = 0;
   public boolean normalMap = true;
   public boolean specularMap = true;
   public float renderQuality = 1.0F;
   public float shadowQuality = 1.0F;
   public float handDepth = 0.125F;
   public int oldHandLight = -1;
   public int oldLighting = -1;
   private final Map<String, String> lines = new LinkedHashMap<>();
   private static final String[] ORDER = new String[]{
      "antialiasingLevel",
      "normalMapEnabled",
      "specularMapEnabled",
      "renderResMul",
      "shadowResMul",
      "handDepthMul",
      "oldHandLight",
      "oldLighting",
      "shaderPack"
   };

   public static ShaderSettings read(Path file) throws IOException {
      List<String> l = (List<String>)(Files.isRegularFile(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : new ArrayList<>());
      return parse(l);
   }

   public static ShaderSettings parse(List<String> text) {
      ShaderSettings s = new ShaderSettings();

      for (String l : text) {
         int eq = l.indexOf(61);
         if (eq > 0) {
            String k = l.substring(0, eq).trim();
            String v = l.substring(eq + 1).trim();
            s.lines.put(k, v);
            switch (k) {
               case "shaderPack":
                  s.pack = !v.equals("OFF") && !v.equals("(internal)") ? v : "";
                  break;
               case "antialiasingLevel":
                  int aa = (int)num(v, 0.0F);
                  s.antialiasing = aa >= 4 ? 4 : (aa >= 2 ? 2 : 0);
                  break;
               case "normalMapEnabled":
                  s.normalMap = !v.equals("false");
                  break;
               case "specularMapEnabled":
                  s.specularMap = !v.equals("false");
                  break;
               case "renderResMul":
                  s.renderQuality = nearest(QUALITY, num(v, 1.0F));
                  break;
               case "shadowResMul":
                  s.shadowQuality = nearest(QUALITY, num(v, 1.0F));
                  break;
               case "handDepthMul":
                  s.handDepth = nearest(HAND_DEPTH, num(v, 0.125F));
                  break;
               case "oldHandLight":
                  s.oldHandLight = triState(v);
                  break;
               case "oldLighting":
                  s.oldLighting = triState(v);
            }
         }
      }

      return s;
   }

   public List<String> lines() {
      Map<String, String> m = new LinkedHashMap<>();

      for (String k : ORDER) {
         m.put(k, "");
      }

      m.putAll(this.lines);
      m.put("antialiasingLevel", String.valueOf(this.antialiasing));
      m.put("normalMapEnabled", String.valueOf(this.normalMap));
      m.put("specularMapEnabled", String.valueOf(this.specularMap));
      m.put("renderResMul", Float.toString(this.renderQuality));
      m.put("shadowResMul", Float.toString(this.shadowQuality));
      m.put("handDepthMul", Float.toString(this.handDepth));
      m.put("oldHandLight", triStateText(this.oldHandLight));
      m.put("oldLighting", triStateText(this.oldLighting));
      m.put("shaderPack", this.pack.isEmpty() ? "OFF" : this.pack);
      List<String> out = new ArrayList<>();

      for (Entry<String, String> e : m.entrySet()) {
         out.add(e.getKey() + "=" + e.getValue());
      }

      return out;
   }

   public void write(Path file) throws IOException {
      Files.write(file, (String.join("\n", this.lines()) + "\n").getBytes(StandardCharsets.UTF_8));
   }

   public boolean oldHandLight(Map<String, String> props) {
      return this.oldHandLight == -1 ? !"false".equals(props.get("oldHandLight")) : this.oldHandLight == 1;
   }

   public boolean oldLighting(Map<String, String> props) {
      return this.oldLighting == -1 ? !"false".equals(props.get("oldLighting")) : this.oldLighting == 1;
   }

   public ShaderMacros.Settings macros(String adapter, Map<String, String> props) {
      ShaderMacros.Settings m = new ShaderMacros.Settings();
      m.adapter = adapter;
      m.fxaaLevel = this.antialiasing;
      m.normalMap = this.normalMap;
      m.specularMap = this.specularMap;
      m.renderQuality = this.renderQuality;
      m.shadowQuality = this.shadowQuality;
      m.handDepth = this.handDepth;
      Map<String, String> p = (Map<String, String>)(props == null ? new LinkedHashMap<>() : props);
      m.oldHandLight = this.oldHandLight(p);
      m.oldLighting = this.oldLighting(p);
      return m;
   }

   public ShaderSettings copy() {
      return parse(this.lines());
   }

   public boolean sameRendering(ShaderSettings o) {
      return o != null
         && this.antialiasing == o.antialiasing
         && this.normalMap == o.normalMap
         && this.specularMap == o.specularMap
         && this.renderQuality == o.renderQuality
         && this.shadowQuality == o.shadowQuality
         && this.handDepth == o.handDepth
         && this.oldHandLight == o.oldHandLight
         && this.oldLighting == o.oldLighting;
   }

   public int renderSize(int frame) {
      return Math.max(1, Math.min(16384, Math.round(frame * this.renderQuality)));
   }

   public static int index(float[] steps, float v) {
      int best = 0;

      for (int i = 1; i < steps.length; i++) {
         if (Math.abs(steps[i] - v) < Math.abs(steps[best] - v)) {
            best = i;
         }
      }

      return best;
   }

   private static float nearest(float[] steps, float v) {
      return steps[index(steps, v)];
   }

   private static int triState(String v) {
      String var1 = v.toLowerCase(Locale.ROOT);
      switch (var1) {
         case "true":
            return 1;
         case "false":
            return 0;
         default:
            return -1;
      }
   }

   public static String triStateText(int v) {
      return v == 1 ? "true" : (v == 0 ? "false" : "default");
   }

   private static float num(String s, float def) {
      try {
         return Float.parseFloat(s.trim());
      } catch (NumberFormatException var3) {
         return def;
      }
   }
}
