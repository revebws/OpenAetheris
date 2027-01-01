package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.ShadersAoTarget;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_93396801.class})
public abstract class ShadersAoTargetMixin implements ShadersAoTarget {
   @Unique
   private boolean aetheris$aoChanged;
   @Unique
   private boolean aetheris$aoInAlpha;
   @Unique
   private float aetheris$aoLevel;

   @Override
   public boolean aetheris$aoChanged() {
      return this.aetheris$aoChanged;
   }

   @Override
   public boolean aetheris$aoInAlpha() {
      return this.aetheris$aoInAlpha;
   }

   @Override
   public float aetheris$aoLevel() {
      return this.aetheris$aoLevel;
   }

   @Override
   public void aetheris$setAo(boolean changed, boolean inAlpha, float level) {
      this.aetheris$aoChanged = changed;
      this.aetheris$aoInAlpha = inAlpha;
      this.aetheris$aoLevel = level;
   }
}
