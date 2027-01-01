package dev.aetheris.mc189.perf.mixin.nativemesh;

import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_97027864;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_97027864.class})
public interface ChunkCacheNativeMeshAccessor {
   @Accessor("chunkArray")
   C_14917579[][] aetheris$chunkArray();

   @Accessor("chunkX")
   int aetheris$chunkX();

   @Accessor("chunkZ")
   int aetheris$chunkZ();

   @Accessor("worldObj")
   C_64041439 aetheris$world();
}
