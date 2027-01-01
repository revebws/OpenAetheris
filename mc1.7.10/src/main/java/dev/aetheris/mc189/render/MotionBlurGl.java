package dev.aetheris.mc189.render;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.render.blur.FrameMix;
import dev.aetheris.render.blur.Reprojection;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

final class MotionBlurGl {
   private static final String PATH = "/assets/aetheris/shaders/";
   private static final int REDUCE = 0;
   private static final int SPREAD = 1;
   private static final int GATHER = 2;
   private static final int FINISH = 3;
   private static final int ADD = 4;
   private static final int KEEP = 5;
   private static final int SHOW = 6;
   private static final String[] NAMES = new String[]{"REDUCE", "SPREAD", "GATHER", "FINISH", "ADD", "KEEP", "SHOW"};
   private static final int AROUND = 4;
   private static final int VALUES = 17;
   private static final int UNITS = 9;
   private static boolean failed;
   private static final int[] programs = new int[NAMES.length];
   private static final int[] values = new int[NAMES.length];
   private static final FloatBuffer buffer = BufferUtils.createFloatBuffer(68);
   private static final MotionBlurGl.Target half = new MotionBlurGl.Target();
   private static final MotionBlurGl.Target tiles = new MotionBlurGl.Target();
   private static final MotionBlurGl.Target reach = new MotionBlurGl.Target();
   private static final MotionBlurGl.Target depth = new MotionBlurGl.Target();
   private static final MotionBlurGl.Target open = new MotionBlurGl.Target();
   private static final MotionBlurGl.Target[] kept = new MotionBlurGl.Target[6];
   private static boolean meanValid;
   private static int meanW;
   private static int meanH;
   private static int held;
   private static final float[] weights = new float[6];
   private static int openFrames;

   private MotionBlurGl() {
   }

   static boolean ready(Minecraft mc) {
      C_06196994 main = mc.m_17688331();
      return !failed && C_16155876.m_16091954() && main != null && main.f_51909452 > 0 && main.f_18064323 > 0 && main.f_76989541 > 0 && programs();
   }

   static void release() {
      half.release();
      tiles.release();
      reach.release();
      depth.release();
      open.release();

      for (MotionBlurGl.Target t : kept) {
         if (t != null) {
            t.release();
         }
      }

      meanValid = false;
   }

   static boolean motion(
      Minecraft mc,
      float[] before,
      float[] still,
      float begin,
      float end,
      float longest,
      float amount,
      float centre,
      float centreEdge,
      int samples,
      int regionW,
      int regionH
   ) {
      if (samples > 0 && !(amount <= 0.0F) && ArcCompat.motionFits(before, still, begin, end, longest, amount, centre, centreEdge, samples, 0, 0) && ready(mc)) {
         CompatRecorder.barrier();

         try (MotionBlurGl.State state = new MotionBlurGl.State(mc)) {
            int w = state.main.f_18064323;
            int h = state.main.f_76989541;
            int rw = regionW > 0 ? Math.min(regionW, w) : w;
            int rh = regionH > 0 ? Math.min(regionH, h) : h;
            float way = Math.max(Math.abs(begin), Math.abs(end)) * longest;
            int edge = Math.max(8, Math.min(128, (int)Math.ceil(way / 4.0F)));
            int tw = (rw + edge - 1) / edge;
            int th = (rh + edge - 1) / edge;
            if (!half.colour(w, h, 32856) || !tiles.colour(tw, th, 33327) || !reach.colour(tw, th, 33327) || !state.depth(w, h)) {
               return false;
            }

            buffer.clear();
            buffer.put(before).put(still);
            buffer.put(2.0F / rw).put(2.0F / rh).put(-1.0F).put(-1.0F);
            buffer.put(begin).put(end).put(longest).put(samples);
            middle(rw, rh, centre, centreEdge);
            buffer.put(0.5F).put(0.5F).put(rw - 0.5F).put(rh - 0.5F);
            boolean flat = still[15] == 0.0F && Reprojection.flat(before, rw, rh);
            buffer.put(edge).put(flat ? 0.0F : 4.0F).put(tw - 1).put(th - 1);
            buffer.put(1.0F / w).put(1.0F / h).put(rw * 0.5F).put(rh * 0.5F);
            state.values();
            state.picture();
            if (!flat) {
               state.pass(0, tiles.fbo, tw, th, 0, depth.texture, 0);
               state.pass(1, reach.fbo, tw, th, 0, 0, tiles.texture);
            }

            state.pass(2, half.fbo, rw, rh, state.main.f_20238287, depth.texture, reach.texture);
            state.over(amount);
            state.pass(3, state.world, rw, rh, half.texture, depth.texture, reach.texture);
         }

         return true;
      } else {
         return false;
      }
   }

   static boolean frames(Minecraft mc, FrameMix mix, float amount, float centre, float centreEdge, int regionW, int regionH) {
      if (!ready(mc)) {
         return false;
      } else {
         CompatRecorder.barrier();

         try (MotionBlurGl.State state = new MotionBlurGl.State(mc)) {
            int w = state.main.f_18064323;
            int h = state.main.f_76989541;
            int rw = regionW > 0 ? Math.min(regionW, w) : w;
            int rh = regionH > 0 ? Math.min(regionH, h) : h;
            if (!meanValid || open.w != w || open.h != h || meanW != rw || meanH != rh || mix.fresh) {
               boolean ok = open.colour(w, h, 34842);

               for (int i = 0; i < kept.length && ok; i++) {
                  if (kept[i] == null) {
                     kept[i] = new MotionBlurGl.Target();
                  }

                  ok = kept[i].colour(w, h, 32857);
               }

               meanValid = ok;
               meanW = rw;
               meanH = rh;
               openFrames = 0;
               held = 0;
               if (!ok) {
                  return false;
               }
            }

            float sum = openFrames <= 0 && !mix.add ? 0.0F : mix.open;

            for (int i = 0; i < kept.length; i++) {
               weights[i] = (held >> i & 1) != 0 ? mix.kept[i] : 0.0F;
               sum += weights[i];
            }

            boolean add = mix.add || sum <= 0.0F;
            if (add) {
               openFrames++;
            }

            for (int i = 0; i < kept.length; i++) {
               weights[i] = sum > 0.0F ? weights[i] / sum : 0.0F;
            }

            buffer.clear();
            buffer.position(40);
            middle(rw, rh, centre, centreEdge);
            buffer.position(56);
            buffer.put(weights).put(sum > 0.0F ? mix.open / sum : 1.0F).put(openFrames > 0 ? 1.0F / openFrames : 0.0F).put(amount);
            state.values();
            state.picture();
            if (add) {
               if (openFrames > 1) {
                  GlStateManager.enableBlend();
                  GlStateManager.blendFunc(1, 1);
               }

               state.pass(4, open.fbo, rw, rh, state.main.f_20238287, 0, 0);
            }

            for (int i = 0; i < kept.length; i++) {
               GL13.glActiveTexture(33987 + i);
               GL11.glBindTexture(3553, weights[i] > 0.0F ? kept[i].texture : 0);
            }

            state.over(1.0F);
            if (amount < 1.0F || centre > 0.0F || centreEdge > 0.0F) {
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
            }

            state.pass(6, state.world, rw, rh, open.texture, 0, 0);
            if (mix.keep) {
               state.whole();
               state.pass(5, kept[mix.slot].fbo, rw, rh, open.texture, 0, 0);
               openFrames = 0;
               held = held | 1 << mix.slot;
            }
         }

         return true;
      }
   }

   private static void middle(int w, int h, float radius, float edge) {
      buffer.put(w * 0.5F).put(h * 0.5F).put(radius).put(!(radius > 0.0F) && !(edge > 0.0F) ? 0.0F : 1.0F / Math.max(edge, 1.0F));
   }

   private static void blit(int from, int to, int w, int h, int what) {
      GL30.glBindFramebuffer(36008, from);
      GL30.glBindFramebuffer(36009, to);
      GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, what, 9728);
   }

   private static boolean programs() {
      if (programs[6] != 0) {
         return true;
      } else if (failed) {
         return false;
      } else {
         failed = true;
         if (!GLContext.getCapabilities().OpenGL30) {
            return false;
         } else {
            String head;
            String core;
            String main;
            try {
               head = text("motion_blur_gl.glsl");
               core = text("motion_blur.glsl");
               main = text("motion_blur_gl_main.glsl");
            } catch (IOException var7) {
               System.err.println("[Aetheris] motion blur shaders: " + var7);
               return false;
            }

            int current = GL11.glGetInteger(35725);

            for (int i = 0; i < NAMES.length; i++) {
               int p = link(head + "#define PASS_" + NAMES[i] + "\n" + core + main);
               if (p == 0) {
                  return false;
               }

               GL20.glUseProgram(p);
               values[i] = GL20.glGetUniformLocation(p, "uValues");
               sampler(p, "uPicture", 0);
               sampler(p, "uDepth", 1);
               sampler(p, "uTiles", 2);

               for (int k = 0; k < 6; k++) {
                  sampler(p, "uKept[" + k + "]", 3 + k);
               }

               programs[i] = p;
            }

            GL20.glUseProgram(current);
            failed = false;
            return true;
         }
      }
   }

   private static void sampler(int program, String name, int unit) {
      int at = GL20.glGetUniformLocation(program, name);
      if (at >= 0) {
         GL20.glUniform1i(at, unit);
      }
   }

   private static String text(String name) throws IOException {
      String var7;
      try (InputStream in = MotionBlurGl.class.getResourceAsStream("/assets/aetheris/shaders/" + name)) {
         if (in == null) {
            throw new IOException(name + " is missing");
         }

         ByteArrayOutputStream out = new ByteArrayOutputStream();
         byte[] part = new byte[8192];
         int n;

         while ((n = in.read(part)) > 0) {
            out.write(part, 0, n);
         }

         var7 = new String(out.toByteArray(), StandardCharsets.UTF_8);
      }

      return var7;
   }

   private static int link(String fragment) {
      int vs = compile(35633, "#version 130\nvoid main() { gl_Position = vec4(gl_Vertex.xy, 0.0, 1.0); }\n");
      int fs = compile(35632, fragment);
      if (vs != 0 && fs != 0) {
         int p = GL20.glCreateProgram();
         GL20.glAttachShader(p, vs);
         GL20.glAttachShader(p, fs);
         GL20.glLinkProgram(p);
         GL20.glDeleteShader(vs);
         GL20.glDeleteShader(fs);
         if (GL20.glGetProgrami(p, 35714) == 0) {
            System.err.println("[Aetheris] motion blur program link failed: " + GL20.glGetProgramInfoLog(p, 4096));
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
         System.err.println("[Aetheris] motion blur shader compile failed: " + GL20.glGetShaderInfoLog(s, 4096));
         GL20.glDeleteShader(s);
         return 0;
      } else {
         return s;
      }
   }

   private static final class State implements AutoCloseable {
      final C_06196994 main;
      final int world;
      private final boolean depthTest = GL11.glIsEnabled(2929);
      private final boolean depthMask = GL11.glGetBoolean(2930);
      private final boolean blend = GL11.glIsEnabled(3042);
      private final boolean alpha = GL11.glIsEnabled(3008);
      private final boolean cull = GL11.glIsEnabled(2884);
      private final boolean scissor = GL11.glIsEnabled(3089);
      private final int src = GL11.glGetInteger(32969);
      private final int dst = GL11.glGetInteger(32968);
      private final int srcA = GL11.glGetInteger(32971);
      private final int dstA = GL11.glGetInteger(32970);
      private final int program = GL11.glGetInteger(35725);
      private final IntBuffer viewport = BufferUtils.createIntBuffer(16);
      private final int unit0;
      private final int unit1;
      private boolean linear;

      State(Minecraft mc) {
         this.main = mc.m_17688331();
         this.world = GL11.glGetInteger(36006);
         GL11.glGetInteger(2978, this.viewport);
         GlStateManager.setActiveTexture(C_16155876.f_37399854);
         this.unit1 = GL11.glGetInteger(32873);
         GlStateManager.setActiveTexture(C_16155876.f_46745136);
         this.unit0 = GL11.glGetInteger(32873);
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         GlStateManager.disableAlpha();
         GlStateManager.disableCull();
         if (this.scissor) {
            GL11.glDisable(3089);
         }

         this.whole();
      }

      void picture() {
         if (this.world != this.main.f_51909452) {
            MotionBlurGl.blit(this.world, this.main.f_51909452, this.main.f_18064323, this.main.f_76989541, 16384);
         }

         if (this.main.f_48245771 != 9729) {
            this.linear = true;
            this.filter(9729);
         }
      }

      boolean depth(int w, int h) {
         GL30.glBindFramebuffer(36160, this.world);
         int type = GL30.glGetFramebufferAttachmentParameteri(36160, 36096, 36048);
         if (type != 36161 && type != 5890) {
            return false;
         } else {
            int stencil = GL30.glGetFramebufferAttachmentParameteri(36160, 36096, 33303);
            boolean ok = stencil > 0 ? MotionBlurGl.depth.sized(w, h, 35056, 34041, 34042) : MotionBlurGl.depth.sized(w, h, 33190, 6402, 5125);
            if (ok) {
               MotionBlurGl.blit(this.world, MotionBlurGl.depth.fbo, w, h, 256);
            }

            return ok;
         }
      }

      void values() {
         MotionBlurGl.buffer.clear();
      }

      void whole() {
         GlStateManager.disableBlend();
         GlStateManager.colorMask(true, true, true, true);
      }

      void over(float amount) {
         GlStateManager.colorMask(true, true, true, false);
         if (amount < 1.0F) {
            GL14.glBlendColor(amount, amount, amount, amount);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(32771, 32772);
         } else {
            GlStateManager.disableBlend();
         }
      }

      void pass(int pass, int fbo, int w, int h, int picture, int depthTexture, int tileTexture) {
         GL30.glBindFramebuffer(36160, fbo);
         GL11.glViewport(0, 0, w, h);
         GL20.glUseProgram(MotionBlurGl.programs[pass]);
         GL20.glUniform4(MotionBlurGl.values[pass], MotionBlurGl.buffer);
         GL13.glActiveTexture(33986);
         GL11.glBindTexture(3553, tileTexture);
         GL13.glActiveTexture(33985);
         GL11.glBindTexture(3553, depthTexture);
         GL13.glActiveTexture(33984);
         GL11.glBindTexture(3553, picture);
         GL11.glBegin(4);
         GL11.glVertex2f(-1.0F, -1.0F);
         GL11.glVertex2f(3.0F, -1.0F);
         GL11.glVertex2f(-1.0F, 3.0F);
         GL11.glEnd();
      }

      private void filter(int filter) {
         GL13.glActiveTexture(33984);
         GL11.glBindTexture(3553, this.main.f_20238287);
         GL11.glTexParameteri(3553, 10241, filter);
         GL11.glTexParameteri(3553, 10240, filter);
      }

      @Override
      public void close() {
         GL20.glUseProgram(this.program);
         if (this.linear) {
            this.filter(this.main.f_48245771);
         }

         for (int i = 2; i < 9; i++) {
            GL13.glActiveTexture(33984 + i);
            GL11.glBindTexture(3553, 0);
         }

         GL13.glActiveTexture(33985);
         GL11.glBindTexture(3553, this.unit1);
         GL13.glActiveTexture(33984);
         GL11.glBindTexture(3553, this.unit0);
         GlStateManager.setActiveTexture(C_16155876.f_37399854);
         GlStateManager.bindTexture(this.unit1);
         GlStateManager.setActiveTexture(C_16155876.f_46745136);
         GlStateManager.bindTexture(this.unit0);
         GL30.glBindFramebuffer(36160, this.world);
         GL11.glViewport(this.viewport.get(0), this.viewport.get(1), this.viewport.get(2), this.viewport.get(3));
         GlStateManager.colorMask(true, true, true, true);
         GlStateManager.tryBlendFuncSeparate(this.src, this.dst, this.srcA, this.dstA);
         if (this.blend) {
            GlStateManager.enableBlend();
         } else {
            GlStateManager.disableBlend();
         }

         if (this.depthTest) {
            GlStateManager.enableDepth();
         }

         GlStateManager.depthMask(this.depthMask);
         if (this.alpha) {
            GlStateManager.enableAlpha();
         }

         if (this.cull) {
            GlStateManager.enableCull();
         }

         if (this.scissor) {
            GL11.glEnable(3089);
         }
      }
   }

   private static final class Target {
      int fbo;
      int texture;
      int w;
      int h;
      int format;

      boolean sized(int width, int height, int internal, int layout, int type) {
         if (this.fbo != 0 && this.w == width && this.h == height && this.format == internal) {
            return true;
         } else {
            this.release();
            this.w = width;
            this.h = height;
            this.format = internal;
            boolean isDepth = layout != 6408;
            this.texture = GL11.glGenTextures();
            GlStateManager.bindTexture(this.texture);
            GL11.glTexParameteri(3553, 10241, isDepth ? 9728 : 9729);
            GL11.glTexParameteri(3553, 10240, isDepth ? 9728 : 9729);
            GL11.glTexParameteri(3553, 10242, 33071);
            GL11.glTexParameteri(3553, 10243, 33071);
            if (isDepth) {
               GL11.glTexParameteri(3553, 34892, 0);
            }

            GL11.glTexImage2D(3553, 0, internal, width, height, 0, layout, type, (ByteBuffer)null);
            this.fbo = GL30.glGenFramebuffers();
            GL30.glBindFramebuffer(36160, this.fbo);
            int point = !isDepth ? '賠' : (layout == 34041 ? '舚' : '贀');
            GL30.glFramebufferTexture2D(36160, point, 3553, this.texture, 0);
            if (isDepth) {
               GL11.glDrawBuffer(0);
               GL11.glReadBuffer(0);
            }

            boolean ok = GL30.glCheckFramebufferStatus(36160) == 36053;
            if (!ok) {
               this.release();
            }

            return ok;
         }
      }

      boolean colour(int width, int height, int internal) {
         return this.sized(width, height, internal, 6408, 5126);
      }

      void release() {
         if (this.fbo != 0) {
            GL30.glDeleteFramebuffers(this.fbo);
         }

         if (this.texture != 0) {
            GlStateManager.deleteTexture(this.texture);
         }

         this.fbo = this.texture = this.w = this.h = this.format = 0;
      }
   }
}
