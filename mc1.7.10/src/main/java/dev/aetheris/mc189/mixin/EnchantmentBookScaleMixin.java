package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.gui.ContainerScale;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88375837;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_88375837.class})
public abstract class EnchantmentBookScaleMixin extends C_85740840 {
   @WrapOperation(
      method = {"drawGuiContainerBackgroundLayer"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glViewport(IIII)V",
         remap = false
      )}
   )
   private void aetheris$book(int x, int y, int w, int h, Operation<Void> original) {
      double scale = ContainerScale.of(this);
      if (scale == 0.0) {
         original.call(x, y, w, h);
      } else {
         original.call(
            (int)Math.round((this.f_05230747 - 320) / 2 * scale),
            (int)Math.round((this.f_07021018 - 240) / 2 * scale),
            (int)Math.round(320.0 * scale),
            (int)Math.round(240.0 * scale)
         );
      }
   }
}
