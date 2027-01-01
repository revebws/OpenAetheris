package dev.aetheris.arc.api;

public interface ArcRawInput {
   String FACTORY_CLASS = "dev.aetheris.arc.ArcRawInputFactory";
   int NO_DEVICE = 1;
   int NO_HOLD = 2;
   int REG_OURS = 1;
   int REG_OTHER = 2;
   int REG_NONE = 0;
   int MOVE_ABSOLUTE = 1;
   int MAX_REPAIRS = 3;

   void look(int var1);

   int look();

   void systemScale(boolean var1);

   long take();

   long packets();

   long absolutePackets();

   long refusedPackets();

   int repairs();

   long injectedPackets();

   boolean running();

   int registration();

   int inject(int var1, int var2, int var3);

   int cursor();

   boolean settle(int var1);

   String describe();

   void stop();

   static int dx(long packed) {
      return (int)packed;
   }

   static int dy(long packed) {
      return (int)(packed - (int)packed >> 32);
   }

   static long pack(int dx, int dy) {
      return dx + ((long)dy << 32);
   }
}
