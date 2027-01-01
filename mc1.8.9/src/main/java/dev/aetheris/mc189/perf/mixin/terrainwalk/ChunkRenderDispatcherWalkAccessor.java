package dev.aetheris.mc189.perf.mixin.terrainwalk;

import java.util.concurrent.BlockingQueue;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_25036739;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_17334338.class})
public interface ChunkRenderDispatcherWalkAccessor {
   @Accessor("queueChunkUpdates")
   BlockingQueue<C_10443251> aetheris$walkUpdates();

   @Accessor("queueFreeRenderBuilders")
   BlockingQueue<C_25036739> aetheris$walkFree();
}
