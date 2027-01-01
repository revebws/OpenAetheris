package dev.aetheris.mc189.perf.mixin.nativemesh;

import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_78125257.class})
public interface CompiledChunkNativeMeshInvoker {
   @Invoker("setLayerUsed")
   void aetheris$setLayerUsed(C_77523700 var1);
}
