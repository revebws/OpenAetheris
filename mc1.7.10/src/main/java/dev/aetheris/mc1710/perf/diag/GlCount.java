package dev.aetheris.mc1710.perf.diag;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class GlCount {
   public static final String[] NAMES = new String[]{
      "callList",
      "callLists",
      "listsCalled",
      "drawArrays",
      "drawElements",
      "begin",
      "bindTexture",
      "enable",
      "disable",
      "blendFunc",
      "alphaFunc",
      "depthMask",
      "color4f",
      "shadeModel",
      "pushMatrix",
      "popMatrix",
      "texSubImage2D",
      "newList",
      "clientState"
   };
   public static final long[] COUNTS = new long[NAMES.length];
   public static final boolean SKIP_LISTS = Boolean.getBoolean("aetheris.diag.glCount.skipLists");
   public static final int CALL_LIST = 0;
   public static final int CALL_LISTS = 1;
   public static final int LISTS_CALLED = 2;
   public static final int DRAW_ARRAYS = 3;
   public static final int DRAW_ELEMENTS = 4;
   public static final int BEGIN = 5;
   public static final int BIND_TEXTURE = 6;
   public static final int ENABLE = 7;
   public static final int DISABLE = 8;
   public static final int BLEND_FUNC = 9;
   public static final int ALPHA_FUNC = 10;
   public static final int DEPTH_MASK = 11;
   public static final int COLOR4F = 12;
   public static final int SHADE_MODEL = 13;
   public static final int PUSH = 14;
   public static final int POP = 15;
   public static final int TEX_SUB_IMAGE = 16;
   public static final int NEW_LIST = 17;
   public static final int CLIENT_STATE = 18;
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static long frames;
   private static long lastReport = System.nanoTime();

   private GlCount() {
   }

   public static void frame() {
      frames++;
      long now = System.nanoTime();
      if (now - lastReport > 10000000000L && frames > 0L) {
         lastReport = now;
         StringBuilder sb = new StringBuilder("[glcount] per frame over ").append(frames).append(" frames:");

         for (int i = 0; i < NAMES.length; i++) {
            sb.append(' ').append(NAMES[i]).append('=').append(String.format("%.1f", (double)COUNTS[i] / frames));
            COUNTS[i] = 0L;
         }

         frames = 0L;
         LOGGER.info(sb.toString());
      }
   }
}
