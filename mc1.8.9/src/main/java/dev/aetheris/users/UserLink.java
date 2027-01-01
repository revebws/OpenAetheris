package dev.aetheris.users;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public final class UserLink {
   public static final String ADDRESS = "wss://aetheris.aurorq3.com/api/users";
   static final int MOST = 256;
   static final long LOOK = 4000L;
   static final long PING = 40000L;
   static final long SILENT = 100000L;
   static final long STAY = 60000L;
   static final long KEEP = 60000L;
   private static final long[] AGAIN = new long[]{5000L, 15000L, 60000L, 180000L, 300000L};
   static final long REFUSED = 1800000L;
   static final long FULL = 300000L;
   private final UserLink.Opener opener;
   private final Supplier<CompletableFuture<PlayerCard>> cards;
   private final Consumer<String> log;
   private final Executor work;
   private final LongSupplier clock;
   private final AtomicBoolean queued = new AtomicBoolean();
   private volatile UserLink.Wish wish;
   private volatile boolean off;
   private volatile Set<UUID> players = Set.of();
   private volatile int state;
   private volatile boolean busy;
   private UserLink.Line line;
   private PlayerCard card;
   private UUID account;
   private boolean shown;
   private boolean welcome;
   private boolean told;
   private int[] asked;
   private long wanted;
   private long next;
   private long looked;
   private long pinged;
   private long heardAt;
   private long since;
   private long lost;
   private int failures;

   public UserLink(String address, String agent, Supplier<CompletableFuture<PlayerCard>> cards, Consumer<String> log) {
      this(heard -> TextLine.open(address, agent, 100000, heard), cards, log, worker(), () -> System.nanoTime() / 1000000L);
   }

   UserLink(UserLink.Opener opener, Supplier<CompletableFuture<PlayerCard>> cards, Consumer<String> log, Executor work, LongSupplier clock) {
      this.opener = opener;
      this.cards = cards;
      this.log = log;
      this.work = work;
      this.clock = clock;
   }

   private static Executor worker() {
      ThreadPoolExecutor e = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
         Thread t = new Thread(r, "Aetheris logos");
         t.setDaemon(true);
         t.setPriority(1);
         return t;
      });
      e.allowCoreThreadTimeOut(true);
      return e;
   }

   public void play(UUID account, boolean shown, Collection<UUID> around) {
      this.off = false;
      this.wish = new UserLink.Wish(account, shown, letters(around));
      this.queue();
   }

   public void rest(boolean off) {
      this.off = off;
      this.wish = null;
      if (this.busy) {
         this.queue();
      }
   }

   public boolean has(UUID player) {
      return this.players.contains(player);
   }

   public int state() {
      return this.state;
   }

   private void queue() {
      if (this.queued.compareAndSet(false, true)) {
         this.work.execute(() -> {
            this.queued.set(false);
            this.step(this.clock.getAsLong());
         });
      }
   }

   static int[] letters(Collection<UUID> players) {
      int[] all = new int[Math.min(players.size(), 256)];
      int n = 0;

      for (UUID id : players) {
         if (n == all.length) {
            break;
         }

         if (id != null && id.version() == 4) {
            all[n++] = (int)(id.getMostSignificantBits() >>> 44);
         }
      }

      Arrays.sort(all, 0, n);
      int kept = 0;

      for (int i = 0; i < n; i++) {
         if (i == 0 || all[i] != all[i - 1]) {
            all[kept++] = all[i];
         }
      }

      return Arrays.copyOf(all, kept);
   }

   static boolean covers(int[] sorted, int[] some) {
      int i = 0;

      for (int v : some) {
         while (i < sorted.length && sorted[i] < v) {
            i++;
         }

         if (i == sorted.length || sorted[i] != v) {
            return false;
         }
      }

      return true;
   }

   private void step(long now) {
      UserLink.Wish w = this.wish;
      if (w != null) {
         this.wanted = now;
      }

      if (this.line != null && (w == null ? this.off || now - this.wanted >= 60000L : !w.account.equals(this.account) || w.shown != this.shown)) {
         this.end();
         this.know(Set.of());
      }

      if (this.line == null) {
         if (!this.players.isEmpty() && (w == null || now - this.lost >= 60000L)) {
            this.know(Set.of());
         }

         if (w != null && now >= this.next) {
            this.connect(w, now);
         }
      } else if (now - this.heardAt >= 100000L) {
         UserLink.Line old = this.line;
         old.close();
         this.over(old, 1006);
      } else {
         this.talk(w, now);
      }

      this.busy = this.line != null || !this.players.isEmpty();
   }

   private void connect(UserLink.Wish w, long now) {
      this.account = w.account;
      this.shown = w.shown;
      this.welcome = false;
      this.asked = null;

      try {
         long wall = System.currentTimeMillis();
         if (this.card == null || !this.card.account.equals(this.account) || this.card.until - wall < 3600000L) {
            this.card = null;
            CompletableFuture<PlayerCard> f = this.cards.get();
            this.card = f == null ? null : f.get(30L, TimeUnit.SECONDS);
         }

         if (this.card == null || !this.card.account.equals(this.account)) {
            this.fail("this account has no card from Mojang", 1800000L);
            return;
         }

         this.line = this.opener.open(new UserLink.Heard() {
            @Override
            public void text(UserLink.Line from, String text) {
               UserLink.this.work.execute(() -> UserLink.this.message(from, text));
            }

            @Override
            public void over(UserLink.Line from, int code) {
               UserLink.this.work.execute(() -> UserLink.this.over(from, code));
            }
         });
         this.since = this.heardAt = this.pinged = this.clock.getAsLong();
      } catch (InterruptedException var7) {
         Thread.currentThread().interrupt();
      } catch (Exception var8) {
         Throwable why = (Throwable)(var8.getCause() != null && var8 instanceof ExecutionException ? var8.getCause() : var8);
         this.fail(why.getClass().getSimpleName() + (why instanceof IOException && why.getMessage() != null ? ": " + why.getMessage() : ""), 0L);
      }
   }

   private void talk(UserLink.Wish w, long now) {
      try {
         if (now - this.pinged >= 40000L) {
            this.pinged = now;
            this.line.send("ping");
         }

         if (this.welcome && w != null && (this.asked == null || !covers(this.asked, w.near) && now - this.looked >= 4000L)) {
            this.looked = now;
            this.asked = w.near;
            StringBuilder s = new StringBuilder("{\"type\":\"near\",\"near\":\"");

            for (int v : this.asked) {
               for (int shift = 16; shift >= 0; shift -= 4) {
                  s.append(Character.forDigit(v >> shift & 15, 16));
               }
            }

            this.line.send(s.append("\"}").toString());
         }
      } catch (IOException var10) {
         UserLink.Line old = this.line;
         old.close();
         this.over(old, 1006);
      }
   }

   private void message(UserLink.Line from, String text) {
      if (from == this.line) {
         long now = this.clock.getAsLong();
         this.heardAt = now;
         if (!text.equals("pong")) {
            try {
               JsonObject o = new JsonParser().parse(text).getAsJsonObject();
               String type = o.get("type").getAsString();
               if (type.equals("hello")) {
                  this.line.send(this.card.hello(o.get("nonce").getAsString(), this.shown));
               } else if (type.equals("welcome")) {
                  this.welcome = true;
                  if (!this.told) {
                     this.log.accept("connected");
                  }

                  this.told = true;
                  this.talk(this.wish, now);
               } else if (type.equals("players")) {
                  Set<UUID> now2 = new HashSet<>();

                  for (JsonElement e : o.getAsJsonArray("players")) {
                     now2.add(id(e.getAsString()));
                  }

                  this.know(Set.copyOf(now2));
                  this.busy = true;
               }
            } catch (GeneralSecurityException | RuntimeException | IOException var10) {
               UserLink.Line old = this.line;
               old.close();
               this.over(old, 1002);
            }
         }
      }
   }

   static UUID id(String plain) {
      if (plain.length() != 32) {
         throw new IllegalArgumentException("not an ID");
      } else {
         return new UUID(Long.parseUnsignedLong(plain, 0, 16, 16), Long.parseUnsignedLong(plain, 16, 32, 16));
      }
   }

   private void over(UserLink.Line from, int code) {
      if (from == this.line) {
         this.line = null;
         long now = this.clock.getAsLong();
         this.lost = now;
         if (this.welcome && now - this.since >= 60000L) {
            this.failures = 0;
         }

         this.fail("closed with " + code, code == 4001 ? 1800000L : (code != 4002 && code != 4003 ? 0L : 300000L));
      }
   }

   private void end() {
      UserLink.Line old = this.line;
      this.line = null;
      old.close();
   }

   private void fail(String why, long wait) {
      long ms = wait > 0L ? wait : AGAIN[Math.min(this.failures, AGAIN.length - 1)];
      this.failures++;
      this.next = this.clock.getAsLong() + (long)(ms * (0.8 + 0.4 * ThreadLocalRandom.current().nextDouble()));
      if (this.failures == 1 && !this.told) {
         this.log.accept("no connection: " + why);
      }
   }

   private void know(Set<UUID> now) {
      if (!now.equals(this.players)) {
         this.players = now;
         this.state++;
      }
   }

   interface Heard {
      void text(UserLink.Line var1, String var2);

      void over(UserLink.Line var1, int var2);
   }

   interface Line {
      void send(String var1) throws IOException;

      void close();
   }

   interface Opener {
      UserLink.Line open(UserLink.Heard var1) throws IOException;
   }

   private record Wish(UUID account, boolean shown, int[] near) {
   }
}
