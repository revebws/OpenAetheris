package dev.aetheris.mc189.perf.mixin.parallel;

import net.minecraft.unmapped.C_62577213;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_62577213.class})
public interface TileEntitySpecialRendererParallelAccessor {
   @Accessor("rendererDispatcher")
   void aetheris$parSetDispatcher(C_73390696 var1);
}
