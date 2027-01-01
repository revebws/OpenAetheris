package dev.aetheris.mc189.perf.mixin.tebake;

import net.minecraft.unmapped.C_54316295;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_54316295.class})
public interface TileEntityChestRendererAccessor {
   @Accessor("isChristmas")
   boolean aetheris$isChristmas();
}
