package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.ChatStays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class ChatStaysScreenMixin {
   @Shadow
   public C_85740840 f_70816363;

   @Inject(
      method = {"displayGuiScreen"},
      at = {@At("HEAD")}
   )
   private void aetheris$changing(C_85740840 next, CallbackInfo ci) {
      ChatStays.changing(this.f_70816363, next);
   }
}
