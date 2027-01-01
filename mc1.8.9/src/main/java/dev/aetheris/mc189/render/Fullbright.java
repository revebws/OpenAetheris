package dev.aetheris.mc189.render;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.input.FullbrightKey;
import dev.aetheris.mc189.mixin.EntityRendererAccessor;
import dev.aetheris.module.FullbrightModule;
import java.util.Arrays;
import net.minecraft.client.Minecraft;

public final class Fullbright {
   private static boolean applied;
   public static long lightmapFills;

   private Fullbright() {
   }

   public static void beforeLightmapUpload(int[] colors) {
      AetherisCore core = AetherisCore.get();
      boolean on = core != null && core.fullbright.isEnabled();
      applied = on;
      if (on) {
         Arrays.fill(colors, -1);
         lightmapFills++;
      }
   }

   public static void onTickEnd(Minecraft mc, FullbrightModule module) {
      FullbrightKey key = FullbrightKey.get();
      if (key != null) {
         while (key.m_37810647()) {
            module.toggle();
         }
      }

      if (module.isEnabled() != applied && mc.f_19113424 != null) {
         ((EntityRendererAccessor)mc.f_19113424).aetheris$setLightmapUpdateNeeded(true);
      }
   }
}
