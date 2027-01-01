package dev.aetheris.stats;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class StatsBook {
   private static final int AT_ONCE = 12;
   private static final int KEPT = 1024;
   private static final long FRESH_MS = 900000L;
   private static final long SLOW_MS = 700L;
   private static final long LONGEST_MS = 8000L;
   private static final long LIMITED_MS = 30000L;
   private static final long LONGEST_BLOCK_MS = 120000L;
   private static final long AGAIN_MS = 10000L;
   private final StatsBook.Web web;
   private final LinkedHashMap<UUID, StatsBook.Entry> known = new LinkedHashMap<UUID, StatsBook.Entry>(64, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(java.util.Map.Entry<UUID, StatsBook.Entry> eldest) {
         return this.size() > 1024;
      }
   };
   private final ArrayDeque<UUID> waiting = new ArrayDeque<>();
   private final HashMap<UUID, StatsBook.Lookup> running = new HashMap<>();
   private final EnumMap<StatsBook.Source, StatsBook.Health> health = new EnumMap<>(StatsBook.Source.class);
   private StatsBook.Source best = StatsBook.Source.BORDIC;
   private String key = "";
   private boolean open;
   private boolean keyRefused;
   private int round;
   private int changes;

   public StatsBook(StatsBook.Web web) {
      this.web = web;

      for (StatsBook.Source s : StatsBook.Source.values()) {
         this.health.put(s, new StatsBook.Health());
      }
   }

   public void sources(String key, boolean open) {
      if (!key.equals(this.key) || open != this.open) {
         this.key = key;
         this.open = open;
         this.keyRefused = false;
         this.health.get(StatsBook.Source.HYPIXEL).blockedUntil = 0L;
         this.known.values().removeIf(e -> e.stats == null);
      }
   }

   public boolean keyRefused() {
      return this.keyRefused;
   }

   public PlayerStats of(UUID id) {
      StatsBook.Entry e = this.known.get(id);
      return e == null ? null : e.stats;
   }

   public boolean busy(UUID id) {
      return this.running.containsKey(id) || this.waiting.contains(id);
   }

   public int changes() {
      return this.changes;
   }

   public void nextRound() {
      this.round++;
      this.waiting.clear();
   }

   public void want(UUID id, long now) {
      StatsBook.Entry e = this.known.get(id);
      if (e != null) {
         boolean again = e.stats != null ? e.round != this.round && now - e.at > 900000L : now - e.at > 10000L << Math.min(e.failures - 1, 5);
         if (!again) {
            return;
         }
      }

      if (!this.busy(id)) {
         this.waiting.add(id);
      }
   }

   public void tick(long now) {
      Iterator<StatsBook.Lookup> all = this.running.values().iterator();

      while (all.hasNext()) {
         StatsBook.Lookup l = all.next();
         if (!this.step(l, now)) {
            all.remove();
         }
      }

      while (this.running.size() < 12 && !this.waiting.isEmpty()) {
         StatsBook.Lookup l = new StatsBook.Lookup(this.waiting.peek(), now);
         if (!this.ask(l, now)) {
            break;
         }

         this.waiting.remove();
         this.running.put(l.id, l);
      }
   }

   public void stop() {
      this.waiting.clear();

      for (StatsBook.Lookup l : this.running.values()) {
         cancel(l);
      }

      this.running.clear();
   }

   private boolean step(StatsBook.Lookup l, long now) {
      List<StatsBook.Source> done = new ArrayList<>(2);

      for (Map.Entry<StatsBook.Source, CompletableFuture<StatsBook.Reply>> e : l.open.entrySet()) {
         if (e.getValue().isDone()) {
            done.add(e.getKey());
         }
      }

      for (StatsBook.Source s : done) {
         StatsBook.Reply r;
         try {
            r = l.open.remove(s).join();
         } catch (RuntimeException var9) {
            r = StatsBook.Reply.NONE;
         }

         PlayerStats stats = this.took(s, r == null ? StatsBook.Reply.NONE : r, now);
         if (stats != null) {
            this.over(l, stats, now);
            return false;
         }
      }

      if (now - l.begun > 8000L) {
         for (StatsBook.Source s : l.open.keySet()) {
            this.failed(s, now);
         }

         this.over(l, null, now);
         return false;
      } else if ((l.open.isEmpty() || now - l.last > 700L) && !this.ask(l, now) && l.open.isEmpty()) {
         this.over(l, null, now);
         return false;
      } else {
         return true;
      }
   }

   private PlayerStats took(StatsBook.Source s, StatsBook.Reply r, long now) {
      StatsBook.Health h = this.health.get(s);
      if (r.status == 429) {
         block(h, now, Math.max(30000L, r.pause));
      } else if (s != StatsBook.Source.HYPIXEL || r.status != 401 && r.status != 403) {
         if (r.status == 200 && r.stats != null) {
            h.failures = 0;
            if (r.pause > 0L) {
               block(h, now, r.pause);
            }

            if (s != StatsBook.Source.HYPIXEL) {
               this.best = s;
            }

            return r.stats;
         }

         if (r.status != 200 && r.status != 404) {
            this.failed(s, now);
         }
      } else {
         this.keyRefused = true;
      }

      return null;
   }

   private void failed(StatsBook.Source s, long now) {
      StatsBook.Health h = this.health.get(s);
      if (now >= h.blockedUntil) {
         block(h, now, 2000L << Math.min(h.failures, 5));
         h.failures++;
      }
   }

   private static void block(StatsBook.Health h, long now, long ms) {
      h.blockedUntil = Math.max(h.blockedUntil, now + Math.min(ms, 120000L));
   }

   private boolean ask(StatsBook.Lookup l, long now) {
      StatsBook.Source next = null;

      for (StatsBook.Source s : StatsBook.Source.values()) {
         if ((l.asked & 1 << s.ordinal()) == 0
            && now >= this.health.get(s).blockedUntil
            && (s == StatsBook.Source.HYPIXEL ? !this.key.isEmpty() && !this.keyRefused : this.open)
            && (next == null || next != StatsBook.Source.HYPIXEL && s == this.best)) {
            next = s;
         }
      }

      if (next == null) {
         return false;
      } else {
         l.asked = l.asked | 1 << next.ordinal();
         l.last = now;
         l.open.put(next, this.web.ask(next, l.id, next == StatsBook.Source.HYPIXEL ? this.key : null));
         return true;
      }
   }

   private void over(StatsBook.Lookup l, PlayerStats stats, long now) {
      cancel(l);
      StatsBook.Entry e = this.known.computeIfAbsent(l.id, id -> new StatsBook.Entry());
      e.at = now;
      e.round = this.round;
      if (stats != null) {
         e.stats = stats;
         e.failures = 0;
         this.changes++;
      } else if (e.stats == null) {
         e.failures++;
      }
   }

   private static void cancel(StatsBook.Lookup l) {
      for (CompletableFuture<StatsBook.Reply> f : l.open.values()) {
         f.cancel(true);
      }

      l.open.clear();
   }

   private static final class Entry {
      PlayerStats stats;
      long at;
      int failures;
      int round;
   }

   private static final class Health {
      long blockedUntil;
      int failures;
   }

   private static final class Lookup {
      final UUID id;
      final long begun;
      final Map<StatsBook.Source, CompletableFuture<StatsBook.Reply>> open = new EnumMap<>(StatsBook.Source.class);
      int asked;
      long last;

      Lookup(UUID id, long now) {
         this.id = id;
         this.begun = now;
      }
   }

   public record Reply(int status, PlayerStats stats, long pause) {
      public static final StatsBook.Reply NONE = new StatsBook.Reply(0, null, 0L);
   }

   public static enum Source {
      HYPIXEL,
      BORDIC,
      ABYSS;
   }

   public interface Web {
      CompletableFuture<StatsBook.Reply> ask(StatsBook.Source var1, UUID var2, String var3);
   }
}
