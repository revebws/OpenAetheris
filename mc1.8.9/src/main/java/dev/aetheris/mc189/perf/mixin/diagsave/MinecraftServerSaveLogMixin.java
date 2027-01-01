package dev.aetheris.mc189.perf.mixin.diagsave;

import dev.aetheris.mc189.diag.SaveLog;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftServer.class})
public abstract class MinecraftServerSaveLogMixin {
   @Inject(
      method = {"saveAllWorlds"},
      at = {@At("HEAD")}
   )
   private void aetheris$saveStart(boolean dontLog, CallbackInfo ci) {
      SaveLog.start();
   }

   @Inject(
      method = {"saveAllWorlds"},
      at = {@At("RETURN")}
   )
   private void aetheris$saveEnd(boolean dontLog, CallbackInfo ci) {
      SaveLog.end((MinecraftServer)(Object)this, dontLog);
   }
}
