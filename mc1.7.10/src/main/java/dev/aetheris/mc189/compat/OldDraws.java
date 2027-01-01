package dev.aetheris.mc189.compat;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public final class OldDraws {
   private static final int FROM = 8;
   private static final int U = 3;
   private static final int V = 4;
   private static final int COLOUR = 5;
   private static final int NORMAL = 6;
   private static final int LIGHT = 7;
   private static final int TEXTURED = 1;
   private static final int COLOURED = 2;
   private static final int NORMALS = 4;
   private static final int LIT = 8;
   private static final int[] FORMAT = new int[16];
   private static final int[][] TAKE = new int[16][];
   private static int[] scratch = new int[8192];
   private static ByteBuffer bytes = ByteBuffer.allocateDirect(4 * scratch.length).order(ByteOrder.nativeOrder());
   private static IntBuffer ints = bytes.asIntBuffer();

   private OldDraws() {
   }

   private static void put(int flags, int format, int... rest) {
      int[] take = new int[3 + rest.length];
      take[1] = 1;
      take[2] = 2;
      System.arraycopy(rest, 0, take, 3, rest.length);
      FORMAT[flags] = format;
      TAKE[flags] = take;
   }

   static int formatOf(int flags) {
      return FORMAT[flags] != 0 ? FORMAT[flags] : FORMAT[full(flags)];
   }

   private static int full(int flags) {
      int all = flags | 1 | 2;
      return FORMAT[all] != 0 ? all : all | 8;
   }

   public static boolean draw(int[] from, int count, int mode, boolean textured, boolean coloured, boolean lit, boolean normals) {
      if (count != 0 && CompatRecorder.full()) {
         int flags = (textured ? 1 : 0) | (coloured ? 2 : 0) | (lit ? 8 : 0) | (normals ? 4 : 0);
         int as = flags;
         if (FORMAT[flags] == 0) {
            as = full(flags);
            fill(from, count, as & ~flags);
         }

         int[] take = TAKE[as];
         int stride = take.length;
         int n = count * stride;
         if (scratch.length < n) {
            scratch = new int[Math.max(n, 2 * scratch.length)];
         }

         pack(from, count, take, scratch);
         if (ints.capacity() < n) {
            bytes = ByteBuffer.allocateDirect(4 * scratch.length).order(ByteOrder.nativeOrder());
            ints = bytes.asIntBuffer();
         }

         ints.clear();
         ints.put(scratch, 0, n);
         return CompatRecorder.arrays(FORMAT[as], mode, bytes, count);
      } else {
         return false;
      }
   }

   static void pack(int[] from, int count, int[] take, int[] to) {
      int stride = take.length;

      for (int k = 0; k < stride; k++) {
         int i = 0;
         int a = take[k];

         for (int b = k; i < count; b += stride) {
            to[b] = from[a];
            i++;
            a += 8;
         }
      }
   }

   private static void fill(int[] from, int count, int missing) {
      if ((missing & 2) != 0) {
         int c = 0;

         for (int i = 3; i >= 0; i--) {
            c = c << 8 | Math.round(255.0F * Math.max(0.0F, Math.min(1.0F, CompatGl.color(i))));
         }

         int i = 0;

         for (int a = 5; i < count; a += 8) {
            from[a] = c;
            i++;
         }
      }

      if ((missing & 1) != 0) {
         int u = Float.floatToRawIntBits(CompatGl.texCoord0[0]);
         int v = Float.floatToRawIntBits(CompatGl.texCoord0[1]);
         int i = 0;

         for (int a = 0; i < count; a += 8) {
            from[a + 3] = u;
            from[a + 4] = v;
            i++;
         }
      }

      if ((missing & 8) != 0) {
         int light = (int)CompatGl.texCoord1[0] & 65535 | (int)CompatGl.texCoord1[1] << 16;
         int i = 0;

         for (int a = 7; i < count; a += 8) {
            from[a] = light;
            i++;
         }
      }
   }

   static int[] take(int flags) {
      return TAKE[FORMAT[flags] != 0 ? flags : full(flags)];
   }

   static {
      put(0, 1);
      put(2, 2, 5);
      put(1, 3, 3, 4);
      put(4, 4, 6);
      put(3, 5, 3, 4, 5);
      put(5, 6, 3, 4, 6);
      put(7, 8, 3, 4, 5, 6);
      put(11, 11, 3, 4, 5, 7);
      put(15, 13, 3, 4, 5, 7, 6);
   }
}
