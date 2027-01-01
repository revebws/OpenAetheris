package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Recorder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import net.minecraft.unmapped.C_35260063;
import net.minecraft.unmapped.C_35369014;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_35260063.class})
public abstract class RecordNetMixin {
   @Shadow
   @Final
   private C_35369014 f_72632731;

   @Inject(
      method = {"decode"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordBytes(ChannelHandlerContext ctx, ByteBuf in, List<Object> out, CallbackInfo ci) {
      if (this.f_72632731 == C_35369014.f_38007858) {
         Recorder.decoding(in);
      }
   }
}
