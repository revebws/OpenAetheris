package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_48201836;
import net.minecraft.unmapped.C_89604096;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_48201836.class})
public interface EntityDropParticleFXPackAccessor {
   @Accessor("materialType")
   C_89604096 aetheris$packMaterial();
}
