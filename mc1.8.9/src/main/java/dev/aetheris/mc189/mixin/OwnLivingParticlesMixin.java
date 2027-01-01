package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.HitParticles;
import dev.aetheris.module.ParticlesModule;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_74425583.class})
public abstract class OwnLivingParticlesMixin {
   @WrapWithCondition(
      method = {"onEntityUpdate"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V"
      )}
   )
   private boolean aetheris$bubbles(C_64041439 world, C_53395757 type, double x, double y, double z, double dx, double dy, double dz, int[] arguments) {
      return HitParticles.shown((C_42232651)(Object)this, ParticlesModule.Own.MOVEMENT);
   }

   @WrapWithCondition(
      method = {"updatePotionEffects"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V"
      )}
   )
   private boolean aetheris$potions(C_64041439 world, C_53395757 type, double x, double y, double z, double dx, double dy, double dz, int[] arguments) {
      return HitParticles.shown((C_42232651)(Object)this, ParticlesModule.Own.POTIONS);
   }

   @WrapWithCondition(
      method = {"renderBrokenItemStack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V"
      )}
   )
   private boolean aetheris$broken(C_64041439 world, C_53395757 type, double x, double y, double z, double dx, double dy, double dz, int[] arguments) {
      return HitParticles.shown((C_42232651)(Object)this, ParticlesModule.Own.EATING);
   }
}
