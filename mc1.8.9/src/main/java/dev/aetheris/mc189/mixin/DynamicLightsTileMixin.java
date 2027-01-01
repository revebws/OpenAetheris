package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.mc189.features.DynamicLights;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_73390696.class})
public abstract class DynamicLightsTileMixin {
   @ModifyVariable(
      method = {"renderTileEntity"},
      at = {@At("STORE")},
      index = 4
   )
   private int aetheris$movingLights(int light, @Local(argsOnly = true) C_40735137 tile) {
      C_32594356 at = tile.m_98430793();
      return DynamicLights.light(light, at.m_32364273() + 0.5, at.m_62825721() + 0.5, at.m_23514936() + 0.5);
   }
}
