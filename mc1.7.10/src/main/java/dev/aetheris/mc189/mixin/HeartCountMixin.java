package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.net.ServerNumbers;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_97866173.class})
public abstract class HeartCountMixin {
   @ModifyExpressionValue(
      method = {"renderPlayerStats"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getAbsorptionAmount()F"
      )}
   )
   private float aetheris$onScreen(float health) {
      return ServerNumbers.absorption(health);
   }
}
