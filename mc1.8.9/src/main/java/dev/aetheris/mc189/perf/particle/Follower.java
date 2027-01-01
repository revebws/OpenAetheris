package dev.aetheris.mc189.perf.particle;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;

final class Follower {
   private static final VarHandle READY;
   private static final int SPINS = 50000;
   private final String name;
   private final Consumer<Object> each;
   private final Runnable last;
   private Thread thread;
   private Object[] row = new Object[0];
   private int ready;
   private int length;
   private boolean open;
   private boolean pending;
   private int seq;
   private volatile int requested;
   private volatile int done;
   private Throwable error;
   private long waited;

   Follower(String name, Consumer<Object> each, Runnable last) {
      this.name = name;
      this.each = each;
      this.last = last;
   }

   void begin(int most) {
      this.settle();
      if (this.row.length < most) {
         this.row = new Object[Math.max(most, this.row.length * 2)];
      }

      this.length = 0;
      this.ready = 0;
      this.error = null;
      this.open = this.pending = true;
      if (this.thread == null) {
         this.thread = new Thread(this::work, this.name);
         this.thread.setDaemon(true);
         this.thread.start();
      }

      this.requested = ++this.seq;
      LockSupport.unpark(this.thread);
   }

   boolean add(Object o) {
      if (this.open && this.length != this.row.length) {
         this.row[this.length++] = o;
         READY.setRelease((Follower)this, (int)(this.length << 1));
         return true;
      } else {
         return false;
      }
   }

   void end() {
      if (this.open) {
         this.open = false;
         READY.setRelease((Follower)this, (int)(this.length << 1 | 1));
      }
   }

   Throwable settle() {
      if (!this.pending) {
         return null;
      } else {
         this.end();
         this.pending = false;
         if (this.done != this.seq) {
            long t0 = System.nanoTime();

            for (int spins = 0; this.done != this.seq; spins++) {
               if (spins < 20000) {
                  Thread.onSpinWait();
               } else {
                  Thread.yield();
               }
            }

            this.waited = this.waited + (System.nanoTime() - t0);
         }

         Arrays.fill(this.row, 0, this.length, null);
         return this.error;
      }
   }

   long waited() {
      long n = this.waited;
      this.waited = 0L;
      return n;
   }

   private void work() {
      int handled = 0;

      while (true) {
         int want = this.requested;
         if (this.requested == handled) {
            LockSupport.park(this);
         } else {
            try {
               this.follow();
            } catch (Throwable var4) {
               this.error = var4;
            }

            handled = want;
            this.done = want;
         }
      }
   }

   private void follow() {
      Object[] row = this.row;
      int spins = 0;
      int at = 0;

      while (true) {
         int r = (int)READY.getAcquire((Follower)this);
         if (at < r >>> 1) {
            spins = 0;

            while (true) {
               this.each.accept(row[at++]);
               if (at >= r >>> 1) {
                  break;
               }
            }
         } else {
            if ((r & 1) != 0) {
               this.last.run();
               return;
            }

            if (++spins < 50000) {
               Thread.onSpinWait();
            } else {
               LockSupport.parkNanos(this, 50000L);
            }
         }
      }
   }

   static {
      try {
         READY = MethodHandles.lookup().findVarHandle(Follower.class, "ready", int.class);
      } catch (ReflectiveOperationException var1) {
         throw new ExceptionInInitializerError(var1);
      }
   }
}
