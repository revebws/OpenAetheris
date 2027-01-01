package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.bench.BiomeStress;
import net.minecraft.unmapped.C_06820746;
import net.minecraft.unmapped.C_28112798;
import net.minecraft.unmapped.C_06820746.C_01737686;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_06820746.class})
public abstract class BiomeCacheStressMixin {
   @Shadow
   @Final
   private C_28112798 f_77656549;

   @Inject(
      method = {"getBiomeCacheBlock"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;add(Ljava/lang/Object;)Z"
      )}
   )
   private void aetheris$miss(int x, int z, CallbackInfoReturnable<C_01737686> cir) {
      if (BiomeStress.COUNT) {
         BiomeStress.miss(this.f_77656549);
      }
   }
}
