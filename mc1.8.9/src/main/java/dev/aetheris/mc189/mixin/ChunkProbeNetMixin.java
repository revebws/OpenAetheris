package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.bench.ChunkLoadProbe;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_96114107;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class ChunkProbeNetMixin {
   @Inject(
      method = {"handleChunkData"},
      at = {@At("HEAD")}
   )
   private void aetheris$chunkDataHead(C_62858513 packet, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.packetHead();
      }
   }

   @Inject(
      method = {"handleChunkData"},
      at = {@At("RETURN")}
   )
   private void aetheris$chunkData(C_62858513 packet, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         boolean full = packet.m_66605964();
         int size = packet.m_60153920();
         ChunkLoadProbe.packetColumn(packet.m_57439980(), packet.m_99922600(), full && size > 0, full && size == 0);
         ChunkLoadProbe.packetReturn();
      }
   }

   @Inject(
      method = {"handleMapChunkBulk"},
      at = {@At("HEAD")}
   )
   private void aetheris$bulkHead(C_96114107 packet, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.packetHead();
      }
   }

   @Inject(
      method = {"handleMapChunkBulk"},
      at = {@At("RETURN")}
   )
   private void aetheris$bulk(C_96114107 packet, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         int i = 0;

         for (int n = packet.m_32243293(); i < n; i++) {
            ChunkLoadProbe.packetColumn(packet.m_08161416(i), packet.m_12740538(i), true, false);
         }

         ChunkLoadProbe.packetReturn();
      }
   }

   @Inject(
      method = {"handleJoinGame"},
      at = {@At("RETURN")}
   )
   private void aetheris$joined(C_47909326 packet, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.joinGame();
      }
   }

   @Inject(
      method = {"handlePlayerPosLook"},
      at = {@At("RETURN")}
   )
   private void aetheris$posLook(C_24866764 packet, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.positionPacket();
      }
   }
}
