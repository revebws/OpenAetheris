package dev.aetheris.mc189.perf.mixin.parallel;

import net.minecraft.unmapped.C_52359403;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_52359403.class})
public interface AbstractTextureParallelAccessor {
   @Accessor("glTextureId")
   int aetheris$parGlId();
}
