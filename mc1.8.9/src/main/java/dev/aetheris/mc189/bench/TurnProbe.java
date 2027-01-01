package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.arc.EntityAbShot;
import dev.aetheris.mc189.arc.PacketMode;
import dev.aetheris.mc189.perf.font.LabelStream;
import dev.aetheris.mc189.perf.limits.FastLabels;
import java.net.InetSocketAddress;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88014908;

public final class TurnProbe {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.turn");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.turn.check");
   public static final boolean GRID = ON && Boolean.getBoolean("aetheris.diag.turn.grid");
   private static final boolean RELOAD = LabelStream.CHECK && Boolean.getBoolean("aetheris.diag.streamReload");
   public static boolean fast;
   public static long tests;
   public static long mismatches;
   private long epoch;
   private int row;
   private boolean active;
   private double distance;
   private float previous;
   private int pair;
   private boolean takingPair;
   private String shotName;
   private int reloads;
   private int armored;

   void update(long now) {
      Minecraft mc = Minecraft.m_20213497();
      if (this.takingPair) {
         if (EntityAbShot.step(mc, this.shotName) == 0) {
            this.takingPair = false;
            this.pair++;
         }
      } else {
         C_57778754 player = mc.f_28396371;
         C_88014908 net = mc.m_55181026();
         if (player != null
            && mc.f_70816363 == null
            && !mc.f_58088711.f_63869242
            && net != null
            && mc.m_67314413() == player
            && mc.f_58088711.f_33865429 == 0
            && player.m_98997855().equals("Bench")
            && net.m_35397109().m_13069039() instanceof InetSocketAddress a
            && a.getAddress() != null
            && a.getAddress().isLoopbackAddress()
            && a.getPort() == 25565
            && player.f_78826675 == 0.5
            && player.f_97691941 == 0.5
            && (player.f_31030949 == 67.0 || player.f_31030949 == 4.0)) {
            if (!this.active) {
               this.active = true;
               this.epoch = now;
               this.row = 0;
               this.distance = 0.0;
               this.previous = 0.0F;
            }

            int block = this.row / 4 % 4;
            fast = block == 1 || block == 2;
            float yaw = (float)(20.0 * Math.sin((now - this.epoch) * 1.5707963267948966E-9));
            this.distance = this.distance + Math.abs(yaw - this.previous);
            this.previous = yaw;
            player.f_74900774 = player.f_80130373 = yaw;
            player.f_45219594 = player.f_03549461 = 5.0F;
            if (RELOAD
               && this.reloads < 2
               && now - this.epoch >= (9L + this.reloads * 9L) * 1000000000L
               && mc.f_26407825.f_97717459.size() >= 97
               && LabelStream.reused > 0L) {
               this.reloads++;
               mc.m_26733536();
            }

            boolean ready = LabelStream.PAIR && mc.f_26407825.f_97717459.size() >= 97 && LabelStream.reused > 0L
               || FastLabels.PAIR && mc.f_26407825.f_97717459.size() >= 97 && FastLabels.drawn
               || PacketMode.PAIR && this.armored == 30 && PacketMode.instances > 0L;
            if (ready && this.pair < 3 && now - this.epoch >= (12L + this.pair * 3L) * 1000000000L) {
               player.f_74900774 = player.f_80130373 = (this.pair - 1) * 18.0F;
               this.shotName = (PacketMode.PAIR ? "armor-" : "labels-") + System.currentTimeMillis() + "-" + this.pair;
               this.takingPair = EntityAbShot.step(mc, this.shotName) > 0;
            }
         } else {
            fast = false;
            this.active = false;
         }
      }
   }

   String finish() {
      String fields = "," + (this.active ? this.row++ : -1) + "," + (fast ? 1 : 0) + "," + this.distance + "," + tests + "," + mismatches;
      if (PacketMode.TRACE) {
         this.armored = 0;
         C_34399650 world = Minecraft.m_20213497().f_26407825;
         if (world != null && this.active) {
            for (C_42232651 entity : world.f_97717459) {
               if (entity instanceof C_32974152 stand
                  && stand.m_92665564(1) != null
                  && stand.m_92665564(2) != null
                  && stand.m_92665564(3) != null
                  && stand.m_92665564(4) != null) {
                  this.armored++;
               }
            }
         }

         fields = fields + "," + this.armored;
      }

      this.distance = 0.0;
      mismatches = 0L;
      tests = 0L;
      return fields;
   }
}
