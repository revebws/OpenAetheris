package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.BrokenPackets;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_34303511;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class BrokenPacketsMixin {
   @Shadow
   private C_34399650 f_05199510;

   @Inject(
      method = {"handleTeams"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$teams(C_05062620 packet, CallbackInfo ci) {
      if (BrokenPackets.teams(this.f_05199510.m_63054104(), packet)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"handleScoreboardObjective"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$objective(C_34303511 packet, CallbackInfo ci) {
      if (BrokenPackets.objective(this.f_05199510.m_63054104(), packet)) {
         ci.cancel();
      }
   }
}
