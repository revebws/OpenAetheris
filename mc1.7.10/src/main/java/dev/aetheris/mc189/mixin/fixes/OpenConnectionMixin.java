package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.OpenConnection;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import net.minecraft.unmapped.C_05587068;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_05587068.class})
public abstract class OpenConnectionMixin {
   @WrapOperation(
      method = {"createNetworkManagerAndConnect"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Lio/netty/bootstrap/Bootstrap;connect(Ljava/net/InetAddress;I)Lio/netty/channel/ChannelFuture;"
      )}
   )
   private static ChannelFuture aetheris$connect(Bootstrap how, InetAddress server, int port, Operation<ChannelFuture> original) {
      return OpenConnection.connect(how, new InetSocketAddress(server, port));
   }
}
