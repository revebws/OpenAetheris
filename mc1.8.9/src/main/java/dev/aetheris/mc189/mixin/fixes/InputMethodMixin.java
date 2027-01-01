package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.input.InputMethod;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class InputMethodMixin {
   @Inject(
      method = {"runTick"},
      at = {@At("TAIL")}
   )
   private void aetheris$inputMethod(CallbackInfo ci) {
      InputMethod.tick((Minecraft)(Object)this);
   }
}
