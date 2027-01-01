package dev.aetheris.mc189.perf.mixin.arcentity;

import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_66554568;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_03140863.class})
public interface EntityRendererArcEntityInvoker {
   @Invoker("setupCameraTransform")
   void aetheris$arcSetupCamera(float var1, int var2);

   @Invoker("setupFog")
   void aetheris$arcSetupFog(int var1, float var2);

   @Invoker("updateFogColor")
   void aetheris$arcUpdateFogColor(float var1);

   @Invoker("updateLightmap")
   void aetheris$arcUpdateLightmap(float var1);

   @Accessor("lightmapTexture")
   C_66554568 aetheris$arcLightmap();

   @Accessor("fogColorRed")
   float aetheris$arcFogRed();

   @Accessor("fogColorGreen")
   float aetheris$arcFogGreen();

   @Accessor("fogColorBlue")
   float aetheris$arcFogBlue();
}
