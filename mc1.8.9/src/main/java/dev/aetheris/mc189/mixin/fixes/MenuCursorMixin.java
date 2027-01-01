package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.MenuCursor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49760106;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_49760106.class})
public abstract class MenuCursorMixin {
   @WrapOperation(
      method = {"ungrabMouseCursor"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/input/Mouse;setCursorPosition(II)V",
         remap = false
      )}
   )
   private void aetheris$whereItWas(int x, int y, Operation<Void> original) {
      int[] before = MenuCursor.opening(Minecraft.m_20213497().f_70816363, Display.getWidth(), Display.getHeight());
      original.call(before == null ? x : before[0], before == null ? y : before[1]);
   }
}
