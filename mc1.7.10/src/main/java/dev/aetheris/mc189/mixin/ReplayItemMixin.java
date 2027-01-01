package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_97929192;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_35412243.class})
public abstract class ReplayItemMixin {
   @Shadow
   private Minecraft f_80252110;

   @WrapMethod(
      method = {"updateEquippedItem"}
   )
   private void aetheris$replayItem(Operation<Void> original) {
      if (Replay.handTick() instanceof C_97929192 other) {
         C_97929192 var7 = this.f_80252110.f_28396371;
         this.f_80252110.f_28396371 = other;

         try {
            original.call();
         } finally {
            this.f_80252110.f_28396371 = var7;
         }
      } else {
         original.call();
      }
   }
}
