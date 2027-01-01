package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97929192;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_34267874.class})
public abstract class ReplayPlayerMixin {
   @Shadow
   @Final
   private Minecraft f_17565231;
   @Shadow
   @Final
   private C_88014908 f_01138942;

   @Inject(
      method = {"m_75725732"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$replayPlayer(C_64041439 world, C_00535600 stats, CallbackInfoReturnable<C_97929192> cir) {
      if (Replay.active()) {
         cir.setReturnValue((C_97929192)Replay.createPlayer(this.f_17565231, world, this.f_01138942, stats));
      }
   }
}
