package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   targets = {"net.minecraft.client.renderer.RenderGlobal$ContainerLocalRenderInformation"}
)
public interface ChunkProbeRenderInfoAccessor {
   @Accessor("renderChunk")
   C_68333747 aetheris$probeRenderChunk();
}
