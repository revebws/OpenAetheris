package dev.aetheris.mc189.perf.mixin.nativemesh;

import net.minecraft.unmapped.C_57103744;
import net.minecraft.unmapped.C_72211503;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_57103744.class})
public interface BlockRendererDispatcherNativeMeshAccessor {
   @Accessor("fluidRenderer")
   C_72211503 aetheris$fluidRenderer();
}
