package dev.aetheris.mc189.perf.mixin.arcentity;

import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_84615110.class})
public interface RenderItemArcEntityInvoker {
   @Invoker("renderEffect")
   void aetheris$arcRenderEffect(C_41102159 var1);
}
