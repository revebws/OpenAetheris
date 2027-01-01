package dev.aetheris.mc189.perf.mixin.arcentity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.arc.EntityAbShot;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class MinecraftAbShotMixin {
   @ModifyExpressionValue(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Queue;isEmpty()Z"
      )}
   )
   private boolean aetheris$abHoldTasks(boolean empty) {
      return EntityAbShot.holdTasks || empty;
   }
}
