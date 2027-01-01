package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_74688326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_74688326.class})
public interface TextureAtlasSpriteAccessor {
   @Accessor("frameCounter")
   int aetheris$frameCounter();
}
