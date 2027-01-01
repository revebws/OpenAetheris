package dev.aetheris.mc189.perf.mixin.d3d11frame;

import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_03140863.class})
public interface EntityRendererD3d11WorldAccessor {
   @Invoker("setupCameraTransform")
   void aetheris$d3d11SetupCamera(float var1, int var2);

   @Invoker("setupFog")
   void aetheris$d3d11SetupFog(int var1, float var2);

   @Accessor("frameCount")
   int aetheris$d3d11FrameCount();

   @Accessor("frameCount")
   void aetheris$d3d11SetFrameCount(int var1);
}
