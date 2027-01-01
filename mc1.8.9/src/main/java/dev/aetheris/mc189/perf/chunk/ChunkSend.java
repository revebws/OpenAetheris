package dev.aetheris.mc189.perf.chunk;

import dev.aetheris.mc189.perf.PerfConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_29639016;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_99660737;

public final class ChunkSend {
   private static final int PER_TICK = Math.max(0, Math.min(PerfConfig.integer("aetheris.chunksend.perTick", 0), 1000));
   private static final double SECONDS = Math.max(0.5, PerfConfig.number("aetheris.chunksend.seconds", 5.0));
   private static final int MAX_PER_TICK = 100;

   private ChunkSend() {
   }

   public static int columnsPerTick(C_49202226 player, int vanilla) {
      C_99660737 handler = player.f_70275341;
      if (handler == null || !handler.m_04859862().m_66517083()) {
         return vanilla;
      } else if (PER_TICK > 0) {
         return PER_TICK;
      } else {
         MinecraftServer server = player.f_69312484;
         C_29639016 players = server == null ? null : server.m_49852985();
         return players == null ? vanilla : forViewDistance(players.m_76591142(), vanilla);
      }
   }

   static int forViewDistance(int r, int vanilla) {
      long side = 2L * Math.max(0, r) + 1L;
      int n = (int)Math.ceil(side * side / (20.0 * SECONDS));
      return Math.max(vanilla, Math.min(100, n));
   }
}
