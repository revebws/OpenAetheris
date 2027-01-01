package dev.aetheris.mc189.world;

import com.google.common.util.concurrent.UncheckedExecutionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;

public final class ServerWait {
   private ServerWait() {
   }

   public static boolean over(MinecraftServer server) {
      return !server.m_12535660() || server.m_22559215();
   }

   public static Object result(Future<?> task, BooleanSupplier over) {
      boolean interrupted = false;

      try {
         while (true) {
            try {
               return task.get(20L, TimeUnit.MILLISECONDS);
            } catch (TimeoutException var10) {
               if (over.getAsBoolean()) {
                  return null;
               }
            } catch (InterruptedException var11) {
               interrupted = true;
            } catch (ExecutionException var12) {
               throw new UncheckedExecutionException(var12.getCause());
            }
         }
      } finally {
         if (interrupted) {
            Thread.currentThread().interrupt();
         }
      }
   }
}
