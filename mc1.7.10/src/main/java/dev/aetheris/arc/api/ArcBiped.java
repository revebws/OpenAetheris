package dev.aetheris.arc.api;

public interface ArcBiped {
   String FACTORY_CLASS = "dev.aetheris.arc.ArcBipedFactory";
   int VERSION = 1;
   int BIPED = 0;
   int PLAYER = 1;
   int STAND = 2;
   int H_KIND = 0;
   int H_FLAGS = 1;
   int H_SCALE = 2;
   int H_COLOUR = 4;
   int H_OVERLAY = 5;
   int H_LIGHT = 6;
   int H_IFLAGS = 7;
   int HEADER = 16;
   int F_CHILD = 1;
   int F_SNEAK = 2;
   int P_MODEL = 0;
   int P_ANGLE = 1;
   int P_POINT = 4;
   int P_OFFSET = 7;
   int PART = 10;
   int MAX_SLOTS = 12;
   int BLOCK_INTS = 136;
   int RECORD_INTS = 16;
   int ROTATION = 9;
   int DOUBLES = 120;

   int version();

   void bind(int[] var1, double[] var2, int[] var3);

   int build();
}
