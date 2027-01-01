package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.HitParticles;
import dev.aetheris.module.ParticlesModule;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_42232651.class})
public abstract class OwnMovementParticlesMixin {
   @WrapWithCondition(
      method = {"handleWaterMovement", "onEntityUpdate"},
      expect = 3,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;spawnParticle(Ljava/lang/String;DDDDDD)V"
      )}
   )
   private boolean aetheris$movement(C_64041439 world, String type, double x, double y, double z, double dx, double dy, double dz) {
      return HitParticles.shown((C_42232651)(Object)this, ParticlesModule.Own.MOVEMENT);
   }
}
