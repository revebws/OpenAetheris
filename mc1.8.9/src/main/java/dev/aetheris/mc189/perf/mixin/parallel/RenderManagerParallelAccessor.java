package dev.aetheris.mc189.perf.mixin.parallel;

import net.minecraft.unmapped.C_32232284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_32232284.class})
public interface RenderManagerParallelAccessor {
   @Accessor("renderPosX")
   double aetheris$parRenderX();

   @Accessor("renderPosY")
   double aetheris$parRenderY();

   @Accessor("renderPosZ")
   double aetheris$parRenderZ();
}
