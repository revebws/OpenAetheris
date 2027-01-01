package dev.aetheris.mc189.perf.clouds;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.shaders.Shaders;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_67935091;
import net.minecraft.unmapped.C_82920792;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class CloudCull {
   public static final boolean ENABLED = Opt.enabled("cloudcull") && PerfConfig.bool("aetheris.cloudcull", true);
   private static final boolean ARC_REQUESTED = Opt.arcFullRequested();
   private static int mesh = -1;
   private static int oldMesh = -1;
   private static int rotatedFirst;
   public static boolean alphaSeen;
   public static boolean alphaOn;
   public static boolean alphaFuncSeen;
   public static int alphaFunc;
   public static float alphaRef;
   public static boolean fogSeen;
   public static boolean fogOn;
   public static boolean fogModeSeen;
   public static int fogMode;
   public static boolean fogStartSeen;
   public static float fogStart;
   public static boolean fogEndSeen;
   public static float fogEnd;
   public static boolean abOff;
   public static final boolean SCISSOR = Opt.enabled("cloudscissor") && PerfConfig.bool("aetheris.cloudscissor", true);
   public static boolean scissorOn = SCISSOR;
   private static final boolean OFF_CUT = Boolean.getBoolean("aetheris.diag.cloudScissorOffCut");
   private static boolean scissorFrame;
   private static boolean maskNearest;
   private static final int MAX_NEAR_FACES = 1024;
   private static final int[][] runFirst = new int[2][1025];
   private static final float[][] runLo = new float[][]{new float[5120], new float[5120]};
   private static final float[][] runHi = new float[][]{new float[5120], new float[5120]};
   private static final int[][] rectFirst = new int[2][1025];
   private static int[] rects = new int[2048];
   private static final float[] mvMatrix = new float[16];
   private static final float[] projMatrix = new float[16];
   private static final int[] viewportBox = new int[4];
   private static final int[] savedScissor = new int[4];
   private static long scissorFrames;
   private static long scissorDraws;
   private static final float TEX = 0.00390625F;
   private static final float EPS = 9.765625E-4F;
   public static boolean tileOrder = Boolean.getBoolean("aetheris.diag.cloudTileOrder");
   public static final boolean VANILLA_POS = Boolean.getBoolean("aetheris.diag.cloudVanillaPos");
   private static float tileX;
   private static float tileZ;
   private static float[] vertTileX = new float[8192];
   private static float[] vertTileZ = new float[8192];
   private static float[] vanillaVerts = new float[0];
   private static long vanillaUploads;
   private static final int[][] tileFirst = new int[4][65];
   private static long tileDraws;
   private static final int GL_GREATER = 516;
   private static final int GL_GEQUAL = 518;
   private static final int GL_LINEAR = 9729;
   private static final float CAMERA_SLACK = 8.0F;
   private static final float CELL = 12.0F;
   private static final int STRIDE = 20;
   private static final int GRID = 64;
   private static final int RADIUS = Math.max(0, PerfConfig.integer("aetheris.cloudcull.radius", ARC_REQUESTED && Opt.vulkanFullAsked() ? 0 : 1));
   private static boolean fullTile;
   private static final int ORIGIN = 24;
   private static int[] cellAlpha;
   private static int maskTexture = -1;
   private static boolean maskUsable;
   private static volatile boolean reloaded;
   private static boolean listening;
   private static int vbo = -1;
   private static int meshCellX = Integer.MIN_VALUE;
   private static int meshCellZ;
   private static int meshThreshold = -1;
   private static final int[] first = new int[4];
   private static final int[] count = new int[4];
   private static final int MAX_NEAR = 1024;
   private static final int[] nearCount = new int[2];
   private static final float[][] nearFixed = new float[2][1024];
   private static final float[][] nearLo = new float[2][1024];
   private static final int[][] cutEnd = new int[2][1025];
   private static final int[][] wholeStart = new int[2][1025];
   private static final int[] drawCut = new int[2];
   private static final int[][] nGx = new int[2][1024];
   private static final int[][] nGz = new int[2][1024];
   private static final int[][] nAn = new int[2][1024];
   private static final float[][] nTex = new float[2][1024];
   private static final float[][] nTexB = new float[2][1024];
   private static final float[][] nPosB = new float[2][1024];
   private static final float[][] nReach = new float[2][1024];
   private static final Integer[] order = new Integer[1024];
   private static float[] verts = new float[163840];
   private static ByteBuffer upload;
   private static int used;
   private static long rebuilds;
   private static int lastRuns;
   private static int lastBoxes;
   private static boolean[] visible = new boolean[4096];
   private static int buildCellX;
   private static int buildCellZ;
   private static int buildThreshold;

   private static boolean useArc() {
      return ARC_REQUESTED && ArcFrame.full();
   }

   private CloudCull() {
   }

   public static boolean begin(C_82920792 textures, C_22168528 location, int cellX, int cellZ, float fracX, float fracZ, float cloudY) {
      scissorFrame = false;
      if (ENABLED && !abOff && alphaSeen && alphaOn && alphaFuncSeen && (alphaFunc == 516 || alphaFunc == 518)) {
         C_65241354 tex = textures.m_17123242(location);
         if (tex == null) {
            return false;
         } else {
            int id = tex.m_94041999();
            if (!listening) {
               listen();
            }

            if (id != maskTexture || reloaded) {
               reloaded = false;
               readMask(id);
            }

            if (!maskUsable) {
               return false;
            } else {
               int threshold = Math.max(0, (int)Math.floor(alphaRef * 255.0F - 1.5F));
               int cx = cellX & 0xFF;
               int cz = cellZ & 0xFF;
               if ((useArc() ? mesh <= 0 : vbo < 0) || cx != meshCellX || cz != meshCellZ || threshold != meshThreshold) {
                  build(cx, cz, threshold);
                  if (useArc() && mesh <= 0) {
                     return false;
                  }
               }

               chooseCut(fracX, fracZ, cloudY);
               if (VANILLA_POS) {
                  uploadVanilla(cellX, cellZ, fracX, fracZ, cloudY);
               }

               if (!useArc()) {
                  C_16155876.m_87322491(C_16155876.f_85492075, vbo);
                  C_16155876.m_13601716(C_16155876.f_46745136);
                  GL11.glVertexPointer(3, 5126, 20, 0L);
                  GL11.glTexCoordPointer(2, 5126, 20, 12L);
                  GL11.glEnableClientState(32884);
                  GL11.glEnableClientState(32888);
                  return true;
               } else {
                  scissorFrame = scissorOn && scissorUsable() && scissorRects();
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   private static void chooseCut(float fracX, float fracZ, float cloudY) {
      float limit;
      if (!SCISSOR || !scissorOn && OFF_CUT) {
         if (!fogSeen) {
            limit = -1.0F;
         } else if (!fogOn) {
            limit = Float.POSITIVE_INFINITY;
         } else if (fogModeSeen && fogMode == 9729 && fogStartSeen && fogEndSeen && fogEnd > fogStart) {
            limit = fogStart - 8.0F;
         } else {
            limit = -1.0F;
         }
      } else {
         limit = -1.0F;
      }

      float y = Math.max(Math.abs(cloudY), Math.abs(cloudY + 4.0F));

      for (int s = 0; s < 2; s++) {
         int n = nearCount[s];
         int k = 0;
         if (limit == Float.POSITIVE_INFINITY) {
            k = n;
         } else if (limit > y) {
            double h = ((double)limit * limit - (double)y * y) / 144.0;
            float fa = s == 0 ? fracX : fracZ;
            float fb = s == 0 ? fracZ : fracX;
            float[] fixed = nearFixed[s];

            for (float[] lo = nearLo[s]; k < n; k++) {
               double a = fixed[k] - fa;
               double b0 = lo[k] - fb;
               double b1 = lo[k] + 8.0F - fb;
               if (a * a + Math.max(b0 * b0, b1 * b1) > h) {
                  break;
               }
            }
         }

         drawCut[s] = k;
      }
   }

   private static void uploadVanilla(int cellX, int cellZ, float fracX, float fracZ, float cloudY) {
      int n = used / 5;
      if (vanillaVerts.length < used) {
         vanillaVerts = new float[verts.length];
      }

      float texX = cellX * 0.00390625F;
      float texZ = cellZ * 0.00390625F;
      float[] a = verts;
      float[] out = vanillaVerts;

      for (int i = 0; i < n; i++) {
         int o = i * 5;
         out[o] = vanillaAxis(vertTileX[i] - fracX, a[o] - vertTileX[i]);
         float y = a[o + 1];
         out[o + 1] = y == 0.0F ? cloudY + 0.0F : (y == 4.0F ? cloudY + 4.0F : cloudY + 4.0F - 9.765625E-4F);
         out[o + 2] = vanillaAxis(vertTileZ[i] - fracZ, a[o + 2] - vertTileZ[i]);
         out[o + 3] = a[o + 3] + texX;
         out[o + 4] = a[o + 4] + texZ;
      }

      boolean arc = useArc();
      int floats = arc ? used * 2 : used;
      ByteBuffer bytes = upload;
      bytes.clear();
      FloatBuffer fb = bytes.asFloatBuffer();
      fb.put(out, 0, used);
      if (arc) {
         CloudMeshes.putRotated(fb, out, used);
      }

      bytes.limit(floats * 4);
      if (arc) {
         byte[] data = new byte[floats * 4];
         bytes.duplicate().get(data);
         CompatRecorder.meshRelease(oldMesh);
         oldMesh = mesh;
         mesh = CompatRecorder.meshCreate(3, 7, data, floats / 5);
      } else {
         C_16155876.m_87322491(C_16155876.f_85492075, vbo);
         C_16155876.m_95198299(C_16155876.f_85492075, bytes, 35048);
         C_16155876.m_87322491(C_16155876.f_85492075, 0);
      }

      vanillaUploads++;
   }

   private static float vanillaAxis(float start, float a) {
      float k = (float)Math.floor(a);
      return k == a ? start + a : start + k + 1.0F - 9.765625E-4F;
   }

   public static long vanillaUploads() {
      return vanillaUploads;
   }

   public static boolean tileOrderUsable() {
      return tileOrder && nearCount[0] == 0 && nearCount[1] == 0 && !scissorFrame;
   }

   public static void drawTile(int group, int tile) {
      int a = tileFirst[group][tile];
      int n = tileFirst[group][tile + 1] - a;
      if (n > 0) {
         drawArrays(a, n);
         tileDraws++;
      }
   }

   public static long tileDraws() {
      return tileDraws;
   }

   public static void draw(int group) {
      if (group != 2 && group != 3) {
         if (count[group] > 0) {
            drawArrays(first[group], count[group]);
         }
      } else {
         int s = group - 2;
         if (scissorFrame && !CompatGl.scissorTest()) {
            int far = cutEnd[s][0] - first[group];
            if (far > 0) {
               drawArrays(first[group], far);
            }

            drawScissored(s);
         } else {
            int k = drawCut[s];
            int n = nearCount[s];
            int a = cutEnd[s][k] - first[group];
            if (a > 0) {
               drawArrays(first[group], a);
            }

            int b = wholeStart[s][n] - wholeStart[s][k];
            if (b > 0) {
               drawArrays(wholeStart[s][k], b);
            }
         }
      }
   }

   static int threshold() {
      return alphaSeen && alphaOn && alphaFuncSeen && (alphaFunc == 516 || alphaFunc == 518) ? Math.max(0, (int)Math.floor(alphaRef * 255.0F - 1.5F)) : -1;
   }

   static int[] fastMask(C_82920792 textures, C_22168528 location) {
      C_65241354 tex = textures.m_17123242(location);
      if (tex == null) {
         return null;
      } else {
         int id = tex.m_94041999();
         if (!listening) {
            listen();
         }

         if (id != maskTexture || reloaded) {
            reloaded = false;
            readMask(id);
         }

         return maskUsable && maskNearest ? cellAlpha : null;
      }
   }

   private static boolean scissorUsable() {
      return RADIUS >= 1 && CompatRecorder.full() && !Opt.vulkanFullAsked() && !Shaders.active() && !CompatGl.scissorTest();
   }

   private static boolean scissorRects() {
      if (CompatGl.matrix(true, projMatrix) && CompatGl.matrix(false, mvMatrix)) {
         CompatGl.viewportBox(viewportBox);
         if (viewportBox[2] > 0 && viewportBox[3] > 0) {
            CloudScissor.matrices(projMatrix, mvMatrix);
            int r = 0;
            int runs = 0;

            for (int s = 0; s < 2; s++) {
               int n = nearCount[s];
               float[] fixed = nearFixed[s];

               for (int j = 0; j < n; j++) {
                  int start = r;
                  rectFirst[s][j] = r;
                  float a = fixed[j];

                  for (int q = runFirst[s][j]; q < runFirst[s][j + 1]; q++) {
                     runs++;
                     float b0 = runLo[s][q];
                     float b1 = runHi[s][q];
                     if (rects.length < (r + 1) * 4) {
                        rects = Arrays.copyOf(rects, rects.length * 2);
                     }

                     boolean on = s == 0
                        ? CloudScissor.box(a, 0.0, b0, a, 4.0, b0, a, 0.0, b1, viewportBox, rects, r * 4)
                        : CloudScissor.box(b0, 0.0, a, b0, 4.0, a, b1, 0.0, a, viewportBox, rects, r * 4);
                     if (on) {
                        r = merge(start, r);
                     }
                  }
               }

               rectFirst[s][n] = r;
            }

            lastRuns = runs;
            lastBoxes = r;
            if (++scissorFrames <= 3L) {
               AetherisClient.LOGGER.info("[cloudcull] cloudscissor frame {}: {}", scissorFrames, scissorState());
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static String scissorState() {
      int x = rectFirst[0][nearCount[0]];
      return String.format(
         Locale.ROOT,
         "scissor frame %s, %d x-side and %d z-side boxes from %d runs of %d and %d near faces (%d and %d drawn cut), viewport %d %d %d %d, %d scissored draws so far",
         scissorFrame ? "on" : "off",
         x,
         lastBoxes - x,
         lastRuns,
         nearCount[0],
         nearCount[1],
         drawCut[0],
         drawCut[1],
         viewportBox[0],
         viewportBox[1],
         viewportBox[2],
         viewportBox[3],
         scissorDraws
      );
   }

   private static int merge(int start, int r) {
      int at = r;
      boolean again = true;

      while (again) {
         again = false;

         for (int k = start; k < at; k++) {
            if (CloudScissor.overlap(rects, k * 4, at * 4)) {
               int u = at * 4;
               int b = k * 4;
               int x0 = Math.min(rects[u], rects[b]);
               int y0 = Math.min(rects[u + 1], rects[b + 1]);
               int x1 = Math.max(rects[u + 2], rects[b + 2]);
               int y1 = Math.max(rects[u + 3], rects[b + 3]);
               int last = at - 1;
               if (k != last) {
                  System.arraycopy(rects, last * 4, rects, b, 4);
               }

               int l = last * 4;
               rects[l] = x0;
               rects[l + 1] = y0;
               rects[l + 2] = x1;
               rects[l + 3] = y1;
               at = last;
               again = true;
               break;
            }
         }
      }

      return at + 1;
   }

   private static void drawScissored(int s) {
      int n = nearCount[s];
      boolean on = false;

      for (int j = 0; j < n; j++) {
         int v0 = wholeStart[s][j];
         int nv = wholeStart[s][j + 1] - v0;
         if (nv > 0) {
            for (int q = rectFirst[s][j]; q < rectFirst[s][j + 1]; q++) {
               if (!on) {
                  CompatGl.scissorBox(savedScissor);
                  GL11.glEnable(3089);
                  on = true;
               }

               int o = q * 4;
               GL11.glScissor(rects[o], rects[o + 1], rects[o + 2] - rects[o], rects[o + 3] - rects[o + 1]);
               drawArrays(v0, nv);
               scissorDraws++;
            }
         }
      }

      if (on) {
         GL11.glDisable(3089);
         GL11.glScissor(savedScissor[0], savedScissor[1], savedScissor[2], savedScissor[3]);
      }
   }

   public static long scissorDraws() {
      return scissorDraws;
   }

   private static void drawArrays(int firstVertex, int vertices) {
      if (useArc()) {
         int first = CloudMeshes.rotateQuads() ? firstVertex + rotatedFirst : firstVertex;
         CompatRecorder.drawMeshRange(mesh, 3, first, vertices, upload);
      } else {
         GL11.glDrawArrays(7, firstVertex, vertices);
      }
   }

   public static void end() {
      if (!useArc()) {
         GL11.glDisableClientState(32884);
         GL11.glDisableClientState(32888);
         C_16155876.m_87322491(C_16155876.f_85492075, 0);
      }
   }

   public static long rebuilds() {
      return rebuilds;
   }

   private static void listen() {
      if (!listening) {
         listening = true;
         C_52500310 rm = Minecraft.m_20213497().m_11332062();
         if (rm instanceof C_67935091) {
            ((C_67935091)rm).m_53526000(m -> reloaded = true);
         }
      }
   }

   private static void readMask(int id) {
      long t0 = System.nanoTime();
      maskTexture = id;
      maskUsable = false;
      meshCellX = Integer.MIN_VALUE;
      int[] mirrored = null;
      int w;
      int h;
      int minFilter;
      int magFilter;
      if (useArc()) {
         int[] info = new int[4];
         mirrored = TextureMirror.readBase(id, info);
         if (mirrored == null) {
            AetherisClient.LOGGER.info("[cloudcull] clouds texture {} not mirrored: full mesh", id);
            return;
         }

         w = info[0];
         h = info[1];
         minFilter = info[2];
         magFilter = info[3];
      } else {
         w = GL11.glGetTexLevelParameteri(3553, 0, 4096);
         h = GL11.glGetTexLevelParameteri(3553, 0, 4097);
         minFilter = GL11.glGetTexParameteri(3553, 10241);
         magFilter = GL11.glGetTexParameteri(3553, 10240);
      }

      boolean nearest = minFilter == 9728 && magFilter == 9728;
      maskNearest = nearest;
      boolean linear = (minFilter == 9728 || minFilter == 9729) && (magFilter == 9728 || magFilter == 9729);
      String why = null;
      if (w <= 0 || h <= 0 || w > 4096 || h > 4096) {
         why = "texture size " + w + "x" + h;
      } else if (!nearest && (!linear || w < 256 || h < 256)) {
         why = "texture filters " + minFilter + "/" + magFilter + " at " + w + "x" + h;
      }

      if (why == null) {
         int[] alpha = new int[w * h];
         if (mirrored != null) {
            for (int t = 0; t < alpha.length; t++) {
               alpha[t] = mirrored[t] >>> 24;
            }
         } else {
            ByteBuffer px = BufferUtils.createByteBuffer(w * h * 4);
            GL11.glGetTexImage(3553, 0, 6408, 5121, px);
            byte[] rgba = new byte[w * h * 4];
            px.get(rgba);

            for (int t = 0; t < alpha.length; t++) {
               alpha[t] = rgba[t * 4 + 3] & 255;
            }
         }

         int[] cells;
         if (w == 256 && h == 256) {
            cells = alpha;
         } else {
            cells = new int[65536];

            for (int cz = 0; cz < 256; cz++) {
               int z0 = (int)((long)cz * h / 256L);
               int z1 = (int)(((long)(cz + 1) * h + 255L) / 256L) - 1;

               for (int cx = 0; cx < 256; cx++) {
                  int x0 = (int)((long)cx * w / 256L);
                  int x1 = (int)(((long)(cx + 1) * w + 255L) / 256L) - 1;
                  int max = 0;

                  for (int z = z0; z <= z1; z++) {
                     int row = z * w;

                     for (int x = x0; x <= x1; x++) {
                        int a = alpha[row + x];
                        if (a > max) {
                           max = a;
                        }
                     }
                  }

                  cells[cz * 256 + cx] = max;
               }
            }
         }

         cellAlpha = cells;
         maskUsable = true;
      }

      long took = System.nanoTime() - t0;
      AetherisClient.LOGGER
         .info(
            "[cloudcull] clouds texture {}x{}: {}{}, read in {} ms",
            w,
            h,
            why == null ? "culled mesh" : "full mesh (" + why + ")",
            why == null && cellAlpha != null ? String.format(" (alpha mask hash %08x)", Arrays.hashCode(cellAlpha)) : "",
            String.format(Locale.ROOT, "%.2f", took / 1000000.0)
         );
   }

   private static boolean vis(int gx, int gz) {
      if (gx >= 0 && gx < 64 && gz >= 0 && gz < 64) {
         return visible[gz * 64 + gx];
      } else {
         int tx = gx - 24 + buildCellX & 0xFF;
         int tz = gz - 24 + buildCellZ & 0xFF;
         return cellAlpha[tz * 256 + tx] > buildThreshold;
      }
   }

   private static void build(int cellX, int cellZ, int threshold) {
      long t0 = System.nanoTime();
      int[] cells = cellAlpha;
      buildCellX = cellX;
      buildCellZ = cellZ;
      buildThreshold = threshold;

      for (int gz = 0; gz < 64; gz++) {
         int tz = gz - 24 + cellZ & 0xFF;

         for (int gx = 0; gx < 64; gx++) {
            int tx = gx - 24 + cellX & 0xFF;
            visible[gz * 64 + gx] = cells[tz * 256 + tx] > threshold;
         }
      }

      used = 0;

      for (int group = 0; group < 4; group++) {
         first[group] = used / 5;
         int s = group - 2;
         if (s >= 0) {
            nearCount[s] = 0;
         }

         for (int ah = -3; ah <= 4; ah++) {
            for (int ai = -3; ai <= 4; ai++) {
               tileFirst[group][(ah + 3) * 8 + ai + 3] = used / 5;
               tile(group, ah, ai);
            }
         }

         tileFirst[group][64] = used / 5;
         if (s >= 0) {
            emitNear(s);
         }

         count[group] = used / 5 - first[group];
      }

      boolean arc = useArc();
      int floats = arc ? used * 2 : used;
      if (upload == null || upload.capacity() < floats * 4) {
         upload = BufferUtils.createByteBuffer(Math.max(floats, 10) * 4 * 2);
      }

      ByteBuffer bytes = upload;
      bytes.clear();
      FloatBuffer fb = bytes.asFloatBuffer();
      fb.put(verts, 0, used);
      if (arc) {
         CloudMeshes.putRotated(fb, verts, used);
      }

      bytes.limit(floats * 4);
      rotatedFirst = used / 5;
      if (arc) {
         byte[] data = new byte[floats * 4];
         bytes.duplicate().get(data);
         CompatRecorder.meshRelease(oldMesh);
         oldMesh = mesh;
         mesh = CompatRecorder.meshCreate(3, 7, data, floats / 5);
      } else {
         if (vbo < 0) {
            vbo = C_16155876.m_25207629();
         }

         C_16155876.m_87322491(C_16155876.f_85492075, vbo);
         C_16155876.m_95198299(C_16155876.f_85492075, bytes, 35044);
         C_16155876.m_87322491(C_16155876.f_85492075, 0);
      }

      meshCellX = cellX;
      meshCellZ = cellZ;
      meshThreshold = threshold;
      rebuilds++;
      if (rebuilds <= 3L) {
         AetherisClient.LOGGER
            .info(
               "[cloudcull] mesh #{} (radius {} tiles): {} quads (bottom {}, top {}, x sides {}, z sides {} with their whole faces; full mesh {}), built in {} us",
               rebuilds,
               RADIUS,
               used / 20,
               count[0] / 4,
               count[1] / 4,
               count[2] / 4,
               count[3] / 4,
               fullQuads(),
               (System.nanoTime() - t0) / 1000L
            );
      }
   }

   private static int fullQuads() {
      return 1408;
   }

   private static void vert(float x, float y, float z, float u, float v) {
      if (used + 5 > verts.length) {
         verts = Arrays.copyOf(verts, verts.length * 2);
      }

      if (VANILLA_POS) {
         int i = used / 5;
         if (i >= vertTileX.length) {
            vertTileX = Arrays.copyOf(vertTileX, vertTileX.length * 2);
            vertTileZ = Arrays.copyOf(vertTileZ, vertTileZ.length * 2);
         }

         vertTileX[i] = tileX;
         vertTileZ[i] = tileZ;
      }

      float[] a = verts;
      a[used] = x;
      a[used + 1] = y;
      a[used + 2] = z;
      a[used + 3] = u;
      a[used + 4] = v;
      used += 5;
   }

   private static float lo(int k) {
      return k == 0 ? 0.0F : k - 0.5F;
   }

   private static float hi(int k) {
      return k == 8 ? 8.0F : k + 0.5F;
   }

   private static boolean cell(int gx, int gz, int a, int b) {
      return fullTile || vis(gx + a, gz + b);
   }

   private static boolean any(int gx, int gz, int a0, int a1, int b0, int b1) {
      for (int b = b0 - 1; b < b1 + 1; b++) {
         for (int a = a0 - 1; a < a1 + 1; a++) {
            if (vis(gx + a, gz + b)) {
               return true;
            }
         }
      }

      return false;
   }

   private static void addNear(int s, int gx, int gz, int an, float fixedPos, float tex, float texB, float posB) {
      int i = nearCount[s]++;
      nGx[s][i] = gx;
      nGz[s][i] = gz;
      nAn[s][i] = an;
      nearFixed[s][i] = fixedPos;
      nTex[s][i] = tex;
      nTexB[s][i] = texB;
      nPosB[s][i] = posB;
      nearLo[s][i] = posB;
      float a = Math.max(fixedPos * fixedPos, (fixedPos - 1.0F) * (fixedPos - 1.0F));
      float b = Math.max(Math.max(posB * posB, (posB - 1.0F) * (posB - 1.0F)), Math.max((posB + 8.0F) * (posB + 8.0F), (posB + 7.0F) * (posB + 7.0F)));
      nReach[s][i] = a + b;
   }

   private static void emitNear(int s) {
      int n = nearCount[s];

      for (int i = 0; i < n; i++) {
         order[i] = i;
      }

      float[] reach = nReach[s];
      Arrays.sort(order, 0, n, (x, y) -> Float.compare(reach[x], reach[y]));
      float[] fixed = new float[n];
      float[] lo = new float[n];

      for (int pass = 0; pass < 2; pass++) {
         fullTile = pass == 1;
         int[] marks = pass == 0 ? cutEnd[s] : wholeStart[s];
         marks[0] = used / 5;

         for (int j = 0; j < n; j++) {
            int i = order[j];
            if (s == 0) {
               sideX(nGx[s][i], nGz[s][i], nAn[s][i], nearFixed[s][i], nTex[s][i], nTexB[s][i], nPosB[s][i]);
            } else {
               sideZ(nGx[s][i], nGz[s][i], nAn[s][i], nearFixed[s][i], nTex[s][i], nTexB[s][i], nPosB[s][i]);
            }

            marks[j + 1] = used / 5;
            fixed[j] = nearFixed[s][i];
            lo[j] = nearLo[s][i];
         }
      }

      float margin = maskNearest ? 0.02F : 0.52F;
      int q = 0;

      for (int j = 0; j < n; j++) {
         int i = order[j];
         runFirst[s][j] = q;
         int gx = nGx[s][i];
         int gz = nGz[s][i];
         int an = nAn[s][i];
         float posB = nPosB[s][i];
         int b = -1;

         while (b <= 8) {
            if (s == 0 ? !vis(gx + an, gz + b) : !vis(gx + b, gz + an)) {
               b++;
            } else {
               int b0 = b;

               while (b + 1 <= 8 && (s == 0 ? vis(gx + an, gz + b + 1) : vis(gx + b + 1, gz + an))) {
                  b++;
               }

               float from = Math.max(0.0F, b0 - margin);
               float to = Math.min(8.0F, b + 1 + margin);
               if (from < to) {
                  if (q >= runLo[s].length) {
                     runLo[s] = Arrays.copyOf(runLo[s], q * 2);
                     runHi[s] = Arrays.copyOf(runHi[s], q * 2);
                  }

                  runLo[s][q] = posB + from;
                  runHi[s][q] = posB + to;
                  q++;
               }

               b++;
            }
         }
      }

      runFirst[s][n] = q;
      System.arraycopy(fixed, 0, nearFixed[s], 0, n);
      System.arraycopy(lo, 0, nearLo[s], 0, n);
      fullTile = false;
   }

   private static void tile(int group, int ah, int ai) {
      float aj = ah * 8;
      float ak = ai * 8;
      float al = aj;
      float am = ak;
      tileX = aj;
      tileZ = ak;
      int gx = ah * 8 + 24;
      int gz = ai * 8 + 24;
      fullTile = ah < -RADIUS || ah > RADIUS - 1 || ai < -RADIUS || ai > RADIUS - 1;
      switch (group) {
         case 0:
         case 1:
            float y = group == 0 ? 0.0F : 3.9990234F;
            if (any(gx, gz, 0, 8, 0, 8)) {
               vert(aj + 0.0F, y, ak + 8.0F, (aj + 0.0F) * 0.00390625F, (ak + 8.0F) * 0.00390625F);
               vert(aj + 8.0F, y, ak + 8.0F, (aj + 8.0F) * 0.00390625F, (ak + 8.0F) * 0.00390625F);
               vert(aj + 8.0F, y, ak + 0.0F, (aj + 8.0F) * 0.00390625F, (ak + 0.0F) * 0.00390625F);
               vert(aj + 0.0F, y, ak + 0.0F, (aj + 0.0F) * 0.00390625F, (ak + 0.0F) * 0.00390625F);
            }
            break;
         case 2:
            if (ah > -1) {
               for (int an = 0; an < 8; an++) {
                  side(0, gx, gz, an, al + an + 0.0F, (aj + an + 0.5F) * 0.00390625F, ak, am);
               }
            }

            if (ah <= 1) {
               for (int an = 0; an < 8; an++) {
                  side(0, gx, gz, an, al + an + 1.0F - 9.765625E-4F, (aj + an + 0.5F) * 0.00390625F, ak, am);
               }
            }
            break;
         default:
            if (ai > -1) {
               for (int an = 0; an < 8; an++) {
                  side(1, gx, gz, an, am + an + 0.0F, (ak + an + 0.5F) * 0.00390625F, aj, al);
               }
            }

            if (ai <= 1) {
               for (int an = 0; an < 8; an++) {
                  side(1, gx, gz, an, am + an + 1.0F - 9.765625E-4F, (ak + an + 0.5F) * 0.00390625F, aj, al);
               }
            }
      }
   }

   private static void side(int s, int gx, int gz, int an, float fixedPos, float tex, float texB, float posB) {
      if (!fullTile) {
         addNear(s, gx, gz, an, fixedPos, tex, texB, posB);
      } else if (s == 0) {
         sideX(gx, gz, an, fixedPos, tex, texB, posB);
      } else {
         sideZ(gx, gz, an, fixedPos, tex, texB, posB);
      }
   }

   private static void sideX(int gx, int gz, int an, float x, float u, float ak, float am) {
      if (!fullTile || any(gx, gz, an, an + 1, 0, 8)) {
         int l = 0;

         while (l <= 8) {
            if (!cell(gx, gz, an, l - 1) && !cell(gx, gz, an, l)) {
               l++;
            } else {
               int start = l;

               while (l + 1 <= 8 && (cell(gx, gz, an, l) || cell(gx, gz, an, l + 1))) {
                  l++;
               }

               float z0 = lo(start);
               float z1 = hi(l);
               vert(x, 0.0F, am + z1, u, (ak + z1) * 0.00390625F);
               vert(x, 4.0F, am + z1, u, (ak + z1) * 0.00390625F);
               vert(x, 4.0F, am + z0, u, (ak + z0) * 0.00390625F);
               vert(x, 0.0F, am + z0, u, (ak + z0) * 0.00390625F);
               l++;
            }
         }
      }
   }

   private static void sideZ(int gx, int gz, int an, float z, float v, float aj, float al) {
      if (!fullTile || any(gx, gz, 0, 8, an, an + 1)) {
         int k = 0;

         while (k <= 8) {
            if (!cell(gx, gz, k - 1, an) && !cell(gx, gz, k, an)) {
               k++;
            } else {
               int start = k;

               while (k + 1 <= 8 && (cell(gx, gz, k, an) || cell(gx, gz, k + 1, an))) {
                  k++;
               }

               float x0 = lo(start);
               float x1 = hi(k);
               vert(al + x0, 4.0F, z, (aj + x0) * 0.00390625F, v);
               vert(al + x1, 4.0F, z, (aj + x1) * 0.00390625F, v);
               vert(al + x1, 0.0F, z, (aj + x1) * 0.00390625F, v);
               vert(al + x0, 0.0F, z, (aj + x0) * 0.00390625F, v);
               k++;
            }
         }
      }
   }
}
