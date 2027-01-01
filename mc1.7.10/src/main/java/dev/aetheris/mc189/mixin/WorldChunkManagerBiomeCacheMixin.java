package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_06820746;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_28112798;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_28112798.class})
public abstract class WorldChunkManagerBiomeCacheMixin {
   @WrapOperation(
      method = {"getBiomeGenerator(II)Lnet/minecraft/world/biome/BiomeGenBase;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/BiomeCache;m_59318782(II)Lnet/minecraft/world/biome/BiomeGenBase;"
      )}
   )
   private C_28105876 aetheris$lockedBiome(C_06820746 cache, int x, int z, Operation<C_28105876> original) {
      synchronized (cache) {
         return original.call(cache, x, z);
      }
   }

   @WrapOperation(
      method = {"getBiomeGenAt([Lnet/minecraft/world/biome/BiomeGenBase;IIIIZ)[Lnet/minecraft/world/biome/BiomeGenBase;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/BiomeCache;getCachedBiomes(II)[Lnet/minecraft/world/biome/BiomeGenBase;"
      )}
   )
   private C_28105876[] aetheris$lockedBiomes(C_06820746 cache, int x, int z, Operation<C_28105876[]> original) {
      synchronized (cache) {
         return original.call(cache, x, z);
      }
   }

   @WrapOperation(
      method = {"cleanupCache"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/BiomeCache;cleanupCache()V"
      )}
   )
   private void aetheris$lockedCleanup(C_06820746 cache, Operation<Void> original) {
      synchronized (cache) {
         original.call(cache);
      }
   }
}
