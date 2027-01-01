package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.unmapped.C_51094326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_51094326.class})
public abstract class ReplayChatMixin {
   @Inject(
      method = {"getChatOpen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$replayChatOpen(CallbackInfoReturnable<Boolean> cir) {
      Boolean open = Replay.chatOpen();
      if (open != null) {
         cir.setReturnValue(open);
      } else if (Features.CHAT.peeking()) {
         cir.setReturnValue(true);
      }
   }
}
