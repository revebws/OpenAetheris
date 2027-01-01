package dev.aetheris.mc1710.mixin;

import java.util.List;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_24384787.class})
public interface SectionsAccessor {
   @Accessor("sortedChunks")
   C_68333747[] aetheris$sections();

   @Accessor("chunksToUpdate")
   List<C_68333747> aetheris$listed();

   @Accessor("frustumUpdatePosX")
   double aetheris$putX();

   @Accessor("frustumUpdatePosY")
   double aetheris$putY();

   @Accessor("frustumUpdatePosZ")
   double aetheris$putZ();

   @Accessor("frustumUpdatePosChunkX")
   int aetheris$putChunkX();

   @Accessor("frustumUpdatePosChunkY")
   int aetheris$putChunkY();

   @Accessor("frustumUpdatePosChunkZ")
   int aetheris$putChunkZ();

   @Invoker("sortChunks")
   void aetheris$put(int var1, int var2, int var3);
}
