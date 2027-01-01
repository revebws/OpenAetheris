package dev.aetheris.mc189.perf.mixin.texmirror;

import net.minecraft.unmapped.C_52359403;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_52359403.class})
public interface AbstractTextureTexMirrorAccessor {
   @Accessor("glTextureId")
   int aetheris$texMirrorGlName();
}
