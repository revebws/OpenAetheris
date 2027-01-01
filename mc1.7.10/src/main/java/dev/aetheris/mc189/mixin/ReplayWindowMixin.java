package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.replay.RecordedWindow;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class ReplayWindowMixin {
   @Shadow
   private Minecraft f_61271335;

   @Shadow
   public abstract void m_21822970();

   @WrapOperation(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderGameOverlay(FZII)V"
      )}
   )
   private void aetheris$recordedWindow(C_97866173 hud, float partialTicks, boolean screen, int mouseX, int mouseY, Operation<Void> original) {
      RecordedWindow window = Replay.window();
      if (window != null && window.differs(this.f_61271335)) {
         window.lay(this.f_61271335, () -> original.call(hud, partialTicks, screen, mouseX, mouseY));
         this.m_21822970();
      } else {
         original.call(hud, partialTicks, screen, mouseX, mouseY);
      }
   }
}
