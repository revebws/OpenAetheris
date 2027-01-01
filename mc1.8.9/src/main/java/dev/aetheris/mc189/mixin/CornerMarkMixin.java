package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.gui.CornerMark;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class CornerMarkMixin {
   @Shadow
   @Final
   private Minecraft f_61271335;

   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiScreen;drawScreen(IIF)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$cornerMark(float partialTicks, long nanoTime, CallbackInfo ci) {
      CompatRecorder.push(2);
      CornerMark.draw(this.f_61271335, this.f_61271335.f_70816363);
      CompatRecorder.pop();
   }
}
