package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.ShaderNotice;
import dev.aetheris.mc189.screenshot.Screenshots;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_85740840.class})
public abstract class GuiScreenMixin {
   @Inject(
      method = {"handleComponentClick"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$screenshotButton(C_95231345 component, CallbackInfoReturnable<Boolean> cir) {
      if (component != null && Screenshots.handle(component.m_07293437().m_71913557())) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      method = {"sendChatMessage(Ljava/lang/String;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;sendChatMessage(Ljava/lang/String;)V"
      )},
      cancellable = true
   )
   private void aetheris$reloadShaders(String text, boolean addToChat, CallbackInfo ci) {
      if (text.trim().equalsIgnoreCase("/reloadShaders") && ShaderNotice.reload()) {
         ci.cancel();
      }
   }
}
