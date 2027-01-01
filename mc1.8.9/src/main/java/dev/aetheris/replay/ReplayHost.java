package dev.aetheris.replay;

import java.io.File;
import java.io.IOException;

public abstract class ReplayHost {
   private static volatile ReplayHost host;

   public static void set(ReplayHost h) {
      host = h;
   }

   public static ReplayHost get() {
      ReplayHost h = host;
      if (h == null) {
         throw new IllegalStateException("no client has set up recordings");
      } else {
         return h;
      }
   }

   public abstract File gameDir();

   public abstract String minecraft();

   public abstract int protocol();

   public abstract void tick(RecIn var1, RecBuf var2) throws IOException;

   public abstract ReplayHost.Moving moving();

   public abstract void info(String var1);

   public abstract void warn(String var1, Throwable var2);

   public interface Moving {
      void packet(byte[] var1, long var2);

      byte[] at(long var1);
   }
}
