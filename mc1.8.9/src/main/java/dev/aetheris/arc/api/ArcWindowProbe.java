package dev.aetheris.arc.api;

public interface ArcWindowProbe {
   String FACTORY_CLASS = "dev.aetheris.arc.ArcProbeFactory";
   int COVER_HALF = 1;
   int PRESENTED = 1;
   int SKIPPED = 2;
   int REATTACHED = 4;
   int RESIZED = 8;
   int OP_BORDERLESS = 1;
   int OP_CLIENT_SIZE = 2;
   int OP_MOVE = 3;
   int OP_MINIMISE = 4;
   int OP_RESTORE = 5;
   int OP_FOCUS_AWAY = 6;
   int OP_FOCUS_BACK = 7;
   int OP_CLICK = 8;
   int OP_MOUSE_MOVE = 9;
   int OP_KEY = 10;
   int OP_HIT_TEST = 11;
   int OP_FOREGROUND = 12;
   int OP_CURSOR_CLIP = 13;
   int OP_CHILD_SHOW = 14;
   int E_NOT_FOREGROUND = -20;
   int STAT_FRAMES = 0;
   int STAT_PRESENTS = 1;
   int STAT_SKIPPED = 2;
   int STAT_PRESENT_NS = 3;
   int STAT_FRAME_NS = 4;
   int STAT_WAIT_NS = 5;
   int STAT_REATTACHES = 6;
   int STAT_CHILD_RESIZES = 7;
   int STAT_BUFFER_RESIZES = 8;
   int STAT_RECREATIONS = 9;
   int STAT_CHILD_W = 10;
   int STAT_CHILD_H = 11;
   int STAT_PARENT_W = 12;
   int STAT_PARENT_H = 13;
   int STAT_DPI = 14;
   int STAT_DPI_AWARENESS = 15;
   int STAT_PARENT_STYLE = 16;
   int STAT_PARENT_EXSTYLE = 17;
   int STAT_BORDERLESS = 18;
   int STAT_FOCUS_PARENT = 19;
   int STAT_CHILD_FOCUS = 20;
   int STAT_MAX_PRESENT_NS = 21;
   int STAT_MAX_FRAME_NS = 22;
   int STAT_CHILD_HWND = 23;
   int STAT_PARENT_HWND = 24;
   int STAT_LOST = 25;
   int STAT_COUNT = 26;

   ArcRenderer renderer();

   int present(long var1);

   int windowOp(int var1, int var2, int var3);

   boolean capture(String var1);

   long[] stats();

   void resetMax();

   String describe();

   void close();
}
