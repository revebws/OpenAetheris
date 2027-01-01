package dev.aetheris.mc189.perf.mixin.tebake;

import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_23014920.class})
public interface FontRendererTebakeAccessor {
   @Accessor("colorCode")
   int[] aetheris$colorCode();
}
