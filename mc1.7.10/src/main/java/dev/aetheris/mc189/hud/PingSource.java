package dev.aetheris.mc189.hud;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.module.PingCounterModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;

public final class PingSource {
   private PingSource() {
   }

   public static void onTickEnd(Minecraft mc, PingCounterModule module) {
      if (module.isEnabled()) {
         module.setPing(read(mc));
      }
   }

   public static int read(Minecraft mc) {
      if (Replay.singleplayer(mc.m_10057689())) {
         return -1;
      } else {
         C_57778754 player = mc.f_28396371;
         C_88014908 net = player == null ? null : Game.net(player);
         if (net == null) {
            return -1;
         } else {
            C_97147141 info = net.getPlayerInfo(player.m_90846921());
            return info == null ? -1 : info.getResponseTime();
         }
      }
   }
}
