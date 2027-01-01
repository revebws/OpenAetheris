package dev.aetheris.mc189.diag;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;

public final class ServerTicks {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.serverTicks");
   public static final String HEADER = ",server_ticks,server_tick_us,server_tick_max_us,server_ticks_over50,server_saves_over50";
   private static int seen = -1;

   private ServerTicks() {
   }

   public static String finishRow() {
      MinecraftServer server = Minecraft.m_20213497().m_37046522();
      if (server == null) {
         seen = -1;
         return ",0,0,0,0,0";
      } else {
         int done = server.m_84943086() - 1;
         long[] times = server.f_25885353;
         int first = seen >= 0 && seen <= done ? Math.max(seen + 1, done - times.length + 2) : done;
         int n = 0;
         int over = 0;
         int saves = 0;
         long sum = 0L;
         long longest = 0L;

         for (int i = Math.max(0, first); i <= done; i++) {
            long ns = times[i % times.length];
            n++;
            sum += ns;
            longest = Math.max(longest, ns);
            if (ns > 50000000L) {
               over++;
               if (i % 900 == 0) {
                  saves++;
               }
            }
         }

         seen = done;
         return "," + n + "," + (n == 0 ? 0L : sum / n / 1000L) + "," + longest / 1000L + "," + over + "," + saves;
      }
   }
}
