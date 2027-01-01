package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.compat.CompatGlProbe;
import java.util.Arrays;

public final class ParallelProbe {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.parallelProbe");
   private static final int CHUNK = Math.max(1, Integer.getInteger("aetheris.diag.parallelProbe.chunk", 8));
   private static final String[] FIELDS = new String[]{
      "blend", "depthMask", "lighting", "alphaTest", "cull", "activeTexture", "blendSrc", "blendDst", "depthFunc"
   };
   private static final int F = FIELDS.length;
   private static final int G = 6;
   private static final int R = CompatGlProbe.RASTER_FIELDS.length;
   private static boolean inLoop;
   private static int index;
   private static final int[] ref = new int[F];
   private static final int[] cur = new int[F];
   private static final int[] prev = new int[F];
   private static final int[] refMirror = new int[6];
   private static final int[] curMirror = new int[6];
   private static final int[] prevMirror = new int[6];
   private static final int[] refRaster = new int[R];
   private static final int[] curRaster = new int[R];
   private static final long[] entRaster = new long[R];
   private static final long[] chunkRaster = new long[R];
   private static int capsDiffer;
   private static int capsDifferChunk;
   private static long loops;
   private static long entities;
   private static long chunks;
   private static long entCapture;
   private static long chunkCapture;
   private static long entMirror;
   private static long chunkMirror;
   private static long stepCapture;
   private static long stepMirror;
   private static final long[] entField = new long[F];
   private static final long[] chunkField = new long[F];
   private static final long[] entGroup = new long[6];
   private static final long[] chunkGroup = new long[6];
   private static long lastLog;

   private ParallelProbe() {
   }

   public static void loopStart() {
      inLoop = true;
      index = 0;
   }

   public static void loopEnd() {
      if (inLoop && index > 0) {
         loops++;
      }

      inLoop = false;
      long now = System.nanoTime();
      if (now - lastLog >= 10000000000L) {
         lastLog = now;
         log();
      }
   }

   public static void entity() {
      if (inLoop) {
         capture(cur);
         CompatGlProbe.snapshot(curMirror);
         CompatGlProbe.raster(curRaster);
         int i = index++;
         if (i == 0) {
            System.arraycopy(cur, 0, ref, 0, F);
            System.arraycopy(curMirror, 0, refMirror, 0, 6);
            System.arraycopy(curRaster, 0, refRaster, 0, R);
         } else {
            entities++;
            boolean chunk = i % CHUNK == 0;
            if (chunk) {
               chunks++;
            }

            boolean c = false;

            for (int k = 0; k < F; k++) {
               if (cur[k] != ref[k]) {
                  c = true;
                  entField[k]++;
                  if (chunk) {
                     chunkField[k]++;
                  }
               }
            }

            boolean m = false;

            for (int kx = 0; kx < 6; kx++) {
               if (curMirror[kx] != refMirror[kx]) {
                  m = true;
                  entGroup[kx]++;
                  if (chunk) {
                     chunkGroup[kx]++;
                  }
               }
            }

            for (int kxx = 0; kxx < R; kxx++) {
               if (curRaster[kxx] != refRaster[kxx]) {
                  entRaster[kxx]++;
                  if (chunk) {
                     chunkRaster[kxx]++;
                  }
               }
            }

            int caps = curRaster[0] ^ refRaster[0];
            capsDiffer |= caps;
            if (chunk) {
               capsDifferChunk |= caps;
            }

            if (c) {
               entCapture++;
               if (chunk) {
                  chunkCapture++;
               }
            }

            if (m) {
               entMirror++;
               if (chunk) {
                  chunkMirror++;
               }
            }

            if (!Arrays.equals(cur, prev)) {
               stepCapture++;
            }

            if (!Arrays.equals(curMirror, prevMirror)) {
               stepMirror++;
            }
         }

         System.arraycopy(cur, 0, prev, 0, F);
         System.arraycopy(curMirror, 0, prevMirror, 0, 6);
      }
   }

   private static void capture(int[] out) {
      out[0] = EntityCapture.MAIN.blend ? 1 : 0;
      out[1] = EntityCapture.MAIN.depthMask ? 1 : 0;
      out[2] = EntityCapture.MAIN.lighting ? 1 : 0;
      out[3] = EntityCapture.MAIN.alphaTest ? 1 : 0;
      out[4] = EntityCapture.MAIN.cull ? 1 : 0;
      out[5] = EntityCapture.MAIN.activeTexture;
      out[6] = EntityCapture.MAIN.blendSrc;
      out[7] = EntityCapture.MAIN.blendDst;
      out[8] = EntityCapture.MAIN.depthFunc;
   }

   private static void log() {
      StringBuilder s = new StringBuilder(256);
      s.append("[parallelprobe] loops ")
         .append(loops)
         .append(", entities after the first ")
         .append(entities)
         .append(", chunk starts (")
         .append(CHUNK)
         .append(") ")
         .append(chunks)
         .append("; differ from the loop start: recorded state ")
         .append(entCapture)
         .append(" entities / ")
         .append(chunkCapture)
         .append(" chunks, compat mirror ")
         .append(entMirror)
         .append(" / ")
         .append(chunkMirror)
         .append("; changed from the entity before: recorded state ")
         .append(stepCapture)
         .append(", compat mirror ")
         .append(stepMirror)
         .append("; fields");

      for (int k = 0; k < F; k++) {
         if (entField[k] != 0L) {
            s.append(' ').append(FIELDS[k]).append(' ').append(entField[k]).append('/').append(chunkField[k]);
         }
      }

      s.append("; groups");

      for (int kx = 0; kx < 6; kx++) {
         if (entGroup[kx] != 0L) {
            s.append(' ').append(CompatGlProbe.NAMES[kx]).append(' ').append(entGroup[kx]).append('/').append(chunkGroup[kx]);
         }
      }

      s.append("; raster fields");

      for (int kxx = 0; kxx < R; kxx++) {
         if (entRaster[kxx] != 0L) {
            s.append(' ').append(CompatGlProbe.RASTER_FIELDS[kxx]).append(' ').append(entRaster[kxx]).append('/').append(chunkRaster[kxx]);
         }
      }

      s.append("; cap bits 0x").append(Integer.toHexString(capsDiffer)).append(" (chunk starts 0x").append(Integer.toHexString(capsDifferChunk)).append(')');
      AetherisClient.LOGGER.info(s.toString());
   }
}
