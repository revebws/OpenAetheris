package dev.aetheris.mc189.perf.clouds;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Locale;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_82920792;
import org.lwjgl.BufferUtils;

public final class CloudFastCull {
   public static final boolean ENABLED = Opt.enabled("cloudfastcull") && PerfConfig.bool("aetheris.cloudfastcull", false);
   public static boolean on = ENABLED;
   private static final double EPS = 0.015625;
   private static final float C = 4.8828125E-4F;
   private static int mesh = -1;
   private static int oldMesh = -1;
   private static int vertices;
   private static boolean built;
   private static int keyX0 = Integer.MIN_VALUE;
   private static int keyX1;
   private static int keyZ0;
   private static int keyZ1;
   private static int keyThreshold;
   private static int[] keyMask;
   private static ByteBuffer upload;
   private static final float[] verts = new float[5120];
   private static long rebuilds;
   private static long draws;

   private CloudFastCull() {
   }

   public static boolean draw(C_82920792 textures, C_22168528 location, float s, float t) {
      if (on && Opt.arcFullRequested() && ArcFrame.full()) {
         int threshold = CloudCull.threshold();
         if (threshold < 0) {
            return false;
         } else {
            int[] mask = CloudCull.fastMask(textures, location);
            if (mask == null) {
               return false;
            } else {
               double sx = s * 256.0;
               double sz = t * 256.0;
               int x0 = (int)Math.floor(sx - 0.015625);
               int x1 = (int)Math.floor(sx + 0.015625);
               int z0 = (int)Math.floor(sz - 0.015625);
               int z1 = (int)Math.floor(sz + 0.015625);
               if (!built || x0 != keyX0 || x1 != keyX1 || z0 != keyZ0 || z1 != keyZ1 || threshold != keyThreshold || mask != keyMask) {
                  build(mask, threshold, x0, x1, z0, z1);
                  if (!built) {
                     return false;
                  }
               }

               if (vertices > 0) {
                  CompatRecorder.drawMeshRange(mesh, 3, CloudMeshes.rotateQuads() ? vertices : 0, vertices, upload);
               }

               draws++;
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static String state() {
      return String.format(
         Locale.ROOT,
         "%d of 256 quads, window x %d..%d z %d..%d, mesh #%d, %d culled draws so far",
         vertices / 4,
         keyX0,
         keyX1 + 4,
         keyZ0,
         keyZ1 + 4,
         rebuilds,
         draws
      );
   }

   private static void build(int[] mask, int threshold, int x0, int x1, int z0, int z1) {
      long t0 = System.nanoTime();
      int used = 0;
      int quads = 0;

      for (int u = -256; u < 256; u += 32) {
         for (int v = -256; v < 256; v += 32) {
            if (any(mask, threshold, u / 8 + x0, u / 8 + 4 + x1, v / 8 + z0, v / 8 + 4 + z1)) {
               used = vert(used, u, v + 32);
               used = vert(used, u + 32, v + 32);
               used = vert(used, u + 32, v);
               used = vert(used, u, v);
               quads++;
            }
         }
      }

      if (upload == null) {
         upload = BufferUtils.createByteBuffer(verts.length * 4 * 2);
      }

      upload.clear();
      FloatBuffer fb = upload.asFloatBuffer();
      fb.put(verts, 0, used);
      CloudMeshes.putRotated(fb, verts, used);
      upload.limit(Math.max(used * 2, 1) * 4);
      CompatRecorder.meshRelease(oldMesh);
      oldMesh = mesh;
      mesh = -1;
      vertices = used / 5;
      if (used > 0) {
         byte[] data = new byte[used * 2 * 4];
         upload.duplicate().get(data);
         mesh = CompatRecorder.meshCreate(3, 7, data, vertices * 2);
      }

      built = used == 0 || mesh > 0;
      keyX0 = x0;
      keyX1 = x1;
      keyZ0 = z0;
      keyZ1 = z1;
      keyThreshold = threshold;
      keyMask = mask;
      rebuilds++;
      if (rebuilds <= 3L) {
         AetherisClient.LOGGER.info("[cloudfastcull] mesh #{}: {} of 256 quads, built in {} us", rebuilds, quads, (System.nanoTime() - t0) / 1000L);
      }
   }

   private static int vert(int at, int x, int z) {
      verts[at] = x;
      verts[at + 1] = 0.0F;
      verts[at + 2] = z;
      verts[at + 3] = x * 4.8828125E-4F;
      verts[at + 4] = z * 4.8828125E-4F;
      return at + 5;
   }

   private static boolean any(int[] mask, int threshold, int cx0, int cx1, int cz0, int cz1) {
      for (int z = cz0; z <= cz1; z++) {
         int row = (z & 0xFF) * 256;

         for (int x = cx0; x <= cx1; x++) {
            if (mask[row + (x & 0xFF)] > threshold) {
               return true;
            }
         }
      }

      return false;
   }
}
