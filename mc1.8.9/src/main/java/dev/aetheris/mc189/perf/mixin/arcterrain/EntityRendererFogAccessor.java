package dev.aetheris.mc189.perf.mixin.arcterrain;

import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_03140863.class})
public interface EntityRendererFogAccessor {
   @Accessor("fogColorRed")
   float aetheris$fogRed();

   @Accessor("fogColorGreen")
   float aetheris$fogGreen();

   @Accessor("fogColorBlue")
   float aetheris$fogBlue();
}
