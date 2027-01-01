package dev.aetheris.mc189.mixin;

import com.google.common.util.concurrent.ListenableFuture;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.arc.ScenePackets;
import dev.aetheris.mc189.arc.TickScene;
import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05113611;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_64074579;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_64074579.class})
public abstract class RecordPacketMixin {
   @WrapOperation(
      method = {"checkThreadAndEnqueue"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/IThreadListener;addScheduledTask(Ljava/lang/Runnable;)Lcom/google/common/util/concurrent/ListenableFuture;"
      )}
   )
   private static ListenableFuture<Object> aetheris$recordPacket(
      C_05113611 listener, Runnable task, Operation<ListenableFuture<Object>> original, C_03562565<?> packet, C_10918870 handler, C_05113611 same
   ) {
      if (TickScene.ON && handler instanceof C_88014908) {
         task = ScenePackets.wrap(packet, task);
      }

      return original.call(listener, Recorder.wrap(packet, handler, listener instanceof Minecraft, task));
   }
}
