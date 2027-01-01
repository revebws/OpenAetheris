package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_32232284.class})
public abstract class HitboxAnimationsMixin {
   @WrapWithCondition(
      method = {"renderDebugBoundingBox"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/renderer/RenderGlobal;drawOutlinedBoundingBox(Lnet/minecraft/util/AxisAlignedBB;IIII)V"
      )}
   )
   private boolean aetheris$hideEyeLine(C_82690114 box, int red, int green, int blue, int alpha) {
      AnimationsModule animations = AnimationsModule.active();
      return animations == null || !animations.hitbox.get();
   }

   @WrapWithCondition(
      method = {"renderDebugBoundingBox"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private boolean aetheris$hideLookLine(C_96603444 tessellator) {
      AnimationsModule animations = AnimationsModule.active();
      if (animations != null && animations.hitbox.get()) {
         C_93396801 buffer = tessellator.m_74061400();
         buffer.m_21091689();
         buffer.m_69412163();
         return false;
      } else {
         return true;
      }
   }
}
