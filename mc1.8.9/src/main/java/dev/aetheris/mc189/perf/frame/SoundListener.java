package dev.aetheris.mc189.perf.frame;

import paulscode.sound.SoundSystem;

public final class SoundListener {
   private static final Object LOCK = new Object();
   private static final Object APPLY = new Object();
   private static SoundSystem system;
   private static final float[] VALUES = new float[9];
   private static boolean pending;
   private static Thread thread;

   private SoundListener() {
   }

   public static void position(SoundSystem s, float x, float y, float z) {
      synchronized (LOCK) {
         system = s;
         VALUES[0] = x;
         VALUES[1] = y;
         VALUES[2] = z;
      }
   }

   public static void orientation(SoundSystem s, float lookX, float lookY, float lookZ, float upX, float upY, float upZ) {
      synchronized (LOCK) {
         system = s;
         VALUES[3] = lookX;
         VALUES[4] = lookY;
         VALUES[5] = lookZ;
         VALUES[6] = upX;
         VALUES[7] = upY;
         VALUES[8] = upZ;
         pending = true;
         if (thread == null) {
            thread = new Thread(SoundListener::run, "Aetheris sound listener");
            thread.setDaemon(true);
            thread.start();
         }

         LOCK.notify();
      }
   }

   public static void discard() {
      synchronized (APPLY) {
         synchronized (LOCK) {
            pending = false;
            system = null;
         }
      }
   }

   private static void run() {
      float[] v = new float[9];

      while (true) {
         synchronized (LOCK) {
            while (!pending) {
               try {
                  LOCK.wait();
               } catch (InterruptedException var6) {
                  return;
               }
            }
         }

         synchronized (APPLY) {
            SoundSystem s;
            synchronized (LOCK) {
               if (!pending) {
                  continue;
               }

               pending = false;
               s = system;
               System.arraycopy(VALUES, 0, v, 0, 9);
            }

            if (s != null) {
               try {
                  s.setListenerPosition(v[0], v[1], v[2]);
                  s.setListenerOrientation(v[3], v[4], v[5], v[6], v[7], v[8]);
               } catch (RuntimeException var7) {
               }
            }
         }
      }
   }
}
