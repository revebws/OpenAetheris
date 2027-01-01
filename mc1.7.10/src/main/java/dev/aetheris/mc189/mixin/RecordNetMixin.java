package dev.aetheris.mc189.mixin;

import dev.aetheris.mc1710.PacketWire;
import dev.aetheris.mc189.replay.Recorder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import net.minecraft.unmapped.C_35260063;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_35260063.class})
public abstract class RecordNetMixin {
   @Inject(
      method = {"decode"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordBytes(ChannelHandlerContext ctx, ByteBuf in, List<Object> out, CallbackInfo ci) {
      Recorder.decoding(in);
   }

   @ModifyArg(
      method = {"decode"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;add(Ljava/lang/Object;)Z"
      )}
   )
   private Object aetheris$keepBytes(Object packet) {
      byte[] wire = Recorder.takeWire();
      if (wire != null && packet instanceof PacketWire keeps) {
         keeps.aetheris$wire(wire);
      }

      return packet;
   }
}
