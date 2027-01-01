package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_95503740;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_95503740.class})
public interface SoundHandlerAccessor {
   @Accessor("sndManager")
   C_03111506 aetheris$manager();
}
