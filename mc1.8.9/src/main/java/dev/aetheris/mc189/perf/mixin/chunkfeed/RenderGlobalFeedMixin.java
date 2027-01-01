package dev.aetheris.mc189.perf.mixin.chunkfeed;

import dev.aetheris.mc189.perf.chunk.ChunkFeed;
import java.util.Set;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalFeedMixin {
   @Shadow
   private Set<C_68333747> f_84097449;
   @Shadow
   private C_17334338 f_43838812;
   @Shadow
   private boolean f_25652939;

   @Inject(
      method = {"updateChunks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$feed(long finishTimeNano, CallbackInfo ci) {
      C_17334338 d = this.f_43838812;
      if (ChunkFeed.update(d, ((ChunkRenderDispatcherFeedAccessor)d).aetheris$feedQueue(), this.f_84097449, finishTimeNano)) {
         this.f_25652939 = true;
      }

      ci.cancel();
   }
}
