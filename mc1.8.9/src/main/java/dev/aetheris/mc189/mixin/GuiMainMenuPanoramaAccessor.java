package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_95462098;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_95462098.class})
public interface GuiMainMenuPanoramaAccessor {
   @Invoker("renderSkybox")
   void aetheris$renderSkybox(int var1, int var2, float var3);

   @Accessor("panoramaTimer")
   int aetheris$getPanoramaTimer();

   @Accessor("panoramaTimer")
   void aetheris$setPanoramaTimer(int var1);
}
