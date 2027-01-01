package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc1710.PacketWire;
import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_10918870;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_05587068.class})
public abstract class RecordPacketMixin {
   @WrapOperation(
      method = {"processReceivedPackets"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/Packet;processPacket(Lnet/minecraft/network/INetHandler;)V"
      )}
   )
   private void aetheris$recordPacket(C_03562565 packet, C_10918870 handler, Operation<Void> original) {
      Recorder.received(packet, ((PacketWire)packet).aetheris$wire(), handler, () -> original.call(packet, handler));
   }
}
