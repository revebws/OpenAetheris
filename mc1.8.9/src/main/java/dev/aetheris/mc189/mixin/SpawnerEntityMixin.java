package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_49852638;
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
         target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;spawnNewEntity(Lnet/minecraft/entity/Entity;Z)Lnet/minecraft/entity/Entity;"
      )}
   )
   private C_42232651 aetheris$drawable(C_99795455 spawner, C_42232651 entity, boolean spawn, Operation<C_42232651> original) {
      try {
         C_42232651 shown = original.call(spawner, entity, spawn);
         if (!(shown instanceof C_49852638 hanging && hanging.f_86877075 == null)) {
            return shown;
         }
      } catch (RuntimeException var7) {
      }

      C_42232651 nothing = new C_71700262(entity.f_94306729);
      nothing.m_73397844(true);
      return nothing;
   }
}
