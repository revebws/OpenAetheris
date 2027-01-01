package dev.aetheris.mc189.perf.mixin.chunksend;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.perf.chunk.ChunkSend;
import net.minecraft.unmapped.C_49202226;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_49202226.class})
public abstract class EntityPlayerMPChunkSendMixin {
   @ModifyExpressionValue(
      method = {"onUpdate"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=10"}
      )}
   )
   private int aetheris$columnsPerTick(int vanilla) {
      return ChunkSend.columnsPerTick((C_49202226)(Object)this, vanilla);
   }
}
