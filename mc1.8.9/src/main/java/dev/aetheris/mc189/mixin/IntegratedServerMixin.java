package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.world.ExitSave;
import dev.aetheris.mc189.world.ServerWait;
import java.util.concurrent.Future;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_29144146.class})
public abstract class IntegratedServerMixin implements ExitSave.World {
   @Inject(
      method = {"initiateShutdown"},
      at = {@At("HEAD")}
   )
   private void aetheris$stopping(CallbackInfo ci) {
      ExitSave.GAME.stopping(this);
   }

   @WrapOperation(
      method = {"initiateShutdown"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/google/common/util/concurrent/Futures;getUnchecked(Ljava/util/concurrent/Future;)Ljava/lang/Object;",
         remap = false
      )}
   )
   private Object aetheris$waitWhileRunning(Future<?> task, Operation<Object> original) {
      MinecraftServer server = (MinecraftServer)(Object)this;
      return ServerWait.result(task, () -> ServerWait.over(server) || ExitSave.GAME.logoutOver());
   }

   @Override
   public Thread aetheris$thread() {
      return ((MinecraftServerAccessor)this).aetheris$serverThread();
   }

   @Override
   public boolean aetheris$open() {
      MinecraftServer server = (MinecraftServer)(Object)this;
      return server.m_43956670() && server.m_12535660();
   }

   @Override
   public boolean aetheris$saving() {
      return ((MinecraftServer)(Object)this).m_22559215();
   }

   @Override
   public long aetheris$silentMs() {
      return MinecraftServer.m_74006580() - ((MinecraftServerAccessor)this).aetheris$currentTime();
   }

   @Override
   public void aetheris$stop() {
      ((MinecraftServer)(Object)this).m_68213073();
   }
}
