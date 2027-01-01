package dev.aetheris.mc189.perf.mixin.worldwait;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftServer.class})
public abstract class MinecraftServerWaitMixin {
   @Shadow
   private boolean f_93324251;

   @Inject(
      method = {"run"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Thread;sleep(J)V"
      )},
      remap = false
   )
   private void aetheris$running(CallbackInfo ci) {
      this.f_93324251 = true;
   }
}
