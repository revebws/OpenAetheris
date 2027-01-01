package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.StartPicture;
import net.minecraft.unmapped.C_41814532;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_41814532.class})
public abstract class LoadingModelsMixin {
   @Inject(
      method = {"getModelBlockDefinition", "loadModel", "bakeModel"},
      at = {@At("HEAD")},
      expect = 3
   )
   private void aetheris$step(CallbackInfoReturnable<?> cir) {
      StartPicture.step();
   }
}
