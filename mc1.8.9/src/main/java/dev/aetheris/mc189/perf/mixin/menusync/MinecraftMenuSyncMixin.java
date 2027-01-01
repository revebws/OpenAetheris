package dev.aetheris.mc189.perf.mixin.menusync;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.frame.FrameLimit;
import dev.aetheris.mc189.perf.frame.MenuSync;
import java.util.Queue;
import java.util.concurrent.FutureTask;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_67960412;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Minecraft.class})
public abstract class MinecraftMenuSyncMixin {
   @Shadow
   public C_34399650 f_26407825;
   @Shadow
   public C_85740840 f_70816363;
   @Shadow
   @Final
   private Queue<FutureTask<?>> f_48187382;

   @Redirect(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/Display;sync(I)V",
         remap = false
      )}
   )
   private void aetheris$sync(int fps) {
      if (this.f_26407825 == null) {
         MenuSync.sync(fps, this.f_48187382);
      } else {
         FrameLimit.sync(fps);
      }
   }

   @WrapOperation(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Queue;isEmpty()Z",
         remap = false
      )}
   )
   private boolean aetheris$rest(Queue<?> tasks, Operation<Boolean> original) {
      boolean empty = original.call(tasks);
      return empty && this.f_70816363 instanceof C_67960412 ? MenuSync.rest(tasks, this.f_70816363) : empty;
   }
}
