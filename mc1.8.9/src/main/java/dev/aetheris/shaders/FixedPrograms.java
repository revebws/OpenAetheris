package dev.aetheris.shaders;

final class FixedPrograms {
   static final String PREFIX = "aetheris_fixed_";
   static final String BASIC = "basic";
   static final String TEXTURED = "textured";
   static final String LIT = "textured_lit";

   private FixedPrograms() {
   }

   static String variant(String program) {
      boolean tex = false;

      for (String at = program; at != null && !at.isEmpty(); at = ShaderPrograms.fallback(at)) {
         if (at.equals("gbuffers_textured_lit")) {
            return "textured_lit";
         }

         if (at.equals("gbuffers_textured")) {
            tex = true;
         }
      }

      return tex ? "textured" : "basic";
   }

   static ShaderPack.Sources sources(String variant) {
      boolean tex = !variant.equals("basic");
      boolean lit = variant.equals("textured_lit");
      StringBuilder v = new StringBuilder();
      v.append("#version 120\n");
      if (tex) {
         v.append("varying vec2 aetTex;\n");
      }

      if (lit) {
         v.append("varying vec2 aetLight;\n");
      }

      v.append("void main() {\n");
      v.append("    vec4 eye = gl_ModelViewMatrix * gl_Vertex;\n");
      v.append("    gl_Position = gl_ProjectionMatrix * eye;\n");
      v.append("    gl_FogFragCoord = abs(eye.z);\n");
      v.append("    gl_FrontColor = gl_Color;\n");
      if (tex) {
         v.append("    aetTex = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;\n");
      }

      if (lit) {
         v.append("    aetLight = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;\n");
      }

      v.append("}\n");
      StringBuilder f = new StringBuilder();
      f.append("#version 120\n");
      f.append("uniform int fogMode;\n");
      if (tex) {
         f.append("uniform sampler2D texture;\n");
      }

      if (lit) {
         f.append("uniform sampler2D lightmap;\n");
      }

      if (tex) {
         f.append("varying vec2 aetTex;\n");
      }

      if (lit) {
         f.append("varying vec2 aetLight;\n");
      }

      f.append("void main() {\n");
      f.append("    vec4 c = gl_Color;\n");
      if (tex) {
         f.append("    c *= texture2D(texture, aetTex);\n");
      }

      if (lit) {
         f.append("    c *= texture2D(lightmap, aetLight);\n");
      }

      f.append("    float fog = 1.0;\n");
      f.append("    if (fogMode == 9729) {\n");
      f.append("        fog = (gl_Fog.end - gl_FogFragCoord) * gl_Fog.scale;\n");
      f.append("    } else if (fogMode == 2048) {\n");
      f.append("        fog = exp(-gl_Fog.density * gl_FogFragCoord);\n");
      f.append("    } else if (fogMode == 2049) {\n");
      f.append("        float d = gl_Fog.density * gl_FogFragCoord;\n");
      f.append("        fog = exp(-d * d);\n");
      f.append("    }\n");
      f.append("    c.rgb = mix(gl_Fog.color.rgb, c.rgb, clamp(fog, 0.0, 1.0));\n");
      f.append("    gl_FragData[0] = c;\n");
      f.append("}\n");
      return new ShaderPack.Sources("aetheris_fixed_" + variant, v.toString(), null, f.toString());
   }
}
