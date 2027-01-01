package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.HitParticles;
import dev.aetheris.module.ParticlesModule;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_60676429;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_60676429.class})
public abstract class OwnHitParticlesMixin {
   @Shadow
   private C_42232651 f_73837447;

   @WrapWithCondition(
      method = {"onUpdate"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;ZDDDDDD[I)V"
      )}
   )
   private boolean aetheris$hits(C_64041439 world, C_53395757 type, boolean far, double x, double y, double z, double dx, double dy, double dz, int[] arguments) {
      return type != C_53395757.f_80134774 && type != C_53395757.f_15037322 || HitParticles.shown(this.f_73837447, ParticlesModule.Own.HITS);
   }
}
