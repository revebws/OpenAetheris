package dev.aetheris.mc189.perf.mixin.d3d11frame;

import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_66554568;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_03140863.class})
public interface EntityRendererD3d11FrameAccessor {
   @Invoker("updateFogColor")
   void aetheris$d3d11UpdateFogColor(float var1);

   @Invoker("updateLightmap")
   void aetheris$d3d11UpdateLightmap(float var1);

   @Accessor("lightmapTexture")
   C_66554568 aetheris$d3d11Lightmap();

   @Accessor("fogColorRed")
   float aetheris$d3d11FogRed();

   @Accessor("fogColorGreen")
   float aetheris$d3d11FogGreen();

   @Accessor("fogColorBlue")
   float aetheris$d3d11FogBlue();
}
