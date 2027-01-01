package dev.aetheris.mc189.perf.mixin.cutalloc;

import dev.aetheris.mc189.perf.alloc.CutAlloc;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftCutAllocMixin {
   @Inject(
      method = {"loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$cutAllocWorld(C_34399650 world, String message, CallbackInfo ci) {
      CutAlloc.worldChanged();
   }
}
