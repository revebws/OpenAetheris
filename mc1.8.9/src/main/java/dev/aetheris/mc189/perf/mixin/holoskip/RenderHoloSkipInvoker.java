package dev.aetheris.mc189.perf.mixin.holoskip;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_53593123.class})
public interface RenderHoloSkipInvoker {
   @Invoker("renderName")
   void aetheris$holoName(C_42232651 var1, double var2, double var4, double var6);
}
