package dev.aetheris.mc189.perf.mixin.diagterrainonly;

import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_70668269;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_29144146.class})
public abstract class IntegratedServerTerrainOnlyMixin {
   @Inject(
      method = {"loadAllWorlds"},
      at = {@At("RETURN")}
   )
   private void aetheris$freezeBlocks(CallbackInfo ci) {
      for (C_70668269 w : ((MinecraftServer)(Object)this).f_58488472) {
         if (w != null) {
            w.m_18124683().m_96008584("randomTickSpeed", "0");
         }
      }
   }
}
