package dev.aetheris.mc189.perf.mixin.signcache;

import dev.aetheris.mc189.perf.text.SignTextCache;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_52500310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_23014920.class})
public abstract class FontRendererMixin {
   @Inject(
      method = {"onResourceManagerReload"},
      at = {@At("TAIL")}
   )
   private void aetheris$dropSignLists(C_52500310 manager, CallbackInfo ci) {
      SignTextCache.invalidateAll();
   }
}
