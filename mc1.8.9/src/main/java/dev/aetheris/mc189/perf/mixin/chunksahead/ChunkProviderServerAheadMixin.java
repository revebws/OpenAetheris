package dev.aetheris.mc189.perf.mixin.chunksahead;

import dev.aetheris.mc189.perf.boot.ChunksAhead;
import net.minecraft.unmapped.C_27018031;
import net.minecraft.unmapped.C_99656780;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_27018031.class})
public abstract class ChunkProviderServerAheadMixin implements ChunksAhead.Provider {
   @Shadow
   private C_99656780 f_44910827;

   @Override
   public C_99656780 aetheris$loader() {
      return this.f_44910827;
   }
}
