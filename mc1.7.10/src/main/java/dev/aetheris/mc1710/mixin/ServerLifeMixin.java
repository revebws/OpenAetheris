package dev.aetheris.mc1710.mixin;

import dev.aetheris.mc1710.ServerLife;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftServer.class})
public abstract class ServerLifeMixin implements ServerLife {
   @Shadow
   private boolean f_70592900;
   @Unique
   private volatile Thread aetheris$thread;
   @Unique
   private volatile long aetheris$tick;

   @Inject(
      method = {"run"},
      at = {@At("HEAD")},
      remap = false
   )
   private void aetheris$starts(CallbackInfo ci) {
      this.aetheris$tick = System.nanoTime();
      this.aetheris$thread = Thread.currentThread();
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void aetheris$ticks(CallbackInfo ci) {
      this.aetheris$tick = System.nanoTime();
   }

   @Override
   public Thread aetheris$runsIn() {
      return this.aetheris$thread;
   }

   @Override
   public long aetheris$lastTickNanos() {
      return this.aetheris$tick;
   }

   @Override
   public boolean aetheris$stopped() {
      return this.f_70592900;
   }
}
