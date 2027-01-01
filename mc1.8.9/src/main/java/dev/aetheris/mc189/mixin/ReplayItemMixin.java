package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_57778754;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_35412243.class})
public abstract class ReplayItemMixin {
   @Shadow
   @Final
   private Minecraft f_80252110;

   @WrapMethod(
      method = {"updateEquippedItem"}
   )
   private void aetheris$replayItem(Operation<Void> original) {
      C_57778754 other = Replay.handTick();
      if (other == null) {
         original.call();
      } else {
         C_57778754 own = this.f_80252110.f_28396371;
         this.f_80252110.f_28396371 = other;

         try {
            original.call();
         } finally {
            this.f_80252110.f_28396371 = own;
         }
      }
   }
}
