package dev.aetheris.mc189.perf.mixin.lighthooks;

import net.minecraft.unmapped.C_66617355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_66617355.class})
public abstract class NibbleArrayLightHooksMixin {
   @Shadow
   public abstract int m_48565066(int var1, int var2, int var3);

   @Shadow
   public abstract int m_53484145(int var1);
}
