package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.screenshot.Screenshots;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95231345;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_63704535.class})
public abstract class GuiChatShotsMixin extends C_85740840 {
   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$screenshotButton(int mouseX, int mouseY, int button, CallbackInfo ci) {
      C_95231345 under = button == 0 ? this.f_78495264.f_28235293.m_20387035().m_84042449(Mouse.getX(), Mouse.getY()) : null;
      if (under != null && Screenshots.handle(under.m_07293437().m_71913557())) {
         ci.cancel();
      }
   }
}
