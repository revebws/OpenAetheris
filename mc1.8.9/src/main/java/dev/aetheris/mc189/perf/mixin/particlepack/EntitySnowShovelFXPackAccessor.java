package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_84093255;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_84093255.class})
public interface EntitySnowShovelFXPackAccessor {
   @Accessor("snowDigParticleScale")
   float aetheris$packFullScale();
}
