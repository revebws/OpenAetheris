package dev.aetheris.mc189.perf.mixin.lighthooks;

import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_92766678;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_64041439.class})
public abstract class WorldLightHooksMixin {
   @Shadow
   public abstract int m_72193523(C_32594356 var1, int var2);

   @Shadow
   public abstract int m_72389648(C_92766678 var1, C_32594356 var2);

   @Shadow
   public abstract int m_15475075(C_92766678 var1, C_32594356 var2);

   @Shadow
   public abstract int m_71898872(C_32594356 var1);

   @Shadow
   public abstract int m_55892237(C_32594356 var1, boolean var2);

   @Shadow
   public abstract float m_80119644(C_32594356 var1);
}
