package dev.aetheris.mc1710.perf.vis;

import java.util.Arrays;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_93187338;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class SectionVisibility {
   public static final int SEED_RADIUS = 6;
   public static final long ALL = 68719476735L;
   public static boolean abOff;
   private static final boolean LOG = Boolean.getBoolean("aetheris.diag.viscull");
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final int[] DX = new int[]{0, 0, 0, 0, -1, 1};
   private static final int[] DY = new int[]{-1, 1, 0, 0, 0, 0};
   private static final int[] DZ = new int[]{0, 0, -1, 1, 0, 0};
   private static int epoch;
   private static int walkedEpoch = -1;
   private static long walkedSeed;
   private static boolean walkedOff;
   private static C_68333747[] walkedChunks;
   private static C_68333747[] grid = new C_68333747[0];
   private static int[] entered = new int[0];
   private static int[] dirs = new int[0];
   private static boolean[] reached = new boolean[0];
   private static boolean[] queued = new boolean[0];
   private static int[] queue = new int[0];
   private static C_93187338 culler;
   private static long walks;
   private static long lastReport;
   private static final long[] OPAQUE = new long[64];
   private static final long[] SEEN = new long[64];
   private static final int[] FILL = new int[4096];

   private SectionVisibility() {
   }

   public static void changed() {
      epoch++;
   }

   public static long connectivity(C_64041439 world, int ox, int oy, int oz) {
      if (oy >= 0 && oy <= 255 && world.m_09893682(ox, oy, oz)) {
         C_14917579 chunk = world.m_27928573(ox >> 4, oz >> 4);
         C_56057114[] sections = chunk.m_38475086();
         C_56057114 section = sections == null ? null : sections[oy >> 4];
         if (section != null && !section.m_34742482()) {
            int opaque = 0;

            for (int i = 0; i < 4096; i++) {
               C_81592558 block = section.m_73544726(i & 15, i >> 8, i >> 4 & 15);
               if (block.m_80741346()) {
                  OPAQUE[i >> 6] = OPAQUE[i >> 6] | 1L << i;
                  opaque++;
               } else {
                  OPAQUE[i >> 6] = OPAQUE[i >> 6] & ~(1L << i);
               }
            }

            if (opaque == 0) {
               return 68719476735L;
            } else if (opaque == 4096) {
               return 0L;
            } else {
               System.arraycopy(OPAQUE, 0, SEEN, 0, 64);
               long conn = 0L;

               for (int start = 0; start < 4096; start++) {
                  if ((SEEN[start >> 6] & 1L << start) == 0L) {
                     SEEN[start >> 6] = SEEN[start >> 6] | 1L << start;
                     FILL[0] = start;
                     int head = 0;
                     int tail = 1;
                     int faces = 0;

                     while (head < tail) {
                        int ix = FILL[head++];
                        int x = ix & 15;
                        int y = ix >> 8;
                        int z = ix >> 4 & 15;
                        if (y == 0) {
                           faces |= 1;
                        }

                        if (y == 15) {
                           faces |= 2;
                        }

                        if (z == 0) {
                           faces |= 4;
                        }

                        if (z == 15) {
                           faces |= 8;
                        }

                        if (x == 0) {
                           faces |= 16;
                        }

                        if (x == 15) {
                           faces |= 32;
                        }

                        if (x > 0) {
                           tail = visit(ix - 1, tail);
                        }

                        if (x < 15) {
                           tail = visit(ix + 1, tail);
                        }

                        if (z > 0) {
                           tail = visit(ix - 16, tail);
                        }

                        if (z < 15) {
                           tail = visit(ix + 16, tail);
                        }

                        if (y > 0) {
                           tail = visit(ix - 256, tail);
                        }

                        if (y < 15) {
                           tail = visit(ix + 256, tail);
                        }
                     }

                     for (int a = 0; a < 6; a++) {
                        if ((faces & 1 << a) != 0) {
                           for (int b = 0; b < 6; b++) {
                              if ((faces & 1 << b) != 0) {
                                 conn |= 1L << a * 6 + b;
                              }
                           }
                        }
                     }

                     if (conn == 68719476735L) {
                        break;
                     }
                  }
               }

               return conn;
            }
         } else {
            return 68719476735L;
         }
      } else {
         return 68719476735L;
      }
   }

   private static int visit(int i, int tail) {
      long bit = 1L << i;
      if ((SEEN[i >> 6] & bit) == 0L) {
         SEEN[i >> 6] = SEEN[i >> 6] | bit;
         FILL[tail++] = i;
      }

      return tail;
   }

   public static void update(C_68333747[] chunks, int countX, int countY, int countZ, double camX, double camY, double camZ, C_93187338 frustum) {
      if (frustum != null) {
         culler = frustum;
      }

      if (chunks != null && countX > 0 && countY > 0 && countZ > 0) {
         int x0 = floorDiv16(camX - 6.0);
         int x1 = floorDiv16(camX + 6.0);
         int y0 = floorDiv16(camY - 6.0);
         int y1 = floorDiv16(camY + 6.0);
         int z0 = floorDiv16(camZ - 6.0);
         int z1 = floorDiv16(camZ + 6.0);
         long seed = (long)(x0 & 1048575) << 40 | (long)(z0 & 1048575) << 20 | (y0 & 16383) << 3 | (x1 != x0 ? 4 : 0) | (y1 != y0 ? 2 : 0) | (z1 != z0 ? 1 : 0);
         if (epoch != walkedEpoch || seed != walkedSeed || chunks != walkedChunks || abOff != walkedOff) {
            walkedEpoch = epoch;
            walkedSeed = seed;
            walkedChunks = chunks;
            walkedOff = abOff;
            walk(chunks, countX, countY, countZ, x0, x1, y0, y1, z0, z1);
         }
      }
   }

   private static int floorDiv16(double v) {
      return (int)Math.floor(v) >> 4;
   }

   private static void walk(C_68333747[] chunks, int countX, int countY, int countZ, int x0, int x1, int y0, int y1, int z0, int z1) {
      int n = countX * countY * countZ;
      if (grid.length != n) {
         grid = new C_68333747[n];
         entered = new int[n];
         dirs = new int[n];
         reached = new boolean[n];
         queued = new boolean[n];
         queue = new int[n];
      } else {
         Arrays.fill(grid, null);
         Arrays.fill(reached, false);
         Arrays.fill(queued, false);
      }

      int minX = Integer.MAX_VALUE;
      int minZ = Integer.MAX_VALUE;

      for (C_68333747 chunk : chunks) {
         minX = Math.min(minX, chunk.f_15776200 >> 4);
         minZ = Math.min(minZ, chunk.f_10751561 >> 4);
      }

      for (C_68333747 chunk : chunks) {
         int i = index(chunk.f_15776200 >> 4, chunk.f_87776890 >> 4, chunk.f_10751561 >> 4, minX, minZ, countX, countY, countZ);
         if (i >= 0) {
            grid[i] = chunk;
         }
      }

      int head = 0;
      int tail = 0;
      if (!abOff) {
         for (int sx = x0; sx <= x1; sx++) {
            for (int sy = y0; sy <= y1; sy++) {
               for (int sz = z0; sz <= z1; sz++) {
                  int i = index(sx, sy, sz, minX, minZ, countX, countY, countZ);
                  if (i >= 0 && grid[i] != null && !queued[i]) {
                     reached[i] = true;
                     entered[i] = -1;
                     dirs[i] = 0;
                     queued[i] = true;
                     queue[tail++ % n] = i;
                  }
               }
            }
         }
      }

      boolean all = abOff || tail == 0;

      while (head != tail) {
         int i = queue[head++ % n];
         queued[i] = false;
         C_68333747 chunkx = grid[i];
         long conn = connectivityOf(chunkx);
         int in = entered[i];
         int d = dirs[i];
         int sx = chunkx.f_15776200 >> 4;
         int sy = chunkx.f_87776890 >> 4;
         int szx = chunkx.f_10751561 >> 4;

         for (int f = 0; f < 6; f++) {
            if ((d & 1 << (f ^ 1)) == 0 && (in == -1 || connects(conn, in, f))) {
               int j = index(sx + DX[f], sy + DY[f], szx + DZ[f], minX, minZ, countX, countY, countZ);
               if (j >= 0 && grid[j] != null) {
                  int nIn = 1 << (f ^ 1);
                  int nDirs = d | 1 << f;
                  if (!reached[j]) {
                     reached[j] = true;
                     entered[j] = nIn;
                     dirs[j] = nDirs;
                  } else {
                     if (entered[j] == -1) {
                        continue;
                     }

                     int e = entered[j] | nIn;
                     int k = dirs[j] & nDirs;
                     if (e == entered[j] && k == dirs[j]) {
                        continue;
                     }

                     entered[j] = e;
                     dirs[j] = k;
                  }

                  if (!queued[j]) {
                     queued[j] = true;
                     queue[tail++ % n] = j;
                  }
               }
            }
         }
      }

      int hidden = 0;

      for (C_68333747 chunkx : chunks) {
         int i = index(chunkx.f_15776200 >> 4, chunkx.f_87776890 >> 4, chunkx.f_10751561 >> 4, minX, minZ, countX, countY, countZ);
         boolean r = all || i < 0 || grid[i] != chunkx || reached[i];
         VisChunk vis = (VisChunk)chunkx;
         boolean was = vis.aetheris$reached();
         vis.aetheris$setReached(r);
         if (!r) {
            chunkx.f_09460685 = false;
            hidden++;
         } else if (!was && culler != null) {
            chunkx.m_57353452(culler);
         }
      }

      walks++;
      long now = System.nanoTime();
      if (LOG && now - lastReport > 10000000000L) {
         lastReport = now;
         LOGGER.info("[viscull] {} walks, {} of {} sections not reached by the last", walks, hidden, n);
      }
   }

   private static boolean connects(long conn, int in, int out) {
      for (int e = 0; e < 6; e++) {
         if ((in & 1 << e) != 0 && (conn & 1L << e * 6 + out) != 0L) {
            return true;
         }
      }

      return false;
   }

   private static long connectivityOf(C_68333747 chunk) {
      return ((VisChunk)chunk).aetheris$connectivity();
   }

   private static int index(int sx, int sy, int sz, int minX, int minZ, int countX, int countY, int countZ) {
      int gx = sx - minX;
      int gz = sz - minZ;
      return gx >= 0 && gx < countX && gz >= 0 && gz < countZ && sy >= 0 && sy < countY ? (gz * countY + sy) * countX + gx : -1;
   }
}
