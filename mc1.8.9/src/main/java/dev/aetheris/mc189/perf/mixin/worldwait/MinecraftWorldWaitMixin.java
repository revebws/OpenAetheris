package dev.aetheris.mc189.perf.mixin.worldwait;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class MinecraftWorldWaitMixin {
   private static final long STEP_MS = 4L;
   @Shadow
   private C_29144146 f_54883745;

   @WrapOperation(
      method = {"launchIntegratedServer"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Thread;sleep(J)V",
         remap = false
      )}
   )
   private void aetheris$sleepUntilItRuns(long millis, Operation<Void> sleep) {
      long end = System.nanoTime() + millis * 1000000L;
      long left = millis;

      do {
         sleep.call(Math.min(left, 4L));
         left = (end - System.nanoTime()) / 1000000L;
      } while (left > 0L && !this.f_54883745.m_71775254() && !this.f_54883745.m_22559215());
   }
}
