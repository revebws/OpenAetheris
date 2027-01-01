package dev.aetheris.mc189.mixin;

import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_24384787.class})
public interface ChunkProbeRenderGlobalAccessor {
   @Accessor("renderInfos")
   List<?> aetheris$probeRenderInfos();

   @Accessor("chunksToUpdate")
   Set<?> aetheris$probeChunksToUpdate();

   @Accessor("renderDispatcher")
   C_17334338 aetheris$probeDispatcher();
}
