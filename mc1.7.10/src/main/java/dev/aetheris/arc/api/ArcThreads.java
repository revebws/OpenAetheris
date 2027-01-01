package dev.aetheris.arc.api;

public interface ArcThreads {
   String FACTORY_CLASS = "dev.aetheris.arc.ArcThreadsFactory";
   int JIT = 1;
   int GC = 2;
   int LOWEST = -2;
   int BELOW_NORMAL = -1;
   int NORMAL = 0;
   int HIGHEST = 2;

   int priority(int var1, int var2, boolean var3);

   String describe();
}
