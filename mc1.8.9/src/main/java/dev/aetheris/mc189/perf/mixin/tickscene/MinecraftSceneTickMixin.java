package dev.aetheris.mc189.perf.mixin.tickscene;

import dev.aetheris.mc189.arc.TickScene;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftSceneTickMixin {
   @Inject(
      method = {"runTick"},
      at = {@At("RETURN")}
   )
   private void aetheris$sceneTick(CallbackInfo ci) {
      TickScene.tick();
   }
}
