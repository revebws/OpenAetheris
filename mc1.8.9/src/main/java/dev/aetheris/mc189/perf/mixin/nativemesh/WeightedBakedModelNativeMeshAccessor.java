package dev.aetheris.mc189.perf.mixin.nativemesh;

import java.util.List;
import net.minecraft.unmapped.C_05804276;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_05804276.class})
public interface WeightedBakedModelNativeMeshAccessor {
   @Accessor("models")
   List<?> aetheris$models();

   @Accessor("totalWeight")
   int aetheris$totalWeight();
}
