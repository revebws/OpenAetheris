package dev.aetheris.mc189.features;

import dev.aetheris.stats.PlayerStats;
import dev.aetheris.stats.StatsAnswer;
import dev.aetheris.stats.StatsBook;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

final class StatsWeb implements StatsBook.Web {
   private static final int LARGEST = 8388608;
   private static final int TIMEOUT_MS = 6000;
   private ThreadPoolExecutor threads;

   @Override
   public CompletableFuture<StatsBook.Reply> ask(StatsBook.Source source, UUID id, String key) {
      if (this.threads == null) {
         this.threads = new ThreadPoolExecutor(8, 8, 20L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
            Thread t = new Thread(r, "Aetheris stats");
            t.setDaemon(true);
            return t;
         });
         this.threads.allowCoreThreadTimeOut(true);
      }

      CompletableFuture<StatsBook.Reply> reply = new CompletableFuture<>();
      this.threads.execute(() -> {
         if (!reply.isDone()) {
            try {
               reply.complete(get(source, id, key));
            } catch (RuntimeException | IOException var5) {
               reply.complete(StatsBook.Reply.NONE);
            }
         }
      });
      return reply;
   }

   private static String address(StatsBook.Source source, UUID id) {
      String plain = id.toString().replace("-", "");

      return switch (source) {
         case HYPIXEL -> "https://api.hypixel.net/v2/player?uuid=" + plain;
         case BORDIC -> "https://api.bordic.xyz/v3/cache/hypixel?uuid=" + plain;
         case ABYSS -> "https://api.abyssoverlay.com/player?uuid=" + plain;
      };
   }

   private static StatsBook.Reply get(StatsBook.Source source, UUID id, String key) throws IOException {
      HttpURLConnection c = (HttpURLConnection)new URL(address(source, id)).openConnection();
      c.setInstanceFollowRedirects(false);
      c.setConnectTimeout(3000);
      c.setReadTimeout(6000);
      c.setRequestProperty("Accept", "application/json");
      c.setRequestProperty("User-Agent", "Aetheris (+https://aetheris.aurorq3.com)");
      if (key != null) {
         c.setRequestProperty("API-Key", key);
      }

      int status = c.getResponseCode();
      long wait = seconds(c, "Retry-After");
      PlayerStats stats = null;

      try (InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream()) {
         byte[] body = in == null ? new byte[0] : in.readNBytes(8388608);
         if (status == 200) {
            String text = new String(body, StandardCharsets.UTF_8);
            stats = source == StatsBook.Source.HYPIXEL && StatsAnswer.unknownAccount(text) ? PlayerStats.NICK : StatsAnswer.read(id, text);
            if (seconds(c, "RateLimit-Remaining") == 0L && c.getHeaderField("RateLimit-Remaining") != null) {
               wait = Math.max(1000L, seconds(c, "RateLimit-Reset"));
            }
         }
      }

      return new StatsBook.Reply(status, stats, wait);
   }

   private static long seconds(HttpURLConnection c, String header) {
      String v = c.getHeaderField(header);

      try {
         return v == null ? 0L : Math.max(0L, Math.min(3600L, Long.parseLong(v.trim()))) * 1000L;
      } catch (NumberFormatException var4) {
         return 0L;
      }
   }
}
