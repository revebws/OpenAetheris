package dev.aetheris.mc189.perf.mixin.terrainwalk;

import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_61390454.class})
public interface ViewFrustumTerrainWalkInvoker {
   @Invoker("getRenderChunk")
   C_68333747 aetheris$walkRenderChunk(C_32594356 var1);
}
