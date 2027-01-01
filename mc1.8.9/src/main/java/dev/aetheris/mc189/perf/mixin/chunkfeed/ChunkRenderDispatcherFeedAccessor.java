package dev.aetheris.mc189.perf.mixin.chunkfeed;

import java.util.concurrent.BlockingQueue;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_17334338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_17334338.class})
public interface ChunkRenderDispatcherFeedAccessor {
   @Accessor("queueChunkUpdates")
   BlockingQueue<C_10443251> aetheris$feedQueue();
}
