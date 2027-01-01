package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.BrokenPackets;
import java.util.UUID;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_34303511;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class BrokenPacketsMixin {
   private static final String ON_CLIENT_THREAD = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V";
   @Shadow
   private C_34399650 f_05199510;

   @Shadow
   public abstract C_97147141 m_00890679(UUID var1);

   @Inject(
      method = {"handleTeams"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V",
         shift = Shift.AFTER
      )},
      cancellable = true
   )
   private void aetheris$teams(C_05062620 packet, CallbackInfo ci) {
      if (BrokenPackets.teams(this.f_05199510.m_63054104(), packet)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"handleScoreboardObjective"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V",
         shift = Shift.AFTER
      )},
      cancellable = true
   )
   private void aetheris$objective(C_34303511 packet, CallbackInfo ci) {
      if (BrokenPackets.objective(this.f_05199510.m_63054104(), packet)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"handleSpawnPlayer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V",
         shift = Shift.AFTER
      )},
      cancellable = true
   )
   private void aetheris$spawnPlayer(C_18608044 packet, CallbackInfo ci) {
      if (this.m_00890679(packet.m_88852035()) == null) {
         ci.cancel();
      }
   }
}
