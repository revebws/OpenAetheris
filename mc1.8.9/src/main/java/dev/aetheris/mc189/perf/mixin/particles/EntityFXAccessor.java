package dev.aetheris.mc189.perf.mixin.particles;

import net.minecraft.unmapped.C_47540058;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_47540058.class})
public interface EntityFXAccessor {
   @Accessor("particleScale")
   float aetheris$getParticleScale();
}
