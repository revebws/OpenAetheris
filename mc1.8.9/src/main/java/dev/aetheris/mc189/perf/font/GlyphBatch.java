package dev.aetheris.mc189.perf.font;

import dev.aetheris.mc189.compat.CompatRecorder;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_82920792;
import org.lwjgl.opengl.GL11;

public final class GlyphBatch {
   private static final int STRIDE = 20;
   private static final int OFF_UV = 8;
   private static final int OFF_COLOR = 16;
   private static final int GL_QUADS = 7;
   private static final int GL_VERTEX_ARRAY = 32884;
   private static final int GL_COLOR_ARRAY = 32886;
   private static final int GL_TEXTURE_COORD_ARRAY = 32888;
   private static ByteBuffer buf = alloc(1024);
   private static int vertices;
   private static C_82920792 engine;
   private static C_22168528 texture;
   private static final boolean LITTLE = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
   public static boolean decorations = !Boolean.getBoolean("aetheris.disableBatchedDecorations");
   public static long decorationQuads;
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.decorAB");
   private static int abRow;
   private static LabelGlyphs.Run recording;
   private static boolean undrawn;

   public static String finishRow() {
      String fields = "," + (decorations ? 1 : 0);
      abRow = abRow + 1 & 7;
      decorations = (150 & 1 << abRow) != 0;
      return fields;
   }

   private GlyphBatch() {
   }

   public static int pack(int r, int g, int b, int a) {
      return LITTLE ? a << 24 | b << 16 | g << 8 | r : r << 24 | g << 16 | b << 8 | a;
   }

   private static ByteBuffer alloc(int quads) {
      return ByteBuffer.allocateDirect(quads * 4 * 20).order(ByteOrder.nativeOrder());
   }

   public static void useTexture(C_82920792 manager, C_22168528 tex) {
      if (tex != texture || manager != engine) {
         flush();
         engine = manager;
         texture = tex;
      }
   }

   public static void quad(
      float x0,
      float y0,
      float u0,
      float v0,
      float x1,
      float y1,
      float u1,
      float v1,
      float x2,
      float y2,
      float u2,
      float v2,
      float x3,
      float y3,
      float u3,
      float v3,
      int rgba
   ) {
      ByteBuffer b = buf;
      int p = vertices * 20;
      if (p + 80 > b.capacity()) {
         b = grow();
      }

      put(b, p, x0, y0, u0, v0, rgba);
      put(b, p + 20, x1, y1, u1, v1, rgba);
      put(b, p + 40, x2, y2, u2, v2, rgba);
      put(b, p + 60, x3, y3, u3, v3, rgba);
      vertices += 4;
   }

   private static void put(ByteBuffer b, int p, float x, float y, float u, float v, int rgba) {
      b.putFloat(p, x);
      b.putFloat(p + 4, y);
      b.putFloat(p + 8, u);
      b.putFloat(p + 12, v);
      b.putInt(p + 16, rgba);
   }

   private static ByteBuffer grow() {
      ByteBuffer bigger = alloc(buf.capacity() / 80 * 2);
      ((Buffer)buf).position(0);
      ((Buffer)buf).limit(vertices * 20);
      bigger.put(buf);
      buf = bigger;
      return bigger;
   }

   public static boolean isEmpty() {
      return vertices == 0;
   }

   public static void record(LabelGlyphs.Run run) {
      recording = run;
      undrawn = false;
   }

   public static void recordOnly(LabelGlyphs.Run run) {
      recording = run;
      undrawn = true;
   }

   public static void markDecoration() {
      decorationQuads++;
      if (recording != null) {
         recording.decorated = true;
      }
   }

   private static byte[] snapshot() {
      byte[] data = new byte[vertices * 20];
      ((Buffer)buf).position(0);
      buf.get(data);
      ((Buffer)buf).position(0);
      return data;
   }

   public static void replay(C_82920792 manager, C_22168528 sheet, byte[] data) {
      useTexture(manager, sheet);
      if (data.length > buf.capacity()) {
         buf = alloc(Math.max(data.length / 80, buf.capacity() / 80 * 2));
      }

      ((Buffer)buf).clear();
      buf.put(data);
      ((Buffer)buf).position(0);
      vertices = data.length / 20;
   }

   public static void flush() {
      int n = vertices;
      if (n != 0) {
         if (recording != null) {
            recording.append(texture, snapshot());
         }

         vertices = 0;
         if (!undrawn) {
            engine.m_69671809(texture);
            ByteBuffer b = buf;
            if (CompatRecorder.ON && CompatRecorder.glyphs(b, n)) {
               C_37925375.m_46595713();
            } else {
               ((Buffer)b).limit(b.capacity());
               ((Buffer)b).position(0);
               GL11.glVertexPointer(2, 5126, 20, b);
               ((Buffer)b).position(8);
               GL11.glTexCoordPointer(2, 5126, 20, b);
               ((Buffer)b).position(16);
               GL11.glColorPointer(4, 5121, 20, b);
               GL11.glEnableClientState(32884);
               GL11.glEnableClientState(32888);
               GL11.glEnableClientState(32886);
               GL11.glDrawArrays(7, 0, n);
               GL11.glDisableClientState(32884);
               GL11.glDisableClientState(32888);
               GL11.glDisableClientState(32886);
               C_37925375.m_46595713();
            }
         }
      }
   }

   static {
      if (AB) {
         decorations = false;
      }
   }
}
