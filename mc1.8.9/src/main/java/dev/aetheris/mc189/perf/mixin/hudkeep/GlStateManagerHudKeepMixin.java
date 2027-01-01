package dev.aetheris.mc189.perf.mixin.hudkeep;

import dev.aetheris.mc189.compat.CompatGl;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerHudKeepMixin {
   @Inject(
      method = {"resetColor"},
      at = {@At("HEAD")}
   )
   private static void aetheris$colorReset(CallbackInfo ci) {
      CompatGl.colorReset();
   }
}
