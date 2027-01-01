package dev.aetheris.mc189.perf.mixin.lighthooks;

import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_42232651.class})
public abstract class EntityLightHooksMixin {
   @Shadow
   public abstract int m_81920515(float var1);
}
