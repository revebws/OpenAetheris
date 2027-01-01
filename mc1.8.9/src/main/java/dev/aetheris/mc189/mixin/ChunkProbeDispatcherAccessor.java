package dev.aetheris.mc189.mixin;

import com.google.common.util.concurrent.ListenableFutureTask;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_17334338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_17334338.class})
public interface ChunkProbeDispatcherAccessor {
   @Accessor("queueChunkUpdates")
   BlockingQueue<C_10443251> aetheris$probeCompileQueue();

   @Accessor("queueChunkUploads")
   Queue<ListenableFutureTask<?>> aetheris$probeUploadQueue();
}
