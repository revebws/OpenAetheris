package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.AetherisClient;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerMixin {
   @Inject(
      method = {"enableFog"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$skipFog(CallbackInfo ci) {
      if (AetherisClient.suppressFog) {
         AetherisClient.fogSkipped++;
         ci.cancel();
      }
   }
}
