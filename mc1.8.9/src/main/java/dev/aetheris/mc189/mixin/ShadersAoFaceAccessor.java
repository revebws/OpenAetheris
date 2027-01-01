package dev.aetheris.mc189.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   targets = {"net.minecraft.client.renderer.BlockModelRenderer$AmbientOcclusionFace"}
)
public interface ShadersAoFaceAccessor {
   @Accessor("vertexColorMultiplier")
   float[] aetheris$ao();
}
