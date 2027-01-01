package dev.aetheris.mc189.perf.mixin.wholequads;

import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_78125257.class})
public interface CompiledChunkWholeQuadsInvoker {
   @Invoker("setLayerUsed")
   void aetheris$wholeQuadsUse(C_77523700 var1);

   @Accessor("layersUsed")
   boolean[] aetheris$wholeQuadsLayersUsed();
}
