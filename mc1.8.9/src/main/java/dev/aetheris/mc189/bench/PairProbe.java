package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.EntityAbShot;
import java.net.InetSocketAddress;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88014908;

final class PairProbe {
   private static final double AFTER = Double.parseDouble(System.getProperty("aetheris.abshot.after", "-1"));
   private static final String[] VIEWS = System.getProperty("aetheris.abshot.views", "").trim().split("\\s*,\\s*");
   static final boolean ON = AFTER >= 0.0 && EntityAbShot.ON;
   private static final int SETTLE = 60;
   private static final int QUIET = 30;
   private static final long TIMEOUT = 30000000000L;
   private long since;
   private int at;
   private int wait = 60;
   private int quiet;
   private long turned;
   private String waiting = "";
   private boolean taking;
   private float home;
   private float homePitch;

   void update(long now) {
      Minecraft mc = Minecraft.m_20213497();
      C_57778754 player = mc.f_28396371;
      C_88014908 net = mc.m_55181026();
      if (this.at < VIEWS.length
         && player != null
         && mc.f_26407825 != null
         && net != null
         && (this.taking || mc.f_70816363 == null)
         && net.m_35397109().m_13069039() instanceof InetSocketAddress a
         && a.getAddress() != null
         && a.getAddress().isLoopbackAddress()) {
         if (this.since == 0L) {
            this.since = now;
            this.home = player.f_80130373;
            this.homePitch = player.f_03549461;
         }

         if (now - this.since >= (long)(AFTER * 1.0E9)) {
            boolean anyway = VIEWS[this.at].endsWith("!");
            String[] view = VIEWS[this.at].replace("!", "").split("/");
            player.f_74900774 = player.f_80130373 = view[0].isEmpty() ? this.home : Float.parseFloat(view[0]);
            player.f_45219594 = player.f_03549461 = view.length < 2 ? this.homePitch : Float.parseFloat(view[1]);
            if (this.wait > 0) {
               if (this.wait-- == 60) {
                  this.turned = now;
                  this.quiet = 0;
               }
            } else {
               if (!this.taking && !anyway) {
                  this.quiet = ChunkLoadProbe.quietNow(mc) ? this.quiet + 1 : 0;
                  if (this.quiet < 30 && now - this.turned < 30000000000L) {
                     return;
                  }
               }

               String w = ChunkLoadProbe.waiting(mc);
               if (!this.taking || !w.equals(this.waiting)) {
                  AetherisClient.LOGGER
                     .info(
                        "[abshot] view {} ({}) {} ms after the turn: sections waiting {}{}",
                        this.at,
                        VIEWS[this.at],
                        (now - this.turned) / 1000000L,
                        w,
                        !this.taking && !anyway && this.quiet < 30 ? " (TIMEOUT)" : ""
                     );
                  this.waiting = w;
               }

               int state = EntityAbShot.step(mc, "pair-" + this.at);
               this.taking = state > 0;
               if (state < 0) {
                  AetherisClient.LOGGER.warn("[abshot] no pair: the opt has no switch here");
                  this.at = VIEWS.length;
               } else if (state == 0) {
                  this.wait = 60;
                  if (++this.at == VIEWS.length) {
                     player.f_74900774 = player.f_80130373 = this.home;
                     player.f_45219594 = player.f_03549461 = this.homePitch;
                     AetherisClient.LOGGER.info("[abshot] {} views taken", this.at);
                  }
               }
            }
         }
      } else {
         this.since = this.at >= VIEWS.length ? this.since : 0L;
      }
   }
}
