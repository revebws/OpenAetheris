package dev.aetheris.mc189.perf.mixin.entcull;

import dev.aetheris.mc189.perf.cull.EntityCuller;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftCullTickMixin {
   @Inject(
      method = {"runTick"},
      at = {@At("TAIL")}
   )
   private void aetheris$entityCullTick(CallbackInfo ci) {
      EntityCuller.onClientTick((Minecraft)(Object)this);
   }
}
