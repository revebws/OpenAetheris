package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.netty.buffer.ByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   targets = {"net.minecraft.client.network.MultiplayerServerListPinger__14188739__47393468"}
)
public abstract class OldPingAnswerMixin {
   @WrapOperation(
      method = {"channelActive"},
      at = {@At(
         value = "INVOKE",
         target = "Lio/netty/buffer/ByteBuf;release()Z",
         remap = false
      )},
      remap = false,
      require = 0
   )
   private boolean aetheris$sentIsReleased(ByteBuf sent, Operation<Boolean> original) {
      return false;
   }
}
