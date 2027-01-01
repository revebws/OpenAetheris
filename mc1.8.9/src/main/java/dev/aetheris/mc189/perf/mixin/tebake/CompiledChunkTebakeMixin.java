package dev.aetheris.mc189.perf.mixin.tebake;

import dev.aetheris.mc189.arc.TileBakeHolder;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_78125257.class})
public abstract class CompiledChunkTebakeMixin implements TileBakeHolder {
   @Unique
   private volatile Object aetheris$tileBake;

   @Override
   public Object aetheris$tileBake() {
      return this.aetheris$tileBake;
   }

   @Override
   public void aetheris$setTileBake(Object bake) {
      this.aetheris$tileBake = bake;
   }
}
