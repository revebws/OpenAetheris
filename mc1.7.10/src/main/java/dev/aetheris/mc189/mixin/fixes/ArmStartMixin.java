package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.ArmTurn;
import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_34267874.class})
public abstract class ArmStartMixin {
   @Inject(
      method = {"flipPlayer"},
      at = {@At("TAIL")}
   )
   private void aetheris$armToo(C_40996800 player, CallbackInfo ci) {
      if (player instanceof C_57778754 self) {
         ArmTurn.start(self);
      }
   }
}
