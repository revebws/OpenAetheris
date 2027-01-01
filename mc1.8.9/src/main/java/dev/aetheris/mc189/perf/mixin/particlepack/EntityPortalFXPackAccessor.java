package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_00465824;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_00465824.class})
public interface EntityPortalFXPackAccessor {
   @Accessor("portalParticleScale")
   float aetheris$packFullScale();
}
