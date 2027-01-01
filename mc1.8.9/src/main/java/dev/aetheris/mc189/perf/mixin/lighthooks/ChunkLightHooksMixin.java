package dev.aetheris.mc189.perf.mixin.lighthooks;

import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_92766678;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_14917579.class})
public abstract class ChunkLightHooksMixin {
   @Shadow
   public abstract int m_47480762(C_92766678 var1, C_32594356 var2);

   @Shadow
   public abstract int m_87988310(C_32594356 var1, int var2);
}
