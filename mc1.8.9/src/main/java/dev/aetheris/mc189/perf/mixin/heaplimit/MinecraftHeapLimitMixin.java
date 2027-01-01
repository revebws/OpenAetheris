package dev.aetheris.mc189.perf.mixin.heaplimit;

import dev.aetheris.system.HeapLimit;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftHeapLimitMixin {
   @Inject(
      method = {"startGame"},
      at = {@At("RETURN")}
   )
   private void aetheris$limitHeap(CallbackInfo ci) {
      HeapLimit.start(s -> LogManager.getLogger("aetheris").info("[heaplimit] {}", s));
   }
}
