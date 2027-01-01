package dev.aetheris.mc189.perf.mixin.particleplayer;

import dev.aetheris.mc189.perf.particle.ParticlePlayers;
import net.minecraft.unmapped.C_36959400;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_36959400.class})
public abstract class EntityCloudFXParticlePlayerMixin {
   @Redirect(
      method = {"onUpdate"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getClosestPlayerToEntity(Lnet/minecraft/entity/Entity;D)Lnet/minecraft/entity/player/EntityPlayer;"
      )}
   )
   private C_40996800 aetheris$closestPlayer(C_64041439 world, C_42232651 self, double distance) {
      return ParticlePlayers.closest(world, self, distance);
   }
}
