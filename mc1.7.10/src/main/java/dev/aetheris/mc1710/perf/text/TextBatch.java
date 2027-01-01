package dev.aetheris.mc1710.perf.text;

import dev.aetheris.mc189.compat.CompatRecorder;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_82920792;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class TextBatch {
   public static boolean abOff;
   private static final int FLOATS_PER_VERTEX = 5;
   private static final int MAX_VERTICES = 6144;
   private static final ByteBuffer BYTES = BufferUtils.createByteBuffer(122880);
   private static final FloatBuffer VERTS = BYTES.asFloatBuffer();
   private static final FloatBuffer UVS = VERTS.slice();
   public static long draws;
   private static boolean active;
   private static C_22168528 bound;
   private static int vertices;
   private static int glyphMode = -1;
   private static int glyphVertices;
   private static final float[] GLYPH = new float[20];
   private static float u;
   private static float v;

   private TextBatch() {
   }

   public static void begin() {
      active = !abOff;
      bound = null;
      vertices = 0;
      glyphMode = -1;
      glyphVertices = 0;
   }

   public static void end() {
      if (active) {
         flush();
         active = false;
      }

      bound = null;
   }

   public static void flush() {
      if (vertices != 0) {
         if (CompatRecorder.full() && CompatRecorder.arrays(3, 4, BYTES, vertices)) {
            draws++;
            vertices = 0;
         } else {
            VERTS.limit(vertices * 5);
            UVS.limit(vertices * 5 - 3);
            GL11.glVertexPointer(3, 20, VERTS);
            GL11.glTexCoordPointer(2, 20, UVS);
            GL11.glEnableClientState(32884);
            GL11.glEnableClientState(32888);
            GL11.glDrawArrays(4, 0, vertices);
            draws++;
            GL11.glDisableClientState(32888);
            GL11.glDisableClientState(32884);
            VERTS.clear();
            UVS.clear();
            vertices = 0;
         }
      }
   }

   public static void bind(C_82920792 textures, C_22168528 id) {
      if (!active) {
         textures.m_69671809(id);
      } else if (id != bound && !id.equals(bound)) {
         flush();
         textures.m_69671809(id);
         bound = id;
      }
   }

   public static void glBegin(int mode) {
      if (!active) {
         GL11.glBegin(mode);
      } else {
         glyphMode = mode;
         glyphVertices = 0;
      }
   }

   public static void glTexCoord2f(float s, float t) {
      if (!active) {
         GL11.glTexCoord2f(s, t);
      } else {
         u = s;
         v = t;
      }
   }

   public static void glVertex3f(float x, float y, float z) {
      if (!active) {
         GL11.glVertex3f(x, y, z);
      } else {
         if (glyphVertices < 4) {
            int o = glyphVertices * 5;
            GLYPH[o] = x;
            GLYPH[o + 1] = y;
            GLYPH[o + 2] = z;
            GLYPH[o + 3] = u;
            GLYPH[o + 4] = v;
         }

         glyphVertices++;
      }
   }

   public static void glEnd() {
      if (!active) {
         GL11.glEnd();
      } else if (glyphMode == 5 && glyphVertices == 4) {
         if (vertices + 6 > 6144) {
            flush();
         }

         put(0);
         put(1);
         put(2);
         put(2);
         put(1);
         put(3);
         glyphMode = -1;
         glyphVertices = 0;
      } else {
         drawGlyphImmediate();
      }
   }

   private static void put(int corner) {
      int src = corner * 5;
      int dst = vertices * 5;

      for (int i = 0; i < 5; i++) {
         VERTS.put(dst + i, GLYPH[src + i]);
      }

      vertices++;
   }

   private static void drawGlyphImmediate() {
      flush();
      GL11.glBegin(glyphMode);
      int i = 0;

      for (int n = Math.min(glyphVertices, 4); i < n; i++) {
         int o = i * 5;
         GL11.glTexCoord2f(GLYPH[o + 3], GLYPH[o + 4]);
         GL11.glVertex3f(GLYPH[o], GLYPH[o + 1], GLYPH[o + 2]);
      }

      GL11.glEnd();
      glyphMode = -1;
      glyphVertices = 0;
   }

   static {
      VERTS.position(3);
      VERTS.position(0);
   }
}
