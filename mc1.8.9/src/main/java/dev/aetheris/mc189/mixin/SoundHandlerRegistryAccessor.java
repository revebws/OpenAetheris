package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_53363364;
import net.minecraft.unmapped.C_95503740;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_95503740.class})
public interface SoundHandlerRegistryAccessor {
   @Accessor("sndRegistry")
   C_53363364 aetheris$registry();
}
