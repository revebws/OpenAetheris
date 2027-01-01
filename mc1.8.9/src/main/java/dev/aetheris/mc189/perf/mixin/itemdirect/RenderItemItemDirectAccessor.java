package dev.aetheris.mc189.perf.mixin.itemdirect;

import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_84615110.class})
public interface RenderItemItemDirectAccessor {
   @Accessor("textureManager")
   C_82920792 aetheris$itemDirectTextures();
}
