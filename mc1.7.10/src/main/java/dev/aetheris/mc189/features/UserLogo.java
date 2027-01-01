package dev.aetheris.mc189.features;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.account.SkinService;
import dev.aetheris.mc189.perf.font.LogoGlyph;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.module.UserLogoModule;
import dev.aetheris.users.PlayerCard;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;

public final class UserLogo extends UserLogoModule {
   private static final int MOST = 256;
   private int ticks;
   private boolean live;

   @Override
   protected CompletableFuture<PlayerCard> card() {
      return SkinService.card();
   }

   @Override
   protected void log(String line) {
      AetherisClient.LOGGER.info("[logos] {}", line);
   }

   void tick(Minecraft mc) {
      if (this.ticks++ % 20 == 0) {
         boolean world = mc.f_26407825 != null && mc.f_28396371 != null && !Replay.active();
         this.live = world && this.isEnabled() && LogoGlyph.ready();
         boolean alone = mc.m_16222516() && !mc.m_37046522().m_15599393();
         this.second(mc.m_69521290().m_57854410().getId(), world ? mc.f_28396371.m_90846921() : null, world && !alone ? around(mc) : null);
      }
   }

   private static Set<UUID> around(Minecraft mc) {
      Set<UUID> all = new LinkedHashSet<>();

      for (C_40996800 p : (Iterable<C_40996800>)mc.f_26407825.f_51003174) {
         if (all.size() == 256) {
            return all;
         }

         all.add(p.m_90846921());
      }

      C_88014908 net = mc.m_55181026();
      if (net != null) {
         for (C_97147141 info : net.getPlayerInfoMap()) {
            if (all.size() == 256) {
               break;
            }

            all.add(info.getGameProfile().getId());
         }
      }

      return all;
   }

   public String tag(C_42232651 entity, String text) {
      return this.live && entity instanceof C_40996800 && this.inTag(entity.m_90846921()) ? "\udffe" + text : text;
   }

   public String row(C_97147141 info, String text) {
      return this.live && this.inTab(info.getGameProfile().getId()) ? "\udffe" + text : text;
   }

   public int state() {
      return this.live ? this.tagState() : 0;
   }
}
