package dev.aetheris.mc189.perf.mixin.particlecollide;

import dev.aetheris.mc189.perf.particle.ParticleCollide;
import java.util.Collections;
import java.util.List;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {C_64041439.class},
   priority = 1100
)
public abstract class WorldParticleCollideMixin {
   @Redirect(
      method = {"getCollidingBoundingBoxes"},
      require = 0,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"
      )}
   )
   private List<C_42232651> aetheris$entitiesAround(C_64041439 w, C_42232651 mover, C_82690114 box) {
      return ParticleCollide.skip(w, mover) ? Collections.emptyList() : w.m_31939869(mover, box);
   }
}
