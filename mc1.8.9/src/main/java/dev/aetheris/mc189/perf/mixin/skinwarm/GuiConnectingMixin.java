package dev.aetheris.mc189.perf.mixin.skinwarm;

import dev.aetheris.mc189.perf.skin.SkinWarmup;
import net.minecraft.unmapped.C_43496149;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_43496149.class})
public abstract class GuiConnectingMixin {
   @Inject(
      method = {"connect"},
      at = {@At("RETURN")}
   )
   private void aetheris$prepareSkinCompositor(String host, int port, CallbackInfo ci) {
      SkinWarmup.start();
   }
}
