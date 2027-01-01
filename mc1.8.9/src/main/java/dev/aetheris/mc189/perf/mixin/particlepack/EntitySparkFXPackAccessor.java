package dev.aetheris.mc189.perf.mixin.particlepack;

import net.minecraft.unmapped.C_28393265.C_68080401;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_68080401.class})
public interface EntitySparkFXPackAccessor {
   @Accessor("twinkle")
   boolean aetheris$packTwinkle();
}
