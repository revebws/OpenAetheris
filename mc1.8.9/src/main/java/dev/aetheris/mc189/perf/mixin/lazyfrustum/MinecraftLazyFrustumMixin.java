package dev.aetheris.mc189.perf.mixin.lazyfrustum;

import dev.aetheris.mc189.perf.chunk.LazyFrustum;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftLazyFrustumMixin {
   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$gridBeforeTick(CallbackInfo ci) {
      LazyFrustum.flush();
   }
}
