package dev.aetheris.mc189.fixes;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_34303511;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97595263;

public final class BrokenPackets {
   private BrokenPackets() {
   }

   public static boolean teams(C_73166169 board, C_05062620 packet) {
      C_97595263 team = board.m_65173612(packet.m_00635025());
      switch (packet.m_10596665()) {
         case 0:
            return team != null;
         case 1:
         case 2:
            return team == null;
         case 3:
         default:
            return false;
         case 4:
            return leave(board, team, packet.m_35461713());
      }
   }

   private static boolean leave(C_73166169 board, C_97595263 team, Collection<String> players) {
      Set<String> seen = players.size() > 1 ? new HashSet<>() : null;
      boolean fine = true;

      for (String player : players) {
         if (team == null || board.m_42132668(player) != team || seen != null && !seen.add(player)) {
            fine = false;
            break;
         }
      }

      if (fine) {
         return false;
      } else {
         for (String playerx : players) {
            if (team == null || board.m_42132668(playerx) != team) {
               break;
            }

            board.m_33489863(playerx, team);
         }

         return true;
      }
   }

   public static boolean objective(C_73166169 board, C_34303511 packet) {
      boolean there = board.m_51070338(packet.m_38625501()) != null;
      int action = packet.m_79068709();
      return action == 0 ? there : (action == 1 || action == 2) && !there;
   }
}
