package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.BossBarTime;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_97866173.class})
public abstract class BossBarTimeMixin {
   @WrapOperation(
      method = {"renderBossHealth"},
      at = {@At(
         value = "FIELD",
         opcode = 179,
         target = "Lnet/minecraft/entity/boss/BossStatus;statusBarTime:I"
      )}
   )
   private void aetheris$byTheClock(int lessOne, Operation<Void> store) {
      store.call(lessOne + 1 - BossBarTime.passed());
   }
}
