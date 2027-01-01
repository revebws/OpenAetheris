package dev.aetheris.mc189.perf.mixin.diagtick;

import dev.aetheris.mc189.diag.TickCost;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_34399650.class})
public abstract class WorldClientTickCostMixin {
   @Unique
   private long aetheris$updateBlocksStart;
   @Unique
   private long aetheris$worldStart;
   @Unique
   private long aetheris$fogStart;

   @Inject(
      method = {"updateBlocks"},
      at = {@At("HEAD")}
   )
   private void aetheris$updateBlocksCostStart(CallbackInfo ci) {
      this.aetheris$updateBlocksStart = TickCost.begin();
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void aetheris$worldCostStart(CallbackInfo ci) {
      this.aetheris$worldStart = TickCost.begin();
   }

   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   private void aetheris$worldCostEnd(CallbackInfo ci) {
      TickCost.end(TickCost.Item.WORLD, this.aetheris$worldStart);
   }

   @Inject(
      method = {"doVoidFogParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$fogCostStart(CallbackInfo ci) {
      this.aetheris$fogStart = TickCost.begin();
   }

   @Inject(
      method = {"doVoidFogParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$fogCostEnd(CallbackInfo ci) {
      TickCost.end(TickCost.Item.FOG, this.aetheris$fogStart);
   }

   @Inject(
      method = {"updateBlocks"},
      at = {@At("RETURN")}
   )
   private void aetheris$updateBlocksCostEnd(CallbackInfo ci) {
      TickCost.end(TickCost.Item.UPDATE_BLOCKS, this.aetheris$updateBlocksStart);
   }
}
