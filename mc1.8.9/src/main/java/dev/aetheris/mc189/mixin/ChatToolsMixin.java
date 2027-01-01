package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.ChatTools;
import net.minecraft.unmapped.C_63704535;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_63704535.class})
public abstract class ChatToolsMixin {
   @Inject(
      method = {"keyTyped"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$searchKey(char typed, int key, CallbackInfo ci) {
      if (ChatTools.key(typed, key)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$click(int x, int y, int button, CallbackInfo ci) {
      if (ChatTools.click(button)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At("TAIL")}
   )
   private void aetheris$drawTools(int x, int y, float partialTicks, CallbackInfo ci) {
      ChatTools.draw();
   }

   @Inject(
      method = {"onGuiClosed"},
      at = {@At("HEAD")}
   )
   private void aetheris$closeTools(CallbackInfo ci) {
      ChatTools.closed();
   }
}
