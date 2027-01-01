package dev.aetheris.mc189.perf.mixin.parallel;

import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_32120254;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_29751036.class})
public interface TileEntitySkullRendererParallelAccessor {
   @Accessor("skeletonHead")
   C_32120254 aetheris$parSkeleton();

   @Accessor("humanoidHead")
   C_32120254 aetheris$parHumanoid();
}
