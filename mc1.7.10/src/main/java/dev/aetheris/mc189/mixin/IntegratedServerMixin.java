package dev.aetheris.mc189.mixin;

import dev.aetheris.mc1710.ServerLife;
import dev.aetheris.mc189.world.ExitSave;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_29144146.class})
public abstract class IntegratedServerMixin implements ExitSave.World {
   @Inject(
      method = {"initiateShutdown"},
      at = {@At("HEAD")}
   )
   private void aetheris$stopping(CallbackInfo ci) {
      ExitSave.GAME.stopping(this);
   }

   @Override
   public Thread aetheris$thread() {
      return ((ServerLife)this).aetheris$runsIn();
   }

   @Override
   public boolean aetheris$open() {
      return this.aetheris$thread() != null && ((MinecraftServer)(Object)this).m_12535660();
   }

   @Override
   public boolean aetheris$saving() {
      return ((ServerLife)this).aetheris$stopped();
   }

   @Override
   public long aetheris$silentMs() {
      return (System.nanoTime() - ((ServerLife)this).aetheris$lastTickNanos()) / 1000000L;
   }

   @Override
   public void aetheris$stop() {
      ((MinecraftServer)(Object)this).m_68213073();
   }
}
