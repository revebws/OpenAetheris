package dev.aetheris.mc189.perf.mixin.arcentity;

import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_92437228;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_67186370.class})
public interface ModelBoxAccessor {
   @Accessor("quadList")
   C_92437228[] aetheris$quads();
}
