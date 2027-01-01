package dev.aetheris.mc189.perf.mixin.skinprefetch;

import java.io.File;
import net.minecraft.unmapped.C_30227151;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_30227151.class})
public interface SkinManagerAccessor {
   @Accessor("skinCacheDir")
   File aetheris$cacheDir();
}
