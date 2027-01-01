package dev.aetheris.mc189.perf.mixin.arcentity;

import java.util.List;
import net.minecraft.unmapped.C_19880201;
import net.minecraft.unmapped.C_71252617;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_71252617.class})
public interface RendererLivingEntityLayersAccessor {
   @Accessor("layerRenderers")
   List<? extends C_19880201<?>> aetheris$arcLayers();
}
