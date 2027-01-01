package dev.aetheris.mc189.perf.mixin.particleair;

import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_42232651.class})
public interface EntityFireAccessor {
   @Accessor("fire")
   int aetheris$fire();

   @Accessor("fire")
   void aetheris$fire(int var1);
}
