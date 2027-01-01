package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.bench.BiomeStress;
import net.minecraft.unmapped.C_06820746;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_28112798;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_28112798.class})
public abstract class WorldChunkManagerBiomeCacheMixin {
   @WrapOperation(
      method = {"getBiomeGenerator(Lnet/minecraft/util/BlockPos;Lnet/minecraft/world/biome/BiomeGenBase;)Lnet/minecraft/world/biome/BiomeGenBase;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/BiomeCache;m_59318782(IILnet/minecraft/world/biome/BiomeGenBase;)Lnet/minecraft/world/biome/BiomeGenBase;"
      )}
   )
   private C_28105876 aetheris$lockedBiome(C_06820746 cache, int x, int z, C_28105876 fallback, Operation<C_28105876> original) {
      if (BiomeStress.ON) {
         return this.aetheris$diagBiome(cache, x, z, fallback, original);
      } else {
         synchronized (cache) {
            return original.call(cache, x, z, fallback);
         }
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
      if (BiomeStress.ON) {
         return this.aetheris$diagBiomes(cache, x, z, original);
      } else {
         synchronized (cache) {
            return original.call(cache, x, z);
         }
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
      if (BiomeStress.UNLOCKED) {
         original.call(cache);
      } else {
         synchronized (cache) {
            original.call(cache);
         }
      }
   }

   @Unique
   private C_28105876 aetheris$diagBiome(C_06820746 cache, int x, int z, C_28105876 fallback, Operation<C_28105876> original) {
      boolean counted = BiomeStress.COUNT && BiomeStress.enter((C_28112798)(Object)this);

      C_28105876 var8;
      try {
         if (BiomeStress.UNLOCKED) {
            return original.call(cache, x, z, fallback);
         }

         synchronized (cache) {
            var8 = original.call(cache, x, z, fallback);
         }
      } finally {
         if (counted) {
            BiomeStress.exit();
         }
      }

      return var8;
   }

   @Unique
   private C_28105876[] aetheris$diagBiomes(C_06820746 cache, int x, int z, Operation<C_28105876[]> original) {
      boolean counted = BiomeStress.COUNT && BiomeStress.enter((C_28112798)(Object)this);

      C_28105876[] var7;
      try {
         if (BiomeStress.UNLOCKED) {
            return original.call(cache, x, z);
         }

         synchronized (cache) {
            var7 = original.call(cache, x, z);
         }
      } finally {
         if (counted) {
            BiomeStress.exit();
         }
      }

      return var7;
   }
}
