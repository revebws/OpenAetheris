package dev.aetheris.mc189.perf.mixin.terrainwalk;

import net.minecraft.unmapped.C_26019040;
import net.minecraft.unmapped.C_60973827;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_60973827.class})
public interface FrustumTerrainWalkAccessor {
   @Accessor("clippingHelper")
   C_26019040 aetheris$walkClipping();

   @Accessor("xPosition")
   double aetheris$walkX();

   @Accessor("yPosition")
   double aetheris$walkY();

   @Accessor("zPosition")
   double aetheris$walkZ();
}
