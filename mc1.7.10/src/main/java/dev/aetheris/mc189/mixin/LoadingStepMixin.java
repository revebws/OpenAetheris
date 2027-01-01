package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.StartPicture;
import net.minecraft.unmapped.C_65593626;
import net.minecraft.unmapped.C_79160967;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_79160967.class})
public abstract class LoadingStepMixin {
   @Inject(
      method = {"registerReloadListener"},
      at = {@At("RETURN")}
   )
   private void aetheris$step(C_65593626 listener, CallbackInfo ci) {
      StartPicture.step();
   }
}
