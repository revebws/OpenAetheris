package dev.aetheris.mc189.render;

import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

final class GlPost {
   private static final int GL_READ_FRAMEBUFFER = 36008;
   private static final int GL_DRAW_FRAMEBUFFER = 36009;
   private static final String VERTEX = "#version 120\nvoid main() { gl_Position = vec4(gl_Vertex.xy, 0.0, 1.0); }\n";
   private static final String COMMON = "#version 120\nuniform sampler2D uSrc;\nuniform sampler2D uKept;\nuniform vec4 uPost;\nuniform vec4 uDir;\nuniform vec4 uTexel;\nuniform vec4 uSource;\nvec4 blur(vec2 uv) {\n  vec4 sum = texture2D(uSrc, uv);\n  float weights = 1.0;\n  for (int i = 1; i <= 12; i++) {\n    if (float(i) > uDir.w) break;\n    float x = float(i) * uDir.z;\n    float w = exp(x * x * uTexel.z);\n    vec2 d = uDir.xy * float(i);\n    sum += (texture2D(uSrc, uv + d) + texture2D(uSrc, uv - d)) * w;\n    weights += 2.0 * w;\n  }\n  return sum / weights;\n}\n";
   private static final String BLUR = "#version 120\nuniform sampler2D uSrc;\nuniform sampler2D uKept;\nuniform vec4 uPost;\nuniform vec4 uDir;\nuniform vec4 uTexel;\nuniform vec4 uSource;\nvec4 blur(vec2 uv) {\n  vec4 sum = texture2D(uSrc, uv);\n  float weights = 1.0;\n  for (int i = 1; i <= 12; i++) {\n    if (float(i) > uDir.w) break;\n    float x = float(i) * uDir.z;\n    float w = exp(x * x * uTexel.z);\n    vec2 d = uDir.xy * float(i);\n    sum += (texture2D(uSrc, uv + d) + texture2D(uSrc, uv - d)) * w;\n    weights += 2.0 * w;\n  }\n  return sum / weights;\n}\nvoid main() { gl_FragColor = blur(gl_FragCoord.xy * uTexel.xy); }\n";
   private static final String FINAL = "#version 120\nuniform sampler2D uSrc;\nuniform sampler2D uKept;\nuniform vec4 uPost;\nuniform vec4 uDir;\nuniform vec4 uTexel;\nuniform vec4 uSource;\nvec4 blur(vec2 uv) {\n  vec4 sum = texture2D(uSrc, uv);\n  float weights = 1.0;\n  for (int i = 1; i <= 12; i++) {\n    if (float(i) > uDir.w) break;\n    float x = float(i) * uDir.z;\n    float w = exp(x * x * uTexel.z);\n    vec2 d = uDir.xy * float(i);\n    sum += (texture2D(uSrc, uv + d) + texture2D(uSrc, uv - d)) * w;\n    weights += 2.0 * w;\n  }\n  return sum / weights;\n}\nvec2 sourceUv(vec2 uv) {\n  if (uSource.x <= 0.0) return uv;\n  vec2 p = clamp(uv * uSource.xy, vec2(0.5), uSource.xy - 0.5);\n  return p * uTexel.xy;\n}\nvoid main() {\n  vec2 uv = gl_FragCoord.xy * uTexel.xy;\n  vec4 src = uPost.w > 0.0 ? blur(uv) : texture2D(uSrc, sourceUv(uv));\n  vec3 c = src.rgb;\n  float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));\n  c = mix(vec3(luma), c, uPost.x);\n  c = clamp((c - 0.5) * uPost.y + 0.5, 0.0, 1.0);\n  if (uPost.z > 0.0) c = mix(c, texture2D(uKept, uv).rgb, uPost.z);\n  gl_FragColor = vec4(c, src.a);\n}\n";
   private static boolean failed;
   private static int blitApi = -1;
   private static GlPost.Program blurProgram;
   private static GlPost.Program finalProgram;
   private static C_06196994 src;
   private static C_06196994 temp;
   private static C_06196994 kept;
   private static boolean keptValid;

   private GlPost() {
   }

   static boolean ready(Minecraft mc) {
      C_06196994 main = mc.m_17688331();
      return !failed && C_16155876.m_16091954() && main != null && main.f_51909452 > 0 && main.f_18064323 > 0 && main.f_76989541 > 0 && ready();
   }

   static boolean apply(Minecraft mc, float saturation, float contrast, float history, float blur, boolean keep) {
      return apply(mc, saturation, contrast, history, blur, keep, 0, 0);
   }

   static boolean apply(Minecraft mc, float saturation, float contrast, float history, float blur, boolean keep, int sourceWidth, int sourceHeight) {
      if (!ready(mc)) {
         return false;
      } else {
         C_06196994 main = mc.m_17688331();
         int w = main.f_18064323;
         int h = main.f_76989541;
         boolean region = sourceWidth > 0 && sourceHeight > 0 && (sourceWidth < w || sourceHeight < h);
         int sw = region ? Math.min(sourceWidth, w) : w;
         int sh = region ? Math.min(sourceHeight, h) : h;
         CompatRecorder.barrier();
         src = sized(src, w, h);
         boolean blurOn = blur >= 0.25F && !region;
         if (blurOn) {
            temp = sized(temp, w, h);
         }

         if (kept != null && (kept.f_18064323 != w || kept.f_76989541 != h)) {
            keptValid = false;
         }

         if (keep || history > 0.0F) {
            kept = sized(kept, w, h);
         }

         boolean useKept = history > 0.0F && keptValid;
         boolean depth = GL11.glIsEnabled(2929);
         boolean depthMask = GL11.glGetBoolean(2930);
         boolean blend = GL11.glIsEnabled(3042);
         boolean alpha = GL11.glIsEnabled(3008);
         boolean cull = GL11.glIsEnabled(2884);
         GlStateManager.setActiveTexture(C_16155876.f_37399854);
         int unit1 = GL11.glGetInteger(32873);
         GlStateManager.setActiveTexture(C_16155876.f_46745136);
         int unit0 = GL11.glGetInteger(32873);
         blit(main.f_51909452, src.f_51909452, sw, sh);
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         GlStateManager.disableBlend();
         GlStateManager.disableAlpha();
         GlStateManager.disableCull();
         GlStateManager.colorMask(true, true, true, true);
         float invW = 1.0F / w;
         float invH = 1.0F / h;
         int taps = blurOn ? Math.min(12, Math.max(1, (int)Math.ceil(blur * 3.0F))) : 0;
         float stepPx = blurOn ? blur * 3.0F / taps : 0.0F;
         float falloff = blurOn ? -1.0F / (2.0F * blur * blur) : 0.0F;
         int source = src.f_20238287;
         if (blurOn) {
            temp.m_33031986(true);
            draw(blurProgram, source, 0, 1.0F, 1.0F, 0.0F, 1.0F, stepPx * invW, 0.0F, stepPx, taps, invW, invH, falloff, 0, 0);
            source = temp.f_20238287;
         }

         main.m_33031986(true);
         draw(
            finalProgram,
            source,
            useKept ? kept.f_20238287 : 0,
            saturation,
            contrast,
            useKept ? history : 0.0F,
            blurOn ? 1.0F : 0.0F,
            0.0F,
            stepPx * invH,
            stepPx,
            taps,
            invW,
            invH,
            falloff,
            region ? sw : 0,
            region ? sh : 0
         );
         if (keep) {
            blit(main.f_51909452, kept.f_51909452, w, h);
            keptValid = true;
         }

         main.m_33031986(true);
         GL20.glUseProgram(0);
         GlStateManager.setActiveTexture(C_16155876.f_37399854);
         GlStateManager.bindTexture(unit1);
         GlStateManager.setActiveTexture(C_16155876.f_46745136);
         GlStateManager.bindTexture(unit0);
         if (depth) {
            GlStateManager.enableDepth();
         }

         GlStateManager.depthMask(depthMask);
         if (blend) {
            GlStateManager.enableBlend();
         }

         if (alpha) {
            GlStateManager.enableAlpha();
         }

         if (cull) {
            GlStateManager.enableCull();
         }

         return true;
      }
   }

   private static void draw(
      GlPost.Program p,
      int source,
      int keptTexture,
      float saturation,
      float contrast,
      float history,
      float blurOn,
      float dirX,
      float dirY,
      float stepPx,
      int taps,
      float invW,
      float invH,
      float falloff,
      int sourceWidth,
      int sourceHeight
   ) {
      GL20.glUseProgram(p.id);
      GL20.glUniform4f(p.post, saturation, contrast, history, blurOn);
      GL20.glUniform4f(p.dir, dirX, dirY, stepPx, taps);
      GL20.glUniform4f(p.texel, invW, invH, falloff, 0.0F);
      if (p.source >= 0) {
         GL20.glUniform4f(p.source, sourceWidth, sourceHeight, 0.0F, 0.0F);
      }

      GlStateManager.setActiveTexture(C_16155876.f_37399854);
      GlStateManager.bindTexture(keptTexture);
      GlStateManager.setActiveTexture(C_16155876.f_46745136);
      GlStateManager.bindTexture(source);
      GL11.glBegin(4);
      GL11.glVertex2f(-1.0F, -1.0F);
      GL11.glVertex2f(3.0F, -1.0F);
      GL11.glVertex2f(-1.0F, 3.0F);
      GL11.glEnd();
   }

   private static C_06196994 sized(C_06196994 fb, int w, int h) {
      if (fb == null) {
         fb = new C_06196994(w, h, false);
         fb.m_03839693(9729);
      } else if (fb.f_18064323 != w || fb.f_76989541 != h) {
         fb.m_30370457(w, h);
         fb.m_03839693(9729);
      }

      return fb;
   }

   private static void blit(int from, int to, int w, int h) {
      if (blitApi == 0) {
         GL30.glBindFramebuffer(36008, from);
         GL30.glBindFramebuffer(36009, to);
         GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, 16384, 9728);
      } else {
         ARBFramebufferObject.glBindFramebuffer(36008, from);
         ARBFramebufferObject.glBindFramebuffer(36009, to);
         ARBFramebufferObject.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, 16384, 9728);
      }
   }

   private static boolean ready() {
      if (finalProgram != null) {
         return true;
      } else {
         ContextCapabilities caps = GLContext.getCapabilities();
         blitApi = caps.OpenGL30 ? 0 : (caps.GL_ARB_framebuffer_object ? 1 : 2);
         if (blitApi != 2 && caps.OpenGL20) {
            int blur = link(
               "#version 120\nuniform sampler2D uSrc;\nuniform sampler2D uKept;\nuniform vec4 uPost;\nuniform vec4 uDir;\nuniform vec4 uTexel;\nuniform vec4 uSource;\nvec4 blur(vec2 uv) {\n  vec4 sum = texture2D(uSrc, uv);\n  float weights = 1.0;\n  for (int i = 1; i <= 12; i++) {\n    if (float(i) > uDir.w) break;\n    float x = float(i) * uDir.z;\n    float w = exp(x * x * uTexel.z);\n    vec2 d = uDir.xy * float(i);\n    sum += (texture2D(uSrc, uv + d) + texture2D(uSrc, uv - d)) * w;\n    weights += 2.0 * w;\n  }\n  return sum / weights;\n}\nvoid main() { gl_FragColor = blur(gl_FragCoord.xy * uTexel.xy); }\n"
            );
            int fin = link(
               "#version 120\nuniform sampler2D uSrc;\nuniform sampler2D uKept;\nuniform vec4 uPost;\nuniform vec4 uDir;\nuniform vec4 uTexel;\nuniform vec4 uSource;\nvec4 blur(vec2 uv) {\n  vec4 sum = texture2D(uSrc, uv);\n  float weights = 1.0;\n  for (int i = 1; i <= 12; i++) {\n    if (float(i) > uDir.w) break;\n    float x = float(i) * uDir.z;\n    float w = exp(x * x * uTexel.z);\n    vec2 d = uDir.xy * float(i);\n    sum += (texture2D(uSrc, uv + d) + texture2D(uSrc, uv - d)) * w;\n    weights += 2.0 * w;\n  }\n  return sum / weights;\n}\nvec2 sourceUv(vec2 uv) {\n  if (uSource.x <= 0.0) return uv;\n  vec2 p = clamp(uv * uSource.xy, vec2(0.5), uSource.xy - 0.5);\n  return p * uTexel.xy;\n}\nvoid main() {\n  vec2 uv = gl_FragCoord.xy * uTexel.xy;\n  vec4 src = uPost.w > 0.0 ? blur(uv) : texture2D(uSrc, sourceUv(uv));\n  vec3 c = src.rgb;\n  float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));\n  c = mix(vec3(luma), c, uPost.x);\n  c = clamp((c - 0.5) * uPost.y + 0.5, 0.0, 1.0);\n  if (uPost.z > 0.0) c = mix(c, texture2D(uKept, uv).rgb, uPost.z);\n  gl_FragColor = vec4(c, src.a);\n}\n"
            );
            if (blur != 0 && fin != 0) {
               blurProgram = new GlPost.Program(blur);
               finalProgram = new GlPost.Program(fin);
               return true;
            } else {
               failed = true;
               return false;
            }
         } else {
            failed = true;
            return false;
         }
      }
   }

   private static int link(String fragment) {
      int vs = compile(35633, "#version 120\nvoid main() { gl_Position = vec4(gl_Vertex.xy, 0.0, 1.0); }\n");
      int fs = compile(35632, fragment);
      if (vs != 0 && fs != 0) {
         int p = GL20.glCreateProgram();
         GL20.glAttachShader(p, vs);
         GL20.glAttachShader(p, fs);
         GL20.glLinkProgram(p);
         GL20.glDeleteShader(vs);
         GL20.glDeleteShader(fs);
         if (GL20.glGetProgrami(p, 35714) == 0) {
            System.err.println("[Aetheris] post program link failed: " + GL20.glGetProgramInfoLog(p, 4096));
            GL20.glDeleteProgram(p);
            return 0;
         } else {
            return p;
         }
      } else {
         return 0;
      }
   }

   private static int compile(int type, String source) {
      int s = GL20.glCreateShader(type);
      GL20.glShaderSource(s, source);
      GL20.glCompileShader(s);
      if (GL20.glGetShaderi(s, 35713) == 0) {
         System.err.println("[Aetheris] post shader compile failed: " + GL20.glGetShaderInfoLog(s, 4096));
         GL20.glDeleteShader(s);
         return 0;
      } else {
         return s;
      }
   }

   private static final class Program {
      final int id;
      final int post;
      final int dir;
      final int texel;
      final int source;

      Program(int id) {
         this.id = id;
         GL20.glUseProgram(id);
         GL20.glUniform1i(GL20.glGetUniformLocation(id, "uSrc"), 0);
         GL20.glUniform1i(GL20.glGetUniformLocation(id, "uKept"), 1);
         this.post = GL20.glGetUniformLocation(id, "uPost");
         this.dir = GL20.glGetUniformLocation(id, "uDir");
         this.texel = GL20.glGetUniformLocation(id, "uTexel");
         this.source = GL20.glGetUniformLocation(id, "uSource");
         GL20.glUseProgram(0);
      }
   }
}
