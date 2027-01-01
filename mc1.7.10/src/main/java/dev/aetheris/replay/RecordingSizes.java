package dev.aetheris.replay;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class RecordingSizes {
   private final Executor worker;
   private final AtomicReference<List<Recording>> wanted = new AtomicReference<>();
   private final AtomicBoolean running = new AtomicBoolean();
   private volatile Map<File, Long> sizes = Map.of();
   private volatile long packs = -1L;

   public RecordingSizes(Executor worker) {
      this.worker = worker;
   }

   public void count(List<Recording> list) {
      this.wanted.set(List.copyOf(list));
      this.start();
   }

   private void start() {
      if (this.running.compareAndSet(false, true)) {
         this.worker.execute(this::run);
      }
   }

   private void run() {
      try {
         for (List<Recording> list = this.wanted.getAndSet(null); list != null; list = this.wanted.getAndSet(null)) {
            Map<File, Long> counted = new HashMap<>();

            for (Recording r : list) {
               counted.put(r.dir, r.size());
            }

            long p = RecordingStore.packBytes(list);
            this.sizes = counted;
            this.packs = p;
         }
      } finally {
         this.running.set(false);
      }

      if (this.wanted.get() != null) {
         this.start();
      }
   }

   public long of(Recording r) {
      return this.sizes.getOrDefault(r.dir, -1L);
   }

   public boolean counted() {
      return this.packs >= 0L;
   }

   public long starred(List<Recording> list) {
      return this.sum(list, true);
   }

   public long used(List<Recording> list) {
      return this.sum(list, false) + Math.max(0L, this.packs);
   }

   private long sum(List<Recording> list, boolean starred) {
      long n = 0L;

      for (Recording r : list) {
         if (r.starred == starred) {
            n += Math.max(0L, this.of(r));
         }
      }

      return n;
   }
}
