package dev.aetheris.mc189.perf.mixin.sectionskip;

import net.minecraft.unmapped.C_61390454;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_61390454.class})
public interface ViewFrustumWalkAccessor {
   @Accessor("countChunksX")
   int aetheris$countX();

   @Accessor("countChunksY")
   int aetheris$countY();

   @Accessor("countChunksZ")
   int aetheris$countZ();
}
