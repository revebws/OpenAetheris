package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.TypedKeys;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({Minecraft.class})
public abstract class ShortcutKeysMixin {
   @ModifyVariable(
      method = {"dispatchKeypresses"},
      at = {@At("STORE")},
      ordinal = 0
   )
   private int aetheris$unknownKey(int code) {
      return TypedKeys.shortcut(Keyboard.getEventKey(), code);
   }
}
