package dev.aetheris.mc189.perf.mixin.diagpairs;

import net.minecraft.unmapped.C_14917579;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_14917579.class})
public interface ChunkLightPairsAccessor {
   @Accessor("precipitationHeightMap")
   int[] aetheris$rainHeights();

   @Accessor("heightMapMinimum")
   int aetheris$lowestHeight();

   @Accessor("heightMapMinimum")
   void aetheris$lowestHeight(int var1);
}
