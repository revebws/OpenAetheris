package dev.aetheris.mc189.perf.mixin.hudkeep;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.gui.HudKeep;
import net.minecraft.unmapped.C_51094326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_51094326.class})
public abstract class GuiNewChatHudKeepMixin {
   @Inject(
      method = {"drawChat"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$chat(int updateCounter, CallbackInfo ci) {
      if (HudKeep.begin(7, null, Features.CHAT.peeking() ? ~updateCounter : updateCounter)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"drawChat"},
      at = {@At("RETURN")}
   )
   private void aetheris$chatEnd(int updateCounter, CallbackInfo ci) {
      HudKeep.end(7);
   }
}
