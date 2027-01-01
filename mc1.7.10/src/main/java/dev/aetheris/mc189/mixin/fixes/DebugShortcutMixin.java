package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.DebugShortcut;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class DebugShortcutMixin {
   @Shadow
   public C_85740840 f_70816363;
   @Shadow
   public C_76792751 f_58088711;
   @Unique
   private final DebugShortcut aetheris$shortcut = new DebugShortcut();

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;dispatchKeypresses()V"
      )}
   )
   private void aetheris$debugKey(CallbackInfo ci) {
      if (this.f_70816363 == null) {
         this.aetheris$shortcut.key(Keyboard.getEventKey(), Keyboard.getEventKeyState(), this.f_58088711);
      } else {
         this.aetheris$shortcut.forget();
      }
   }
}
