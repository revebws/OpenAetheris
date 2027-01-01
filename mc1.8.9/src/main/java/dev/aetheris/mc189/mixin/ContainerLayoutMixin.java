package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.ContainerScale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_85740840.class})
public abstract class ContainerLayoutMixin {
   @ModifyVariable(
      method = {"setWorldAndResolution"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private int aetheris$width(int width) {
      C_85740840 self = (C_85740840)(Object)this;
      if (!(self instanceof C_87711245)) {
         return width;
      } else {
         double scale = ContainerScale.lay(self);
         return scale == 0.0 ? width : ContainerScale.width(Minecraft.m_20213497(), scale);
      }
   }

   @ModifyVariable(
      method = {"setWorldAndResolution"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 1
   )
   private int aetheris$height(int height) {
      C_85740840 self = (C_85740840)(Object)this;
      double scale = ContainerScale.shown(self);
      return scale == 0.0 ? height : ContainerScale.height(Minecraft.m_20213497(), scale);
   }

   @ModifyVariable(
      method = {"handleMouseInput"},
      at = {@At("STORE")},
      ordinal = 0
   )
   private int aetheris$eventX(int x) {
      double scale = ContainerScale.shown((C_85740840)(Object)this);
      return scale == 0.0 ? x : ContainerScale.pointerX(Mouse.getEventX(), scale);
   }

   @ModifyVariable(
      method = {"handleMouseInput"},
      at = {@At("STORE")},
      ordinal = 1
   )
   private int aetheris$eventY(int y) {
      double scale = ContainerScale.shown((C_85740840)(Object)this);
      return scale == 0.0 ? y : ContainerScale.pointerY(Minecraft.m_20213497(), Mouse.getEventY(), scale);
   }
}
