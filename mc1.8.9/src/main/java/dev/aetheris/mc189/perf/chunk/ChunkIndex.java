package dev.aetheris.mc189.perf.chunk;

import java.util.concurrent.atomic.AtomicReferenceArray;

public final class ChunkIndex<T> {
   private final AtomicReferenceArray<ChunkIndex.Entry<T>> slots = new AtomicReferenceArray<>(1024);

   private static int slot(long key) {
      int x = (int)key;
      int z = (int)(key >>> 32);
      return x & 31 | (z & 31) << 5;
   }

   public ChunkIndex.Entry<T> find(long key) {
      ChunkIndex.Entry<T> entry = this.slots.get(slot(key));
      return entry != null && entry.key == key ? entry : null;
   }

   public void publish(long key, T value) {
      this.slots.set(slot(key), new ChunkIndex.Entry<>(key, value));
   }

   public void invalidate(long key) {
      int slot = slot(key);
      ChunkIndex.Entry<T> entry = this.slots.get(slot);
      if (entry != null && entry.key == key) {
         this.slots.compareAndSet(slot, entry, null);
      }
   }

   public record Entry<T>(long key, T value) {
   }
}
