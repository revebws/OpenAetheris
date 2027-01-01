package dev.aetheris.mc189.perf.vertex;

import dev.aetheris.mc189.AetherisClient;
import java.nio.ByteBuffer;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;

public final class QuadWords {
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.quadWordsCheck");
   private static final int COLOURED = 6;
   private static final int PLAIN = 5;
   private static final int[] BEAM = new int[96];
   private static final int[] ICON = new int[20];
   private static boolean on = true;
   private static int at = -1;
   private static float red = -1.0F;
   private static float green;
   private static float blue;
   private static float alpha;
   private static int colour;
   private static boolean iconToCheck;
   private static long compared;
   private static long different;

   private QuadWords() {
   }

   public static void pair(boolean use) {
      on = use;
   }

   private static QuadWords.Sink sink(C_93396801 wr, C_26773790 format, int vertices) {
      return on && wr instanceof QuadWords.Sink s && s.aetheris$takesWords(format, vertices) ? s : null;
   }

   public static void begin(C_93396801 wr) {
      at = sink(wr, C_90362304.f_70949019, BEAM.length / 6) != null ? 0 : -1;
   }

   public static boolean pos(C_93396801 wr, double x, double y, double z) {
      int i = at;
      if (i < 0) {
         return false;
      } else if (i == BEAM.length) {
         store(wr);
         return false;
      } else {
         put(BEAM, i, x, y, z);
         return !CHECK;
      }
   }

   public static boolean tex(double u, double v) {
      int i = at;
      if (i < 0) {
         return false;
      } else {
         BEAM[i + 3] = Float.floatToRawIntBits((float)u);
         BEAM[i + 4] = Float.floatToRawIntBits((float)v);
         return !CHECK;
      }
   }

   public static boolean color(float r, float g, float b, float a) {
      int i = at;
      if (i < 0) {
         return false;
      } else {
         if (r != red || g != green || b != blue || a != alpha) {
            red = r;
            green = g;
            blue = b;
            alpha = a;
            colour = VertexFast.word((int)(r * 255.0F), (int)(g * 255.0F), (int)(b * 255.0F), (int)(a * 255.0F));
         }

         BEAM[i + 5] = colour;
         return !CHECK;
      }
   }

   public static boolean endVertex() {
      if (at < 0) {
         return false;
      } else {
         at += 6;
         return !CHECK;
      }
   }

   public static void draw(C_93396801 wr) {
      if (at >= 0) {
         store(wr);
      }
   }

   private static void store(C_93396801 wr) {
      int words = at;
      at = -1;
      if (CHECK) {
         compare(wr, BEAM, words, wr.m_34710145() - words / 6, 6);
      } else {
         ((QuadWords.Sink)wr).aetheris$putWords(BEAM, words, words / 6);
      }
   }

   public static boolean icon(C_93396801 wr, double x0, double y0, double x1, double y1, double z, float u0, float v0, float u1, float v1) {
      QuadWords.Sink s = sink(wr, C_90362304.f_42968381, 4);
      if (s == null) {
         return false;
      } else {
         icon(ICON, x0, y0, x1, y1, z, u0, v0, u1, v1);
         if (CHECK) {
            iconToCheck = true;
            return false;
         } else {
            s.aetheris$putWords(ICON, ICON.length, 4);
            return true;
         }
      }
   }

   public static void iconWritten(C_93396801 wr) {
      if (iconToCheck) {
         iconToCheck = false;
         compare(wr, ICON, ICON.length, wr.m_34710145() - 4, 5);
      }
   }

   static void icon(int[] to, double x0, double y0, double x1, double y1, double z, float u0, float v0, float u1, float v1) {
      corner(to, 0, x0, y1, z, u0, v1);
      corner(to, 5, x1, y1, z, u1, v1);
      corner(to, 10, x1, y0, z, u1, v0);
      corner(to, 15, x0, y0, z, u0, v0);
   }

   private static void corner(int[] to, int i, double x, double y, double z, float u, float v) {
      put(to, i, x, y, z);
      to[i + 3] = Float.floatToRawIntBits(u);
      to[i + 4] = Float.floatToRawIntBits(v);
   }

   private static void put(int[] to, int i, double x, double y, double z) {
      to[i] = Float.floatToRawIntBits((float)(x + 0.0));
      to[i + 1] = Float.floatToRawIntBits((float)(y + 0.0));
      to[i + 2] = Float.floatToRawIntBits((float)(z + 0.0));
   }

   private static void compare(C_93396801 wr, int[] words, int count, int first, int perVertex) {
      ByteBuffer b = wr.m_95686520();
      boolean same = first >= 0;

      for (int i = 0; same && i < count; i++) {
         same = b.getInt((first * perVertex + i) * 4) == words[i];
      }

      count(same);
   }

   private static void count(boolean same) {
      if (!same && different++ < 10L) {
         AetherisClient.LOGGER.error("[quadwords] the words of quads are not what the game writes");
      }

      if ((++compared & 262143L) == 0L || compared == 1000L) {
         AetherisClient.LOGGER.info("[quadwords] compared {} draws and icons, {} different", compared, different);
      }
   }

   public static long[] counts() {
      return new long[]{compared, different};
   }

   public interface Sink {
      boolean aetheris$takesWords(C_26773790 var1, int var2);

      void aetheris$putWords(int[] var1, int var2, int var3);
   }
}
