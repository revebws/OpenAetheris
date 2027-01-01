package dev.aetheris.mc189.perf.mixin.nativemesh;

import net.minecraft.unmapped.C_41102159;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   targets = {"net.minecraft.client.resources.model.WeightedBakedModel$MyWeighedRandomItem"}
)
public interface WeightedItemNativeMeshAccessor {
   @Accessor("model")
   C_41102159 aetheris$model();
}
