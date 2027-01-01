package dev.aetheris.mc189.perf.mixin.lighthooks;

import net.minecraft.unmapped.C_40735137;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_40735137.class})
public abstract class TileEntityRangeHooksMixin {
   @Shadow
   public abstract double m_63676680();
}
