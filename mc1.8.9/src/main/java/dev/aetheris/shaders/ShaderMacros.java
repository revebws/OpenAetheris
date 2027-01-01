package dev.aetheris.shaders;

import java.util.Locale;

public final class ShaderMacros {
   public static final String[] RENDER_STAGES = new String[]{
      "NONE",
      "SKY",
      "SUNSET",
      "CUSTOM_SKY",
      "SUN",
      "MOON",
      "STARS",
      "VOID",
      "TERRAIN_SOLID",
      "TERRAIN_CUTOUT_MIPPED",
      "TERRAIN_CUTOUT",
      "ENTITIES",
      "BLOCK_ENTITIES",
      "DESTROY",
      "OUTLINE",
      "DEBUG",
      "HAND_SOLID",
      "TERRAIN_TRANSLUCENT",
      "TRIPWIRE",
      "PARTICLES",
      "CLOUDS",
      "RAIN_SNOW",
      "WORLD_BORDER",
      "HAND_TRANSLUCENT"
   };
   private static final String[] EXTENSIONS = new String[]{
      "GL_ARB_shader_texture_lod",
      "GL_EXT_gpu_shader4",
      "GL_ARB_gpu_shader5",
      "GL_ARB_texture_gather",
      "GL_ARB_derivative_control",
      "GL_ARB_texture_rectangle",
      "GL_ARB_geometry_shader4"
   };

   private ShaderMacros() {
   }

   public static int renderStage(String name) {
      for (int i = 0; i < RENDER_STAGES.length; i++) {
         if (RENDER_STAGES[i].equals(name)) {
            return i;
         }
      }

      return 0;
   }

   public static String block(ShaderMacros.Settings s) {
      StringBuilder b = new StringBuilder(2048);
      def(b, "MC_VERSION", "10809");
      def(b, "MC_GL_VERSION", "450");
      def(b, "MC_GLSL_VERSION", "450");
      def(b, System.getProperty("os.name", "").startsWith("Linux") ? "MC_OS_LINUX" : "MC_OS_WINDOWS", null);
      String a = s.adapter == null ? "" : s.adapter.toLowerCase(Locale.ROOT);
      if (a.contains("nvidia") || a.contains("geforce") || a.contains("quadro")) {
         def(b, "MC_GL_VENDOR_NVIDIA", null);
         def(b, a.contains("quadro") ? "MC_GL_RENDERER_QUADRO" : "MC_GL_RENDERER_GEFORCE", null);
      } else if (a.contains("amd") || a.contains("radeon") || a.contains("ati ")) {
         def(b, "MC_GL_VENDOR_ATI", null);
         def(b, "MC_GL_RENDERER_RADEON", null);
      } else if (a.contains("intel")) {
         def(b, "MC_GL_VENDOR_INTEL", null);
         def(b, "MC_GL_RENDERER_INTEL", null);
      } else {
         def(b, "MC_GL_VENDOR_OTHER", null);
         def(b, "MC_GL_RENDERER_OTHER", null);
      }

      for (String e : EXTENSIONS) {
         def(b, "MC_" + e, null);
      }

      if (s.fxaaLevel > 0) {
         def(b, "MC_FXAA_LEVEL", String.valueOf(s.fxaaLevel));
      }

      def(b, "MC_RENDER_QUALITY", num(s.renderQuality));
      def(b, "MC_SHADOW_QUALITY", num(s.shadowQuality));
      def(b, "MC_HAND_DEPTH", num(s.handDepth));
      if (s.oldHandLight) {
         def(b, "MC_OLD_HAND_LIGHT", null);
      }

      if (s.oldLighting) {
         def(b, "MC_OLD_LIGHTING", null);
      }

      if (s.normalMap) {
         def(b, "MC_NORMAL_MAP", null);
      }

      if (s.specularMap) {
         def(b, "MC_SPECULAR_MAP", null);
      }

      for (int i = 0; i < RENDER_STAGES.length; i++) {
         def(b, "MC_RENDER_STAGE_" + RENDER_STAGES[i], String.valueOf(i));
      }

      return b.toString();
   }

   private static void def(StringBuilder b, String name, String value) {
      b.append("#define ").append(name);
      if (value != null) {
         b.append(' ').append(value);
      }

      b.append('\n');
   }

   private static String num(float v) {
      String s = Float.toString(v);
      return !s.contains(".") && !s.contains("E") ? s + ".0" : s;
   }

   public static final class Settings {
      public String adapter = "";
      public int fxaaLevel = 0;
      public float renderQuality = 1.0F;
      public float shadowQuality = 1.0F;
      public float handDepth = 0.125F;
      public boolean oldHandLight = true;
      public boolean oldLighting = false;
      public boolean normalMap = true;
      public boolean specularMap = true;
   }
}
