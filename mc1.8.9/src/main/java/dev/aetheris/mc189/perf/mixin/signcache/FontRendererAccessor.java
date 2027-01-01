package dev.aetheris.mc189.perf.mixin.signcache;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_23014920.class})
public interface FontRendererAccessor {
   @Accessor("locationFontTexture")
   C_22168528 aetheris$getFontTexture();
}
