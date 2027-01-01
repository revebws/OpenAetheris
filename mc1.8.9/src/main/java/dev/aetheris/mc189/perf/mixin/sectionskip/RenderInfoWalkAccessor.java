package dev.aetheris.mc189.perf.mixin.sectionskip;

import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   targets = {"net.minecraft.client.renderer.RenderGlobal$ContainerLocalRenderInformation"}
)
public interface RenderInfoWalkAccessor {
   @Accessor("renderChunk")
   C_68333747 aetheris$walkChunk();
}
