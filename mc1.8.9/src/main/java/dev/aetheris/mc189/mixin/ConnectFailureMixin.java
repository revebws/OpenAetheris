package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   targets = {"net.minecraft.client.multiplayer.GuiConnecting$1"}
)
abstract class ConnectFailureMixin {
   @WrapOperation(
      method = {"run"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V"
      )}
   )
   private void aetheris$afterTheScreen(Minecraft mc, C_85740840 failure, Operation<Void> original) {
      mc.m_78135006(() -> {
         if (mc.f_70816363 instanceof C_43496149) {
            original.call(mc, failure);
         }
      });
   }
}
