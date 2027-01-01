package dev.aetheris.mc189.perf.mixin.diagblockstates;

import dev.aetheris.mc189.perf.boot.BlockStates;
import net.minecraft.unmapped.C_06229646;
import net.minecraft.unmapped.C_35946071;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_06229646.class})
public abstract class BlockStateTimerMixin {
   @Inject(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Arrays;sort([Ljava/lang/Object;Ljava/util/Comparator;)V",
         remap = false
      )}
   )
   private void aetheris$start(C_81592558 block, C_35946071[] properties, CallbackInfo ci) {
      BlockStates.timerStart();
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void aetheris$end(C_81592558 block, C_35946071[] properties, CallbackInfo ci) {
      BlockStates.timerEnd(block, (C_06229646)(Object)this);
   }
}
