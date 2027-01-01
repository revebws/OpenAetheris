package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_13986175;
import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_13986175.class})
public interface EntityDiggingFXPackAccessor {
   @Accessor("sourcePos")
   C_32594356 aetheris$packSource();
}
