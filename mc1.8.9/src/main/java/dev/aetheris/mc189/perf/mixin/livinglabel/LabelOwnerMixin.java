package dev.aetheris.mc189.perf.mixin.livinglabel;

import dev.aetheris.mc189.perf.text.LivingLabel;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_74425583.class})
public abstract class LabelOwnerMixin implements LivingLabel.Owner {
   @Unique
   private LivingLabel aetheris$cachedLabel;

   @Override
   public LivingLabel aetheris$label() {
      return this.aetheris$cachedLabel;
   }

   @Override
   public void aetheris$label(LivingLabel value) {
      this.aetheris$cachedLabel = value;
   }
}
