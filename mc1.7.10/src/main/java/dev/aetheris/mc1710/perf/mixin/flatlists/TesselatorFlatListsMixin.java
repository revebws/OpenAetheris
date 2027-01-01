package dev.aetheris.mc1710.perf.mixin.flatlists;

import dev.aetheris.mc1710.perf.flat.FlatLists;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_96603444.class})
public abstract class TesselatorFlatListsMixin {
   @Shadow
   private int[] f_96386002;
   @Shadow
   private int f_42570949;
   @Shadow
   private boolean f_77691455;

   @Inject(
      method = {"draw"},
      at = {@At("HEAD")}
   )
   private void aetheris$bake(CallbackInfoReturnable<Integer> cir) {
      if (FlatLists.active && this.f_77691455 && this.f_42570949 > 0) {
         FlatLists.bake(this.f_96386002, this.f_42570949);
      }
   }
}
