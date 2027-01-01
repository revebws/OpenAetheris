package dev.aetheris.mc189.perf.mixin.arcterrain;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import java.util.Queue;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_17334338.class})
public abstract class ChunkRenderDispatcherArcMixin {
   @Shadow
   @Final
   private Queue<ListenableFutureTask<?>> f_92611745;

   @Inject(
      method = {"uploadChunk"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcUpload(
      C_77523700 layer, C_93396801 worldRenderer, C_68333747 renderChunk, C_78125257 compiledChunk, CallbackInfoReturnable<ListenableFuture<Object>> cir
   ) {
      if (ArcTerrainBridge.active()) {
         ListenableFuture<Object> f = ArcTerrainBridge.upload(this.f_92611745, layer, worldRenderer, renderChunk);
         if (f != null) {
            cir.setReturnValue(f);
         }
      }
   }
}
