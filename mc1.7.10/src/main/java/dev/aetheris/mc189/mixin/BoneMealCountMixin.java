package dev.aetheris.mc189.mixin;

import dev.aetheris.net.ServerNumbers;
import net.minecraft.unmapped.C_75630531;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_75630531.class})
public abstract class BoneMealCountMixin {
   @ModifyVariable(
      method = {"spawnBonemealParticles"},
      at = {@At("HEAD")},
      argsOnly = true,
      index = 4
   )
   private static int aetheris$count(int count) {
      return ServerNumbers.particles(count);
   }
}
