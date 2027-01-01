package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_93577926.class})
public abstract class FreeLookRenderInfoMixin {
   @Inject(
      method = {"updateRenderInfo"},
      at = {@At("HEAD")}
   )
   private static void aetheris$freeLookInfo(C_40996800 player, boolean front, CallbackInfo ci) {
      Features.FREE_LOOK.begin();
   }

   @Inject(
      method = {"updateRenderInfo"},
      at = {@At("RETURN")}
   )
   private static void aetheris$freeLookInfoEnd(C_40996800 player, boolean front, CallbackInfo ci) {
      Features.FREE_LOOK.end();
   }
}
