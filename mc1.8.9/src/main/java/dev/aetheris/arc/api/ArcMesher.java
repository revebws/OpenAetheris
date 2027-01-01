package dev.aetheris.arc.api;

import java.nio.ByteBuffer;

public interface ArcMesher {
   String FACTORY_CLASS = "dev.aetheris.arc.ArcMesherFactory";
   int VERSION = 4;
   int MAGIC = 827149889;
   int B_OPAQUE_CUBE = 1;
   int B_TRANSLUCENT = 2;
   int B_FULL_CUBE = 4;
   int B_NEIGHBOR_LIGHT = 8;
   int B_SLAB = 16;
   int B_SNOW = 32;
   int B_FULL_BLOCK = 64;
   int B_TILE_ENTITY = 128;
   int B_SOLID = 256;
   int B_BLOCKS_MOVEMENT = 512;
   int B_ICE = 1024;
   int B_LAVA = 2048;
   int B_HALF_SLAB = 4096;
   int B_STAIRS = 8192;
   int B_FENCE = 16384;
   int B_FENCE_GATE = 32768;
   int B_PANE = 65536;
   int B_PANE_GLASS = 131072;
   int B_BARRIER = 262144;
   int B_WALL = 524288;
   int B_MAT_OPAQUE = 1048576;
   int B_GOURD = 2097152;
   int B_AIR = 4194304;
   int B_DIODE = 8388608;
   int B_DIODE_POWERED = 16777216;
   int B_COMPARATOR = 33554432;
   int B_TRIPWIRE = 67108864;
   int B_TRIPWIRE_HOOK = 134217728;
   int BLOCK_WORDS = 11;
   int STATE_WORDS = 7;
   int CULL_DEFAULT = 0;
   int CULL_GLASS = 1;
   int CULL_LEAVES = 2;
   int CULL_HALF_SLAB = 3;
   int CULL_ALWAYS = 4;
   int CULL_WALL = 5;
   int CULL_PANE = 6;
   int CULL_FARMLAND = 7;
   int CULL_DIODE = 8;
   int V_NONE = 0;
   int V_STAIRS = 1;
   int V_FENCE = 2;
   int V_WALL = 3;
   int V_PANE = 4;
   int V_GATE = 5;
   int V_DOOR = 6;
   int V_VINE = 7;
   int V_DOUBLE_PLANT = 8;
   int V_STEM = 9;
   int V_REPEATER = 10;
   int V_TRIPWIRE = 11;
   int STATE_JAVA = -1;
   int STATE_INVALID = -3;
   int STATE_FLUID = -4;
   int M_AO = 1;
   int SX = 20;
   int SY = 21;
   int SZ = 20;
   int CELLS = 8400;
   int BLOCKS = 4096;
   int LAYERS = 4;
   int IO_ORIGIN = 0;
   int IO_FLAGS = 12;
   int IO_TINTS_N = 16;
   int IO_TAKEN = 20;
   int IO_QUADS = 24;
   int IO_VISITS_N = 40;
   int IO_LAYERS = 44;
   int IO_VIS_MODE = 48;
   int IO_VIS_MASK = 56;
   int IO_STAGING = 64;
   int IO_STAGING_LEN = 96;
   int IO_IDS = 112;
   int IO_LIGHT = 16912;
   int IO_SPANS = 25312;
   int IO_TINT_REQ = 58080;
   int IO_TINT_COLOR = 90848;
   int IO_VISITS = 107232;
   int IO_BYTES = 123616;
   int TINT_FLUID = -2;
   int F_AO = 1;
   int F_ALTERNATIVES = 2;
   int F_NO_SKY = 4;
   int F_LOOP = 8;
   int F_MISSING_SHIFT = 8;
   int VIS_MASK = 0;
   int VIS_ALL = 1;
   int VIS_NONE = 2;

   int version();

   int load(int[] var1, int var2);

   ArcMesher.Context context();

   long threadCycles();

   long tsc();

   public interface Context extends AutoCloseable {
      ByteBuffer io();

      int plan(int var1);

      int emit();

      ByteBuffer staging(int var1);

      @Override
      void close();
   }
}
