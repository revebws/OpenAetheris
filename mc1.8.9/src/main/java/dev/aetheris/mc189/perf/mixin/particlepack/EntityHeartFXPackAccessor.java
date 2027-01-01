package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_17842697;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_17842697.class})
public interface EntityHeartFXPackAccessor {
   @Accessor("particleScaleOverTime")
   float aetheris$packFullScale();
}
