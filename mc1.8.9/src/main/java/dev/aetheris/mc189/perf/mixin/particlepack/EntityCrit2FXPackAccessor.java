package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_63701906;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_63701906.class})
public interface EntityCrit2FXPackAccessor {
   @Accessor("f_06906491")
   float aetheris$packFullScale();
}
