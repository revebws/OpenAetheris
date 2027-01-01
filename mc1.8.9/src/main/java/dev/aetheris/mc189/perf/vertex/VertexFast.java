package dev.aetheris.mc189.perf.vertex;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.CpuAb;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class VertexFast {
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.vertexFastCheck");
   private static final boolean AB = CpuAb.AB;
   private static final boolean LITTLE = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
   private static boolean on = true;
   private static long compared;
   private static long different;

   private VertexFast() {
   }

   public static void pair(boolean use) {
      on = use;
   }

   public static boolean off() {
      return AB && !on;
   }

   public static void floats(ByteBuffer to, int at, float a, float b, float c) {
      to.putFloat(at, a);
      to.putFloat(at + 4, b);
      to.putFloat(at + 8, c);
   }

   public static void floats(ByteBuffer to, int at, float a, float b) {
      to.putFloat(at, a);
      to.putFloat(at + 4, b);
   }

   public static boolean words(ByteBuffer to) {
      return LITTLE && to.order() == ByteOrder.LITTLE_ENDIAN;
   }

   public static int word(int red, int green, int blue, int alpha) {
      return red & 0xFF | (green & 0xFF) << 8 | (blue & 0xFF) << 16 | alpha << 24;
   }

   public static byte[] taken(ByteBuffer from, int at, int bytes) {
      byte[] b = new byte[bytes];

      for (int i = 0; i < bytes; i++) {
         b[i] = from.get(at + i);
         from.put(at + i, (byte)(~b[i]));
      }

      return b;
   }

   public static void compare(byte[] ours, ByteBuffer game, int at, boolean sameNext) {
      boolean same = sameNext;

      for (int i = 0; i < ours.length; i++) {
         same &= ours[i] == game.get(at + i);
      }

      if (!same && different++ < 10L) {
         AetherisClient.LOGGER.error("[vertexfast] an element of a vertex is not what the game writes");
      }

      if ((++compared & 4194303L) == 0L || compared == 1000L) {
         AetherisClient.LOGGER.info("[vertexfast] compared {} elements, {} different", compared, different);
      }
   }

   public static long[] counts() {
      return new long[]{compared, different};
   }
}
