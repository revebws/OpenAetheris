package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.PauseScreen;
import dev.aetheris.ui.LeaveQuestion;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_55401126.class})
public abstract class PauseMenuLeaveMixin extends C_85740840 {
   @Unique
   private static final int AETHERIS$DISCONNECT = 1;
   @Unique
   private final LeaveQuestion aetheris$question = new LeaveQuestion();
   @Unique
   private C_85125467 aetheris$asking;
   @Unique
   private String aetheris$label;

   @Inject(
      method = {"actionPerformed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$ask(C_85125467 button, CallbackInfo ci) {
      if (button.f_92999450 == 1 && PauseScreen.asks(this.f_78495264) && !this.aetheris$question.press(Minecraft.m_55160953())) {
         if (this.aetheris$asking != button) {
            this.aetheris$asking = button;
            this.aetheris$label = button.f_35112386;
            button.f_35112386 = "Click again to disconnect";
         }

         ci.cancel();
      }
   }

   @Inject(
      method = {"updateScreen"},
      at = {@At("HEAD")}
   )
   private void aetheris$fallBack(CallbackInfo ci) {
      if (this.aetheris$asking != null && !this.aetheris$question.isOpen(Minecraft.m_55160953())) {
         this.aetheris$asking.f_35112386 = this.aetheris$label;
         this.aetheris$asking = null;
      }
   }
}
