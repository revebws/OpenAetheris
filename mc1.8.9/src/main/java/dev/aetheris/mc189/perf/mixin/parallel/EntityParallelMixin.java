package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_42232651.class})
public abstract class EntityParallelMixin implements ParallelEntities.Slot {
   @Unique
   private int aetheris$parFrame;
   @Unique
   private int aetheris$parSlot;

   @Override
   public int aetheris$parFrame() {
      return this.aetheris$parFrame;
   }

   @Override
   public int aetheris$parSlot() {
      return this.aetheris$parSlot;
   }

   @Override
   public void aetheris$setPar(int frame, int slot) {
      this.aetheris$parFrame = frame;
      this.aetheris$parSlot = slot;
   }
}
