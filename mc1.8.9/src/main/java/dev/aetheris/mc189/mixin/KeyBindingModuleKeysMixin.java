package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.input.ModuleKeys;
import net.minecraft.unmapped.C_23708450;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_23708450.class})
public abstract class KeyBindingModuleKeysMixin {
   @Inject(
      method = {"onTick"},
      at = {@At("HEAD")}
   )
   private static void aetheris$moduleKeys(int keyCode, CallbackInfo ci) {
      ModuleKeys.pressed(keyCode);
   }
}
