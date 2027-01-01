package dev.aetheris.mc189.perf.mixin.texmirror;

import java.util.List;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_83717615.class})
public interface TextureMapTexMirrorAccessor {
   @Accessor("listAnimatedSprites")
   List<C_74688326> aetheris$texMirrorAnimated();
}
