package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc1710.WorldVisuals;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_24384787.class})
public abstract class RenderGlobalFogMixin {
   @WrapWithCondition(
      method = {"setupTerrain(Lnet/minecraft/entity/EntityLivingBase;ID)I", "renderSky"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
         remap = false
      )}
   )
   private boolean aetheris$fogOn(int capability) {
      return WorldVisuals.enables(capability);
   }
}
