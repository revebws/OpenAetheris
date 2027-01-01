package dev.aetheris.mc189.perf.mixin.arcentity;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_53593123.class})
public interface RenderArcEntityInvoker {
   @Invoker("canRenderName")
   boolean aetheris$arcCanRenderName(C_42232651 var1);

   @Accessor("shadowSize")
   float aetheris$arcShadowSize();

   @Accessor("shadowSize")
   void aetheris$arcSetShadowSize(float var1);

   @Accessor("shadowOpaque")
   float aetheris$arcShadowOpaque();
}
