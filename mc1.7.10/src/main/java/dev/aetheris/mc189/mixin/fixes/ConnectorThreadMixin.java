package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.CancelledConnection;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   targets = {"net.minecraft.client.gui.screen.menu.multiplayer.ConnectScreen__04471202"}
)
public abstract class ConnectorThreadMixin {
   @Shadow
   @Final
   private C_43496149 f_42681527;

   @WrapOperation(
      method = {"run"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/NetworkManager;setNetHandler(Lnet/minecraft/network/INetHandler;)V"
      )}
   )
   private void aetheris$stop(C_05587068 connection, C_10918870 handler, Operation<Void> original) {
      original.call(connection, handler);
      if (((ConnectingAccessor)this.f_42681527).aetheris$cancelled()) {
         CancelledConnection.close(connection);
      }
   }

   @WrapOperation(
      method = {"run"},
      expect = 2,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V"
      )}
   )
   private void aetheris$onClientThread(Minecraft mc, C_85740840 screen, Operation<Void> original) {
      mc.m_78135006(() -> {
         if (!((ConnectingAccessor)this.f_42681527).aetheris$cancelled()) {
            original.call(mc, screen);
         }
      });
   }
}
