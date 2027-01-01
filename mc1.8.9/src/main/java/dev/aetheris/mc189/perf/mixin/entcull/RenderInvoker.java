package dev.aetheris.mc189.perf.mixin.entcull;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_53593123.class})
public interface RenderInvoker {
   @Invoker("canRenderName")
   boolean aetheris$canRenderName(C_42232651 var1);

   @Invoker("renderName")
   void aetheris$renderName(C_42232651 var1, double var2, double var4, double var6);
}
