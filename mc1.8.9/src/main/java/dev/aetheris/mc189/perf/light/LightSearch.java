package dev.aetheris.mc189.perf.light;

import java.util.Arrays;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66617355;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_92766678;

public final class LightSearch {
   public static final int FALSE = 0;
   public static final int TRUE = 1;
   public static final int VANILLA = -1;
   private static final int REACH = 17;
   private static final int LIST = 32768;
   private static final int SIDE = 5;
   private static final int EDGE = 29999936;
   private static final byte[] DARK = new byte[2048];
   private static final int START = 133152;
   private static final int[] OFF_X = new int[]{0, 0, 0, 0, -1, 1};
   private static final int[] OFF_Y = new int[]{-1, 1, 0, 0, 0, 0};
   private static final int[] OFF_Z = new int[]{0, 0, -1, 1, 0, 0};
   private static final int POSITION = 262143;
   private final int[] list = new int[32768];
   private final C_14917579[] chunks = new C_14917579[25];
   private final C_56057114[][] storage = new C_56057114[25][];
   private final int[][] heights = new int[25][];
   private final int[] stamps = new int[400];
   private final byte[][] lights = new byte[400][];
   private final char[][] states = new char[400][];
   private int stamp;
   private C_81592558[] blocks = new C_81592558[4096];
   private final long[] marked = new long[2];
   private final C_81592558 air = C_53524147.f_11276734;
   private boolean busy;
   private C_64041439 world;
   private C_92766678 type;
   private boolean sky;
   private boolean noSky;
   private boolean eachWrite;
   private int chunkX;
   private int chunkZ;
   private int sectionX;
   private int sectionY;
   private int sectionZ;
   private boolean around;
   private int west;
   private int east;
   private int down;
   private int up;
   private int north;
   private int south;
   int fault;
   int visited;
   int written;
   int made;
   long madeNs;

   public int check(C_64041439 world, C_92766678 type, C_32594356 pos, boolean eachWrite) {
      return this.check(world, type, pos, eachWrite, false);
   }

   public boolean hasWork(C_64041439 world, C_92766678 type, C_32594356 pos) {
      this.visited = 0;
      return this.check(world, type, pos, false, true) == 1 && this.visited > 0;
   }

   private int check(C_64041439 world, C_92766678 type, C_32594356 pos, boolean eachWrite, boolean look) {
      int x = pos.m_32364273();
      int y = pos.m_62825721();
      int z = pos.m_23514936();
      if (!this.busy && x >= -29999936 && x <= 29999936 && z >= -29999936 && z <= 29999936 && world.m_59003592() != C_61837504.f_04417246) {
         if (y + 17 >= 0 && y - 17 < 256) {
            C_14917579 middle = null;

            for (int cx = x - 17 >> 4; cx <= x + 17 >> 4; cx++) {
               for (int cz = z - 17 >> 4; cz <= z + 17 >> 4; cz++) {
                  C_14917579 c = world.m_27928573(cx, cz);
                  if (c.getClass() != C_14917579.class) {
                     return c.m_44951106() ? 0 : -1;
                  }

                  if (cx == x >> 4 && cz == z >> 4) {
                     middle = c;
                  }
               }
            }

            this.visited = this.written = this.made = 0;
            this.madeNs = 0L;
            if (this.right(world, type, middle, x, y, z)) {
               return 1;
            } else if (look) {
               this.visited = 1;
               return 1;
            } else {
               this.prepare(world, x, z);
               this.busy = true;

               byte var16;
               try {
                  this.world = world;
                  this.type = type;
                  this.sky = type == C_92766678.f_02629467;
                  this.noSky = world.f_00524883.m_24546655();
                  this.eachWrite = eachWrite;
                  if (++this.stamp == 0) {
                     Arrays.fill(this.stamps, 0);
                     this.stamp = 1;
                  }

                  this.search(x, y, z);
                  var16 = 1;
               } finally {
                  this.world = null;
                  this.release();
                  this.busy = false;
               }

               return var16;
            }
         } else {
            return 0;
         }
      } else {
         return -1;
      }
   }

   private void prepare(C_64041439 world, int x, int z) {
      this.chunkX = (x >> 4) - 2;
      this.chunkZ = (z >> 4) - 2;

      for (int cx = x - 17 >> 4; cx <= x + 17 >> 4; cx++) {
         for (int cz = z - 17 >> 4; cz <= z + 17 >> 4; cz++) {
            this.hold((cx - this.chunkX) * 5 + cz - this.chunkZ, world.m_27928573(cx, cz));
         }
      }
   }

   private boolean right(C_64041439 world, C_92766678 type, C_14917579 c, int x, int y, int z) {
      boolean sky = type == C_92766678.f_02629467;
      boolean dark = sky && world.f_00524883.m_24546655();
      int is = stored(c, type, sky, dark, x, y, z);
      if (sky && y >= c.m_26512460()[(z & 15) << 4 | x & 15]) {
         return is == 15;
      } else {
         C_56057114 e = (y & -256) != 0 ? null : c.m_38475086()[y >> 4];
         C_81592558 b = e == null ? this.air : this.block(e.m_62107772()[(y & 15) << 8 | (z & 15) << 4 | x & 15]);
         int own = b.m_27425159();
         int swallows = b.m_76486297();
         if (swallows >= 15 && own > 0 || swallows < 1) {
            swallows = 1;
         }

         if (swallows >= 15) {
            return is == 0;
         } else {
            int best = sky ? 0 : own;
            if (best >= 14) {
               return is == best;
            } else {
               int around = Math.max(stored(c, type, sky, dark, x, y - 1, z), stored(c, type, sky, dark, x, y + 1, z));
               around = Math.max(around, stored(beside(world, c, x, z, x, z - 1), type, sky, dark, x, y, z - 1));
               around = Math.max(around, stored(beside(world, c, x, z, x, z + 1), type, sky, dark, x, y, z + 1));
               around = Math.max(around, stored(beside(world, c, x, z, x - 1, z), type, sky, dark, x - 1, y, z));
               around = Math.max(around, stored(beside(world, c, x, z, x + 1, z), type, sky, dark, x + 1, y, z));
               return is == Math.max(best, around - swallows);
            }
         }
      }
   }

   private static C_14917579 beside(C_64041439 world, C_14917579 c, int x, int z, int nx, int nz) {
      return nx >> 4 == x >> 4 && nz >> 4 == z >> 4 ? c : world.m_27928573(nx >> 4, nz >> 4);
   }

   private static int stored(C_14917579 c, C_92766678 type, boolean sky, boolean dark, int x, int y, int z) {
      if (y < 0) {
         y = 0;
      } else if (y > 255) {
         return type.f_69975077;
      }

      C_56057114 e = c.m_38475086()[y >> 4];
      if (e != null) {
         return dark ? 0 : nibble((sky ? e.m_00079949() : e.m_43392600()).m_83649283(), (y & 15) << 8 | (z & 15) << 4 | x & 15);
      } else {
         return sky && y >= c.m_26512460()[(z & 15) << 4 | x & 15] ? type.f_69975077 : 0;
      }
   }

   private static int nibble(byte[] data, int i) {
      return data[i >> 1] >> ((i & 1) << 2) & 15;
   }

   private C_81592558 block(int id) {
      C_81592558 b = id < this.blocks.length ? this.blocks[id] : null;
      return b != null ? b : this.meet(id);
   }

   private void hold(int c, C_14917579 chunk) {
      this.chunks[c] = chunk;
      this.storage[c] = chunk.m_38475086();
      this.heights[c] = chunk.m_26512460();
   }

   private void release() {
      Arrays.fill(this.chunks, null);
      Arrays.fill(this.storage, null);
      Arrays.fill(this.heights, null);
   }

   private void search(int x, int y, int z) {
      int is = this.light(x, y, z);
      int should = this.wanted(x, y, z);
      if (should != is) {
         this.sectionX = x >> 4;
         this.sectionY = y >> 4;
         this.sectionZ = z >> 4;
         this.marked[0] = this.marked[1] = 0L;
         int n = 1;
         this.list[0] = 133152;
         if (should < is && this.fault != 1) {
            this.list[0] = 133152 | is << 18;
            n = this.takeAway(x, y, z);
         }

         this.spread(x, y, z, this.fault == 3 ? Math.max(1, n - 1) : n);
         this.tell();
      }
   }

   private int takeAway(int x, int y, int z) {
      int[] list = this.list;
      int n = 1;

      for (int i = 0; i < n; i++) {
         int e = list[i];
         int dx = (e & 63) - 32;
         int dy = (e >> 6 & 63) - 32;
         int dz = (e >> 12 & 63) - 32;
         int light = e >> 18 & 15;
         this.visited++;
         if (this.light(x + dx, y + dy, z + dz) == light) {
            this.write(x + dx, y + dy, z + dz, 0);
            if (light > 0 && Math.abs(dx) + Math.abs(dy) + Math.abs(dz) < 17) {
               n = this.takeAwayAround(x, y, z, dx, dy, dz, light, n);
            }
         }
      }

      return n;
   }

   private int takeAwayAround(int x, int y, int z, int dx, int dy, int dz, int light, int n) {
      for (int f = 0; f < 6; f++) {
         int ax = dx + OFF_X[f];
         int ay = dy + OFF_Y[f];
         int az = dz + OFF_Z[f];
         int next = light - Math.max(1, this.block(x + ax, y + ay, z + az).m_76486297());
         if (this.light(x + ax, y + ay, z + az) == next && n < 32768) {
            this.list[n++] = ax + 32 | ay + 32 << 6 | az + 32 << 12 | next << 18;
         }
      }

      return n;
   }

   private void spread(int x, int y, int z, int n) {
      for (int i = 0; i < n; i++) {
         n = this.spreadFrom(x, y, z, this.list[i], n);
      }
   }

   private int spreadFrom(int x, int y, int z, int e, int n) {
      int dx = (e & 63) - 32;
      int dy = (e >> 6 & 63) - 32;
      int dz = (e >> 12 & 63) - 32;
      int px = x + dx;
      int py = y + dy;
      int pz = z + dz;
      this.visited++;
      this.around = false;
      int is = this.light(px, py, pz);
      int should = this.wanted(px, py, pz);
      if (should == is) {
         return n;
      } else {
         this.write(px, py, pz, should);
         if (should >= is && Math.abs(dx) + Math.abs(dy) + Math.abs(dz) < 17 && n < 32762) {
            if (!this.around) {
               this.lookAround(px, py, pz);
            } else if (py == 0) {
               this.down = this.light(px, -1, pz);
            }

            int[] list = this.list;
            if (this.west < should) {
               list[n++] = e - 1 & 262143;
            }

            if (this.east < should) {
               list[n++] = e + 1 & 262143;
            }

            if (this.down < should) {
               list[n++] = e - 64 & 262143;
            }

            if (this.up < should) {
               list[n++] = e + 64 & 262143;
            }

            if (this.north < should) {
               list[n++] = e - 4096 & 262143;
            }

            if (this.south < should) {
               list[n++] = e + 4096 & 262143;
            }

            return n;
         } else {
            return n;
         }
      }
   }

   private int wanted(int x, int y, int z) {
      if (this.sky && y >= this.heights[((x >> 4) - this.chunkX) * 5 + (z >> 4) - this.chunkZ][(z & 15) << 4 | x & 15]) {
         return 15;
      } else {
         C_81592558 b = this.block(x, y, z);
         int own = b.m_27425159();
         int swallows = b.m_76486297();
         if (swallows >= 15 && own > 0 || swallows < 1) {
            swallows = 1;
         }

         if (swallows >= 15) {
            return 0;
         } else {
            int best = this.sky ? 0 : own;
            if (best >= 14) {
               return best;
            } else {
               this.lookAround(x, y, z);
               int brightest = Math.max(Math.max(this.down, this.up), Math.max(Math.max(this.north, this.south), Math.max(this.west, this.east)));
               return Math.max(best, brightest - swallows);
            }
         }
      }
   }

   private void lookAround(int x, int y, int z) {
      this.around = true;
      if ((x + 1 & 15) > 1 && (y + 1 & 15) > 1 && (z + 1 & 15) > 1 && (y & -256) == 0) {
         int s = ((x >> 4) - this.chunkX) * 5 + (z >> 4) - this.chunkZ << 4 | y >> 4;
         byte[] data = this.stamps[s] == this.stamp ? this.lights[s] : null;
         if (data != null) {
            int i = (y & 15) << 8 | (z & 15) << 4 | x & 15;
            this.west = nibble(data, i - 1);
            this.east = nibble(data, i + 1);
            this.down = nibble(data, i - 256);
            this.up = nibble(data, i + 256);
            this.north = nibble(data, i - 16);
            this.south = nibble(data, i + 16);
            return;
         }
      }

      this.west = this.light(x - 1, y, z);
      this.east = this.light(x + 1, y, z);
      this.down = this.light(x, y - 1, z);
      this.up = this.light(x, y + 1, z);
      this.north = this.light(x, y, z - 1);
      this.south = this.light(x, y, z + 1);
   }

   private int light(int x, int y, int z) {
      if (y < 0) {
         y = 0;
      } else if (y > 255) {
         return this.type.f_69975077;
      }

      int c = ((x >> 4) - this.chunkX) * 5 + (z >> 4) - this.chunkZ;
      int s = c << 4 | y >> 4;
      if (this.stamps[s] != this.stamp) {
         this.load(c, s, x >> 4, y >> 4, z >> 4);
      }

      byte[] data = this.lights[s];
      return data == null ? this.lightWithoutSection(c, x, y, z) : nibble(data, (y & 15) << 8 | (z & 15) << 4 | x & 15);
   }

   private int lightWithoutSection(int c, int x, int y, int z) {
      if (this.heights[c] == null) {
         return this.world.m_15475075(this.type, new C_32594356(x, y, z));
      } else {
         return this.sky && y >= this.heights[c][(z & 15) << 4 | x & 15] ? this.type.f_69975077 : 0;
      }
   }

   private C_81592558 block(int x, int y, int z) {
      if ((y & -256) != 0) {
         return this.air;
      } else {
         int c = ((x >> 4) - this.chunkX) * 5 + (z >> 4) - this.chunkZ;
         int s = c << 4 | y >> 4;
         if (this.stamps[s] != this.stamp) {
            this.load(c, s, x >> 4, y >> 4, z >> 4);
         }

         char[] data = this.states[s];
         if (data == null) {
            return this.heights[c] == null ? this.world.m_77852500(new C_32594356(x, y, z)).m_41958956() : this.air;
         } else {
            return this.block(data[(y & 15) << 8 | (z & 15) << 4 | x & 15]);
         }
      }
   }

   private C_81592558 meet(int id) {
      C_15815210 state = C_81592558.f_04547090.m_06589052(id);
      C_81592558 b = state != null ? state.m_41958956() : this.air;
      if (id >= this.blocks.length) {
         this.blocks = Arrays.copyOf(this.blocks, Math.max(id + 1, this.blocks.length * 2));
      }

      this.blocks[id] = b;
      return b;
   }

   private void load(int c, int s, int cx, int sy, int cz) {
      if (this.chunks[c] == null) {
         C_14917579 chunk = this.world.m_27928573(cx, cz);
         this.chunks[c] = chunk;
         if (chunk.getClass() == C_14917579.class) {
            this.hold(c, chunk);
         }
      }

      C_56057114 e = this.storage[c] == null ? null : this.storage[c][sy];
      if (e == null) {
         this.lights[s] = null;
         this.states[s] = null;
      } else {
         this.lights[s] = !this.sky ? e.m_43392600().m_83649283() : (this.noSky ? DARK : e.m_00079949().m_83649283());
         this.states[s] = e.m_62107772();
      }

      this.stamps[s] = this.stamp;
   }

   private void write(int x, int y, int z, int value) {
      if ((y & -256) == 0) {
         this.written++;
         int c = ((x >> 4) - this.chunkX) * 5 + (z >> 4) - this.chunkZ;
         C_56057114 e = this.storage[c][y >> 4];
         if (e == null) {
            long t0 = System.nanoTime();
            this.world.m_35880932(this.type, new C_32594356(x, y, z), value);
            this.madeNs = this.madeNs + (System.nanoTime() - t0);
            this.made++;

            for (int s = c << 4; s < c + 1 << 4; s++) {
               this.stamps[s] = this.stamp - 1;
            }

            this.around = false;
         } else {
            this.chunks[c].m_97440002();
            if (!this.sky || !this.noSky) {
               C_66617355 light = this.sky ? e.m_00079949() : e.m_43392600();
               light.m_85091411((y & 15) << 8 | (z & 15) << 4 | x & 15, value);
            }

            if (this.eachWrite) {
               this.world.m_00384111(new C_32594356(x, y, z));
            } else {
               this.mark(x, y, z);
            }
         }
      }
   }

   private void mark(int x, int y, int z) {
      int x0 = (x - 1 >> 4) - this.sectionX + 2;
      int x1 = (x + 1 >> 4) - this.sectionX + 2;
      int y0 = (y - 1 >> 4) - this.sectionY + 2;
      int y1 = (y + 1 >> 4) - this.sectionY + 2;
      int z0 = (z - 1 >> 4) - this.sectionZ + 2;
      int z1 = (z + 1 >> 4) - this.sectionZ + 2;

      for (int sx = x0; sx <= x1; sx++) {
         for (int sy = y0; sy <= y1; sy++) {
            for (int sz = z0; sz <= z1; sz++) {
               int at = (sx * 5 + sy) * 5 + sz;
               this.marked[at >> 6] = this.marked[at >> 6] | 1L << at;
            }
         }
      }
   }

   private void tell() {
      if (!this.eachWrite) {
         for (int w = 0; w < 2; w++) {
            for (long bits = this.fault == 2 ? this.marked[w] & this.marked[w] - 1L : this.marked[w]; bits != 0L; bits &= bits - 1L) {
               int at = (w << 6) + Long.numberOfTrailingZeros(bits);
               this.world
                  .m_00384111(
                     new C_32594356((at / 25 - 2 + this.sectionX << 4) + 8, (at / 5 % 5 - 2 + this.sectionY << 4) + 8, (at % 5 - 2 + this.sectionZ << 4) + 8)
                  );
            }
         }
      }
   }
}
