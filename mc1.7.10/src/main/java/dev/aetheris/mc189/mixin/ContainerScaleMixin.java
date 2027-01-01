package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.gui.ContainerScale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class ContainerScaleMixin {
   @Shadow
   @Final
   private Minecraft f_61271335;

   @WrapOperation(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiScreen;drawScreen(IIF)V"
      )}
   )
   private void aetheris$containerScale(C_85740840 screen, int mouseX, int mouseY, float partialTicks, Operation<Void> draw) {
      if (!(screen instanceof C_87711245)) {
         draw.call(screen, mouseX, mouseY, partialTicks);
      } else {
         ContainerScale.follow(this.f_61271335, screen);
         double scale = ContainerScale.shown(screen);
         if (scale == 0.0) {
            draw.call(screen, mouseX, mouseY, partialTicks);
         } else {
            ContainerScale.project(this.f_61271335, scale);
            draw.call(screen, ContainerScale.pointerX(Mouse.getX(), scale), ContainerScale.pointerY(this.f_61271335, Mouse.getY(), scale), partialTicks);
            ContainerScale.projectGame(this.f_61271335);
         }
      }
   }
}
