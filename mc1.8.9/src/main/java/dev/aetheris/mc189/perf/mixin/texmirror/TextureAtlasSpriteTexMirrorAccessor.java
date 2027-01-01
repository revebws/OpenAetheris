package dev.aetheris.mc189.perf.mixin.texmirror;

import net.minecraft.unmapped.C_08507682;
import net.minecraft.unmapped.C_74688326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_74688326.class})
public interface TextureAtlasSpriteTexMirrorAccessor {
   @Accessor("frameCounter")
   int aetheris$texMirrorFrameCounter();

   @Accessor("tickCounter")
   int aetheris$texMirrorTickCounter();

   @Accessor("animationMetadata")
   C_08507682 aetheris$texMirrorAnimation();

   @Accessor("interpolatedFrameData")
   int[][] aetheris$texMirrorInterpolated();
}
