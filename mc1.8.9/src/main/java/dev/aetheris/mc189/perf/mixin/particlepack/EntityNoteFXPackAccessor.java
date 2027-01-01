package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_08627449;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_08627449.class})
public interface EntityNoteFXPackAccessor {
   @Accessor("noteParticleScale")
   float aetheris$packFullScale();
}
