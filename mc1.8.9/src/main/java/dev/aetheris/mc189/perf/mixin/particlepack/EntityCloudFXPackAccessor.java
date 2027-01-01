package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_36959400;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_36959400.class})
public interface EntityCloudFXPackAccessor {
   @Accessor("f_68130406")
   float aetheris$packFullScale();
}
