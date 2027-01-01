package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_68333747.class})
public interface ChunkProbeRenderChunkAccessor {
   @Accessor("compileTask")
   C_10443251 aetheris$probeCompileTask();
}
