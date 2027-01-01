package dev.aetheris.mc189.perf.mixin.chunksahead;

import dev.aetheris.mc189.perf.boot.ChunksAhead;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_70668269;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftServer.class})
public abstract class MinecraftServerAheadMixin {
   @Shadow
   public C_70668269[] f_58488472;

   @Inject(
      method = {"initialWorldChunkLoad"},
      at = {@At("HEAD")}
   )
   private void aetheris$start(CallbackInfo ci) {
      C_32594356 spawn = this.f_58488472[0].m_84569052();
      ChunksAhead.start(this.f_58488472[0].f_55499904, spawn.m_32364273() >> 4, spawn.m_23514936() >> 4, 12);
   }

   @Inject(
      method = {"initialWorldChunkLoad"},
      at = {@At("RETURN")}
   )
   private void aetheris$stop(CallbackInfo ci) {
      ChunksAhead.stop();
   }
}
