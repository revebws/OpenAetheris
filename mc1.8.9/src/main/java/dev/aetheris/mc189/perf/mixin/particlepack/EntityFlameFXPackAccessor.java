package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_68907513;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_68907513.class})
public interface EntityFlameFXPackAccessor {
   @Accessor("flameScale")
   float aetheris$packFullScale();
}
