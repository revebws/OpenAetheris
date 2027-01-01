package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.CornerMark;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_85740840.class})
public abstract class TooltipsMixin {
   @Shadow
   public int f_05230747;
   @Shadow
   public int f_07021018;
   @Shadow
   protected C_23014920 f_11884601;
   @Unique
   private boolean aetheris$tooltipMoved;

   @Inject(
      method = {"drawHoveringText"},
      at = {@At("HEAD")}
   )
   private void aetheris$placeTooltip(List<String> lines, int x, int y, CallbackInfo ci) {
      this.aetheris$tooltipMoved = Features.TOOLTIPS.isEnabled()
         && !lines.isEmpty()
         && Features.TOOLTIPS.place(lines, x, y, this.f_05230747, this.f_07021018, this.f_11884601);
      if (this.aetheris$tooltipMoved) {
         GlStateManager.pushMatrix();
         GlStateManager.translate(Features.TOOLTIPS.offsetX(), Features.TOOLTIPS.offsetY(), 0.0F);
      }
   }

   @Inject(
      method = {"drawHoveringText"},
      at = {@At("RETURN")}
   )
   private void aetheris$tooltipDrawn(List<String> lines, int x, int y, CallbackInfo ci) {
      if (Features.TOOLTIPS.isEnabled()) {
         Features.TOOLTIPS.drawn(lines);
      }

      CornerMark.tooltip(
         lines,
         x,
         y,
         this.f_05230747,
         this.f_07021018,
         this.f_11884601,
         this.aetheris$tooltipMoved ? Features.TOOLTIPS.offsetX() : 0.0F,
         this.aetheris$tooltipMoved ? Features.TOOLTIPS.offsetY() : 0.0F
      );
      if (this.aetheris$tooltipMoved) {
         this.aetheris$tooltipMoved = false;
         GlStateManager.popMatrix();
      }
   }

   @WrapWithCondition(
      method = {"handleInput"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiScreen;handleMouseInput()V"
      )}
   )
   private boolean aetheris$tooltipWheel(C_85740840 screen) {
      int wheel = Mouse.getEventDWheel();
      return wheel == 0 || !Features.TOOLTIPS.wheel(wheel, C_85740840.m_31868779());
   }
}
