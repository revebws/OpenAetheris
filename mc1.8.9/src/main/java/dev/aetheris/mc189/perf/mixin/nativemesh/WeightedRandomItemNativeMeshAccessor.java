package dev.aetheris.mc189.perf.mixin.nativemesh;

import net.minecraft.unmapped.C_31554166.C_06842447;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_06842447.class})
public interface WeightedRandomItemNativeMeshAccessor {
   @Accessor("itemWeight")
   int aetheris$itemWeight();
}
