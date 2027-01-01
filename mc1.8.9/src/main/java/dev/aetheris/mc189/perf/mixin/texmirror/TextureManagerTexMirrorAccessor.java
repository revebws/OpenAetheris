package dev.aetheris.mc189.perf.mixin.texmirror;

import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_82920792.class})
public interface TextureManagerTexMirrorAccessor {
   @Accessor("mapTextureObjects")
   Map<C_22168528, C_65241354> aetheris$texMirrorTextures();
}
