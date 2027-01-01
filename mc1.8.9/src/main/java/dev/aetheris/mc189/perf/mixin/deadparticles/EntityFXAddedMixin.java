package dev.aetheris.mc189.perf.mixin.deadparticles;

import dev.aetheris.mc189.perf.particle.DeadParticles;
import net.minecraft.unmapped.C_47540058;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_47540058.class})
public abstract class EntityFXAddedMixin implements DeadParticles.Added {
   @Unique
   private boolean aetheris$added;

   @Override
   public boolean aetheris$addedBefore() {
      boolean before = this.aetheris$added;
      this.aetheris$added = true;
      return before;
   }
}
