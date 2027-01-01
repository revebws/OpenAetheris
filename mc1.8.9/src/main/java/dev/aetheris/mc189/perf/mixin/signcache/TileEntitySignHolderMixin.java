package dev.aetheris.mc189.perf.mixin.signcache;

import dev.aetheris.mc189.perf.text.SignTextCache;
import net.minecraft.unmapped.C_22460678;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_22460678.class})
public abstract class TileEntitySignHolderMixin implements SignTextCache.Holder {
   @Unique
   private Object aetheris$signCache;

   @Override
   public Object aetheris$getSignCache() {
      return this.aetheris$signCache;
   }

   @Override
   public void aetheris$setSignCache(Object cache) {
      this.aetheris$signCache = cache;
   }
}
