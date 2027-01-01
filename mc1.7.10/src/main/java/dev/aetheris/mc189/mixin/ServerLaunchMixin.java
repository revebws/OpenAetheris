package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Reconnect;
import dev.aetheris.mc189.features.Servers;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_91543234;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_43496149.class})
public abstract class ServerLaunchMixin {
   @Inject(
      method = {"<init>(Lnet/minecraft/client/gui/GuiScreen;Lnet/minecraft/client/Minecraft;Ljava/lang/String;I)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$rememberServer(C_85740840 parent, Minecraft mc, String host, int port, CallbackInfo ci) {
      String address = Servers.address(host, port);
      mc.m_23936764(new C_91543234(address, address, false));
      Reconnect.connecting(mc.m_73689431());
   }

   @Inject(
      method = {"<init>(Lnet/minecraft/client/gui/GuiScreen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/ServerData;)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$forReconnect(C_85740840 parent, Minecraft mc, C_91543234 server, CallbackInfo ci) {
      Reconnect.connecting(server);
   }
}
