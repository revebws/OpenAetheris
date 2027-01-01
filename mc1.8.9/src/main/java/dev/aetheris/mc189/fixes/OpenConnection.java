package dev.aetheris.mc189.fixes;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelPromise;
import java.net.InetSocketAddress;

public final class OpenConnection {
   private OpenConnection() {
   }

   public static ChannelFuture connect(Bootstrap how, InetSocketAddress server) {
      ChannelFuture registered = how.register();
      Channel channel = registered.channel();
      ChannelPromise connected = channel.newPromise();
      registered.addListener(done -> {
         if (done.isSuccess()) {
            channel.connect(server, connected).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
         } else {
            connected.setFailure(done.cause());
         }
      });
      return connected;
   }
}
