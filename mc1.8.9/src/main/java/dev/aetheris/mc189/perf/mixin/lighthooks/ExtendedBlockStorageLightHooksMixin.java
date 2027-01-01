package dev.aetheris.mc189.perf.mixin.lighthooks;

import net.minecraft.unmapped.C_56057114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_56057114.class})
public abstract class ExtendedBlockStorageLightHooksMixin {
   @Shadow
   public abstract int m_36216340(int var1, int var2, int var3);

   @Shadow
   public abstract int m_76538626(int var1, int var2, int var3);
}
