package dev.aetheris.mc1710.perf.mixin.textbatch;

import dev.aetheris.mc1710.perf.text.TextBatchCheck;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GameGuiTextCheckMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("TAIL")}
   )
   private void aetheris$textCheck(float partialTicks, boolean screenOpen, int mouseX, int mouseY, CallbackInfo ci) {
      TextBatchCheck.afterHud(this.f_18124716);
   }
}
