package dev.aetheris.mc189.perf.mixin.holoskip;

import net.minecraft.unmapped.C_71252617;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_71252617.class})
public interface RendererLivingEntityHoloSkipAccessor {
   @Accessor("renderOutlines")
   boolean aetheris$holoOutlines();
}
