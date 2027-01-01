package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_77955669;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_77955669.class})
public interface EntitySmokeFXPackAccessor {
   @Accessor("smokeParticleScale")
   float aetheris$packFullScale();
}
