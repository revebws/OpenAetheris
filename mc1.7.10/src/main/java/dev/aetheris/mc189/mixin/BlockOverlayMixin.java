package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_24384787.class})
public abstract class BlockOverlayMixin {
   @WrapWithCondition(
      method = {"drawSelectionBox"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;drawOutlinedBoundingBox(Lnet/minecraft/util/AxisAlignedBB;I)V"
      )}
   )
   private boolean aetheris$overlay(C_82690114 box, int color) {
      if (!Features.BLOCK_OVERLAY.isEnabled()) {
         return true;
      } else {
         Features.BLOCK_OVERLAY.draw(box);
         return false;
      }
   }
}
