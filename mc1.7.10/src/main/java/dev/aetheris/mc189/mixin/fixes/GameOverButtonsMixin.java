package dev.aetheris.mc189.mixin.fixes;

import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_72377497.class})
public abstract class GameOverButtonsMixin extends C_85740840 {
   @Shadow
   private int f_21419621;

   @Inject(
      method = {"initGui"},
      at = {@At("TAIL")}
   )
   private void aetheris$stayEnabled(CallbackInfo ci) {
      if (this.f_21419621 >= 20) {
         for (C_85125467 button : (Iterable<C_85125467>)this.f_78519977) {
            button.f_89460239 = true;
         }
      }
   }
}
