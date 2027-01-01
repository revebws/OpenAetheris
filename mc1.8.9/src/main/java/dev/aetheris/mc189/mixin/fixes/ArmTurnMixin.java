package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.ArmTurn;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_88014908.class})
public abstract class ArmTurnMixin {
   @WrapOperation(
      method = {"handlePlayerPosLook"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/EntityPlayer;setPositionAndRotation(DDDFF)V"
      )}
   )
   private void aetheris$armToo(C_40996800 player, double x, double y, double z, float yaw, float pitch, Operation<Void> original) {
      float yawBefore = player.f_80130373;
      float pitchBefore = player.f_03549461;
      original.call(player, x, y, z, yaw, pitch);
      if (player instanceof C_57778754 self) {
         ArmTurn.turned(self, yawBefore, pitchBefore);
      }
   }
}
