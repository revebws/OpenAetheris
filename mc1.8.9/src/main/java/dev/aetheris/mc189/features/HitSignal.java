package dev.aetheris.mc189.features;

import dev.aetheris.mc189.replay.ReplayClock;
import dev.aetheris.mc189.worldhud.ComboHud;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;

public final class HitSignal {
   private static final long WINDOW = 1000L;
   private static int target = -1;
   private static long attackMs;

   private HitSignal() {
   }

   public static void attacked(C_42232651 entity) {
      Features.KILL_EFFECT.attacked(entity);
      if (entity != null && (ComboHud.wanted() || Features.HIT_SOUND.isEnabled())) {
         target = entity.m_27036738();
         attackMs = ReplayClock.millis();
      }
   }

   public static void hurt(C_42232651 entity) {
      if (entity == Minecraft.m_20213497().f_28396371) {
         ComboHud.taken();
      } else if (entity.m_27036738() == target) {
         long now = ReplayClock.millis();
         target = -1;
         if (now >= attackMs && now - attackMs < 1000L) {
            ComboHud.landed(now);
            Features.HIT_SOUND.landed(entity);
         }
      }
   }
}
