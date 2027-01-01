package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_89812909;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_89812909.class})
public interface EntityReddustFXPackAccessor {
   @Accessor("reddustParticleScale")
   float aetheris$packFullScale();
}
