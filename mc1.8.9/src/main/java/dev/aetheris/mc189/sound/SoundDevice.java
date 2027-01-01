package dev.aetheris.mc189.sound;

import java.util.concurrent.Semaphore;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public class SoundDevice {
   private final SoundSystemHost game;
   private final Supplier<String> output;
   private final BooleanSupplier follow;
   private final LongSupplier clock;
   private final Consumer<String> log;
   private final SoundWatch watch = new SoundWatch();
   private final Semaphore openAl = new Semaphore(1);
   private volatile boolean loading;
   private volatile boolean open;
   private volatile boolean move;
   private volatile boolean replace;
   private volatile boolean closing;
   private volatile boolean started;
   private Runnable old;
   private boolean loadNext;
   private boolean lost;
   private long lostAt;
   private int tries;
   private Thread thread;
   private boolean complained;

   public SoundDevice(SoundSystemHost game, Supplier<String> output, BooleanSupplier follow, LongSupplier clock, Consumer<String> log) {
      this.game = game;
      this.output = output;
      this.follow = follow;
      this.clock = clock;
      this.log = log;
   }

   public Runnable loader(Runnable work, BooleanSupplier opened) {
      this.loading = true;
      return () -> {
         Thread.currentThread().setPriority(5);
         this.openAl.acquireUninterruptibly();

         try {
            if (!this.game.loaded()) {
               work.run();
            }
         } finally {
            boolean device = false;

            try {
               device = opened.getAsBoolean();
            } finally {
               this.open = device;
               this.move = false;
               this.replace = false;
               this.started = true;
               this.loading = false;
               this.openAl.release();
               this.say(device);
               this.look();
            }
         }
      };
   }

   private synchronized void say(boolean device) {
      if (device && this.lost) {
         this.log
            .accept(
               "[sound] The sound is back after "
                  + (this.clock.getAsLong() - this.lostAt) / 1000L
                  + " s, "
                  + this.tries
                  + (this.tries == 1 ? " try" : " tries")
            );
         this.lost = false;
      } else if (!device && !this.lost && !this.closing) {
         this.lose("No sound: no sound device could be opened. The sound starts by itself when one can be");
      }
   }

   private synchronized void lose(String how) {
      this.lost = true;
      this.lostAt = this.clock.getAsLong();
      this.tries = 0;
      this.log.accept("[sound] " + how);
   }

   public void tick() {
      if (!this.closing && !this.loading && this.game.loaded()) {
         if (!this.open) {
            if (this.replace) {
               this.letGo(true, () -> {});
            }
         } else if (!this.game.connected()) {
            this.letGo(false, () -> this.lose("The sound device is gone. The sound comes back with the next one"));
         } else if (this.move) {
            this.letGo(true, () -> this.log.accept("[sound] Windows plays on another device now: the sound moves there"));
         }
      }
   }

   private void letGo(boolean loadAfter, Runnable say) {
      if (this.openAl.tryAcquire()) {
         say.run();
         this.move = false;
         this.replace = false;
         Runnable[] cleanup = new Runnable[]{() -> {}};

         try {
            this.game.unload(r -> cleanup[0] = r);
         } finally {
            synchronized (this) {
               this.old = cleanup[0];
               this.loadNext = loadAfter;
            }

            this.look();
         }
      }
   }

   synchronized void look() {
      if (!this.closing) {
         if (this.thread == null) {
            this.thread = new Thread(this::run, "Aetheris sound device");
            this.thread.setDaemon(true);
            this.thread.setPriority(1);
            this.thread.start();
         }

         this.notifyAll();
      }
   }

   public synchronized void close() {
      this.closing = true;
      this.notifyAll();
   }

   private void run() {
      while (!this.closing) {
         try {
            this.step();
         } catch (LinkageError | RuntimeException var6) {
            this.complain("Looking after the sound device failed", var6);
         }

         synchronized (this) {
            if (this.old == null && !this.started && !this.closing) {
               try {
                  this.wait(5000L);
               } catch (InterruptedException var4) {
                  return;
               }
            }
         }
      }
   }

   private void complain(String what, Throwable t) {
      if (!this.complained) {
         this.complained = true;
         this.log.accept("[sound] " + what + ": " + t);
      }
   }

   void step() {
      this.shutDownOld();
      if (this.started) {
         this.started = false;
         this.watch.opened();
      }

      if (!this.closing && !this.loading) {
         String device;
         try {
            device = this.output.get();
         } catch (LinkageError | RuntimeException var11) {
            this.complain("Windows does not name its sound device", var11);
            return;
         }

         if (this.game.loaded() && this.open) {
            boolean moved = this.watch.moved(device) && this.follow.getAsBoolean();
            this.move = moved && !this.started && !this.loading;
         } else if (!this.replace && this.game.wanted() && this.watch.mayTry(this.clock.getAsLong(), device) && this.openAl.tryAcquire()) {
            boolean opens;
            try {
               if (this.loading) {
                  return;
               }

               synchronized (this) {
                  this.tries++;
               }

               opens = this.game.opens();
            } catch (LinkageError | RuntimeException var12) {
               this.complain("A sound device could not be tried", var12);
               return;
            } finally {
               this.openAl.release();
            }

            if (opens && !this.closing) {
               if (this.game.loaded()) {
                  this.replace = true;
               } else {
                  this.game.load();
               }
            }
         }
      }
   }

   private void shutDownOld() {
      Runnable cleanup;
      boolean load;
      synchronized (this) {
         cleanup = this.old;
         load = this.loadNext;
         this.old = null;
         this.loadNext = false;
      }

      if (cleanup != null) {
         try {
            cleanup.run();
         } catch (LinkageError | RuntimeException var9) {
            this.complain("The old sound system did not shut down cleanly", var9);
         } finally {
            this.openAl.release();
         }

         if (load && !this.closing) {
            this.game.load();
         }
      }
   }
}
