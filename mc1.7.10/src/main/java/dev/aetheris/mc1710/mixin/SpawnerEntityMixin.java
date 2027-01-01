package dev.aetheris.mc1710.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57523413;
import net.minecraft.unmapped.C_71700262;
import net.minecraft.unmapped.C_99795455;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_99795455.class})
abstract class SpawnerEntityMixin {
   @WrapOperation(
      method = {"m_86950156"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;spawnNewEntity(Lnet/minecraft/entity/Entity;)Lnet/minecraft/entity/Entity;"
      )}
   )
   private C_42232651 aetheris$drawable(C_99795455 spawner, C_42232651 entity, Operation<C_42232651> original) {
      if (entity == null) {
         return null;
      } else {
         try {
            C_42232651 shown = original.call(spawner, entity);
            if (!(shown instanceof C_57523413 painting && painting.f_70943761 == null)) {
               return shown;
            }
         } catch (RuntimeException var6) {
         }

         C_42232651 nothing = new C_71700262(entity.f_94306729);
         nothing.m_73397844(true);
         return nothing;
      }
   }
}
