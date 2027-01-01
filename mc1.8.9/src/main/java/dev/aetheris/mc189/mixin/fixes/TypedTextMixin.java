package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.TypedKeys;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_85740840.class})
public abstract class TypedTextMixin {
   @Shadow
   protected abstract void m_29116903(char var1, int var2);

   @Inject(
      method = {"handleKeyboardInput"},
      at = {@At("HEAD")}
   )
   private void aetheris$textOnly(CallbackInfo ci) {
      char character = Keyboard.getEventCharacter();
      if (TypedKeys.textOnly(Keyboard.getEventKeyState(), character)) {
         this.m_29116903(character, 0);
      }
   }
}
