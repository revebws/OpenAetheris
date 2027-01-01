package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class StreamKeysMixin {
   private static final String KEY_CODE = "Lnet/minecraft/client/settings/KeyBinding;getKeyCode()I";

   @ModifyExpressionValue(
      method = {"dispatchKeypresses"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/KeyBinding;getKeyCode()I",
         ordinal = 0
      ), @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/KeyBinding;getKeyCode()I",
         ordinal = 1
      ), @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/KeyBinding;getKeyCode()I",
         ordinal = 2
      ), @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/KeyBinding;getKeyCode()I",
         ordinal = 3
      ), @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/KeyBinding;getKeyCode()I",
         ordinal = 6
      )}
   )
   private int aetheris$noStream(int code) {
      return 0;
   }
}
