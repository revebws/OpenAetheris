package dev.aetheris.mc189.perf.mixin.nativemesh;

import net.minecraft.unmapped.C_72211503;
import net.minecraft.unmapped.C_74688326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_72211503.class})
public interface BlockFluidRendererNativeMeshAccessor {
   @Accessor("atlasSpritesLava")
   C_74688326[] aetheris$lava();

   @Accessor("atlasSpritesWater")
   C_74688326[] aetheris$water();
}
