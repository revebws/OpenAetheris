package dev.aetheris.mc189.perf.mixin.entcull;

import dev.aetheris.mc189.perf.cull.CullFlag;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_42232651.class})
public abstract class EntityCullFlagMixin implements CullFlag {
   @Unique
   private boolean aetheris$occluded;

   @Override
   public boolean aetheris$isOccluded() {
      return this.aetheris$occluded;
   }

   @Override
   public void aetheris$setOccluded(boolean occluded) {
      this.aetheris$occluded = occluded;
   }
}
