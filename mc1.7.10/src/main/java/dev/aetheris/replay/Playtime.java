package dev.aetheris.replay;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public record Playtime(long session, long sessionPaused, long total, long totalPaused, long multiplayer) {
   static final long MOST_MS = 86400000000L;

   public Playtime after(long ms, long paused, boolean server) {
      return new Playtime(
         Math.max(0L, this.session + ms),
         Math.max(0L, this.sessionPaused + paused),
         Math.max(0L, this.total + ms),
         Math.max(0L, this.totalPaused + paused),
         Math.max(0L, this.multiplayer + (server ? ms : 0L))
      );
   }

   static Playtime read(JsonElement e) {
      if (e != null && e.isJsonObject()) {
         JsonObject o = e.getAsJsonObject();

         try {
            return new Playtime(ms(o, "session"), ms(o, "sessionPaused"), ms(o, "total"), ms(o, "totalPaused"), ms(o, "multiplayer"));
         } catch (RuntimeException var3) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static long ms(JsonObject o, String key) {
      long n = o.get(key).getAsLong();
      if (n >= 0L && n <= 86400000000L) {
         return n;
      } else {
         throw new IllegalArgumentException(key);
      }
   }

   JsonObject json() {
      JsonObject o = new JsonObject();
      o.addProperty("session", this.session);
      o.addProperty("sessionPaused", this.sessionPaused);
      o.addProperty("total", this.total);
      o.addProperty("totalPaused", this.totalPaused);
      o.addProperty("multiplayer", this.multiplayer);
      return o;
   }
}
