package dev.aetheris.mc189.perf.mixin.arc;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_23014920.class})
public interface ArcFontRendererAccessor {
   @Accessor("charWidth")
   int[] aetheris$arcCharWidth();

   @Accessor("locationFontTexture")
   C_22168528 aetheris$arcFontTexture();
}
