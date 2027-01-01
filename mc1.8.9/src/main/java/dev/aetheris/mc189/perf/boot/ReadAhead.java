package dev.aetheris.mc189.perf.boot;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToLongFunction;

final class ReadAhead<K, V> {
   private static final long PATIENCE_MS = 2000L;
   private final Map<K, ReadAhead.Entry<K, V>> entries = new HashMap<>();
   private final ArrayDeque<ReadAhead.Entry<K, V>> queue = new ArrayDeque<>();
   private final List<Thread> threads = new ArrayList<>();
   private long held;
   private boolean closed;
   private int loaded;
   private int failed;
   private int given;
   private int own;
   private int waits;
   private long waited;
   private final String name;
   private final int workers;
   private final long patienceMs;
   private final long maxBytes;
   private final ReadAhead.Loader<K, V> loader;
   private final ToLongFunction<V> size;

   ReadAhead(String name, int workers, long maxBytes, ReadAhead.Loader<K, V> loader, ToLongFunction<V> size) {
      this(name, workers, maxBytes, 2000L, loader, size);
   }

   ReadAhead(String name, int workers, long maxBytes, long patienceMs, ReadAhead.Loader<K, V> loader, ToLongFunction<V> size) {
      this.name = name;
      this.workers = workers;
      this.maxBytes = maxBytes;
      this.patienceMs = patienceMs;
      this.loader = loader;
      this.size = size;
   }

   synchronized void add(Collection<K> keys) {
      if (!this.closed) {
         for (K k : keys) {
            ReadAhead.Entry<K, V> e = new ReadAhead.Entry<>(k);
            if (this.entries.putIfAbsent(k, e) == null) {
               this.queue.add(e);
            }
         }

         this.threads.removeIf(t -> !t.isAlive());

         while (!this.queue.isEmpty() && this.threads.size() < this.workers) {
            Thread t = new Thread(this::work, this.name + " " + this.threads.size());
            t.setDaemon(true);
            this.threads.add(t);
            t.start();
         }

         this.notifyAll();
      }
   }

   synchronized V take(K key) {
      ReadAhead.Entry<K, V> e = this.entries.get(key);
      if (e != null && e.state != ReadAhead.State.TAKEN) {
         if (e.state == ReadAhead.State.LOADING) {
            long t0 = System.nanoTime();
            boolean interrupted = false;

            long left;
            while (e.state == ReadAhead.State.LOADING && !this.closed && (left = this.patienceMs - (System.nanoTime() - t0) / 1000000L) > 0L) {
               try {
                  this.wait(left);
               } catch (InterruptedException var9) {
                  interrupted = true;
               }
            }

            if (interrupted) {
               Thread.currentThread().interrupt();
            }

            this.waits++;
            this.waited = this.waited + (System.nanoTime() - t0);
         }

         V v = e.value;
         this.held = this.held - e.bytes;
         e.state = ReadAhead.State.TAKEN;
         e.value = null;
         e.bytes = 0L;
         if (v == null) {
            this.own++;
         } else {
            this.given++;
         }

         this.notifyAll();
         return v;
      } else {
         this.own++;
         return null;
      }
   }

   synchronized void close() {
      this.closed = true;
      this.entries.clear();
      this.queue.clear();
      this.notifyAll();
   }

   synchronized long waitedNanos() {
      return this.waited;
   }

   private void work() {
      ReadAhead.Entry<K, V> e;
      while ((e = this.next()) != null) {
         V v = null;

         try {
            v = this.loader.load(e.key);
         } catch (Throwable var7) {
         } finally {
            this.finish(e, v);
         }
      }
   }

   private synchronized ReadAhead.Entry<K, V> next() {
      while (!this.closed) {
         ReadAhead.Entry<K, V> e = this.queue.peek();
         if (e == null) {
            this.threads.remove(Thread.currentThread());
            return null;
         }

         if (e.state != ReadAhead.State.WAITING) {
            this.queue.poll();
         } else {
            if (this.held < this.maxBytes) {
               this.queue.poll();
               e.state = ReadAhead.State.LOADING;
               return e;
            }

            try {
               this.wait();
            } catch (InterruptedException var3) {
               return null;
            }
         }
      }

      return null;
   }

   private synchronized void finish(ReadAhead.Entry<K, V> e, V v) {
      if (v == null) {
         this.failed++;
      } else {
         this.loaded++;
      }

      if (!this.closed && e.state == ReadAhead.State.LOADING) {
         e.value = v;
         e.bytes = v == null ? 0L : this.size.applyAsLong(v);
         this.held = this.held + e.bytes;
         e.state = ReadAhead.State.DONE;
      }

      this.notifyAll();
   }

   @Override
   public synchronized String toString() {
      return String.format(
         Locale.ROOT,
         "%d read ahead by up to %d threads (%d not readable), %d used, %d read by the client thread; it waited %d times, %.1f ms",
         this.loaded,
         this.workers,
         this.failed,
         this.given,
         this.own,
         this.waits,
         this.waited / 1000000.0
      );
   }

   private static final class Entry<K, V> {
      final K key;
      ReadAhead.State state = ReadAhead.State.WAITING;
      V value;
      long bytes;

      Entry(K key) {
         this.key = key;
      }
   }

   interface Loader<K, V> {
      V load(K var1) throws Exception;
   }

   private static enum State {
      WAITING,
      LOADING,
      DONE,
      TAKEN;
   }
}
