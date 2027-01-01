package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.MainMenuAccounts;
import dev.aetheris.mc189.gui.Panorama;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95462098;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_95462098.class})
public abstract class GuiMainMenuAccountsMixin extends C_85740840 {
   @Inject(
      method = {"initGui"},
      at = {@At("TAIL")}
   )
   private void aetheris$accountsInit(CallbackInfo ci) {
      if (!Panorama.isHidden(this)) {
         MainMenuAccounts.init(this);
      }
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At("TAIL")}
   )
   private void aetheris$accountsDraw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      MainMenuAccounts.draw(this);
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$accountsClick(int mouseX, int mouseY, int button, CallbackInfo ci) {
      if (MainMenuAccounts.mouseClicked(this, mouseX, mouseY, button)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"keyTyped"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$accountsKey(char typedChar, int keyCode, CallbackInfo ci) {
      if (MainMenuAccounts.keyTyped(typedChar, keyCode)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"onGuiClosed"},
      at = {@At("TAIL")}
   )
   private void aetheris$accountsClosed(CallbackInfo ci) {
      MainMenuAccounts.closed();
   }

   @Override
   public void m_29921564() {
      super.m_29921564();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) {
         MainMenuAccounts.wheel(wheel);
      }
   }

   @Override
   protected void m_47537840(int mouseX, int mouseY, int state) {
      super.m_47537840(mouseX, mouseY, state);
      MainMenuAccounts.mouseReleased();
   }
}
