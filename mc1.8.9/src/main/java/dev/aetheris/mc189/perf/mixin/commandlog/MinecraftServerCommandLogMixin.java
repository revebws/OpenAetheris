package dev.aetheris.mc189.perf.mixin.commandlog;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.server.CommandLog;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({MinecraftServer.class})
public abstract class MinecraftServerCommandLogMixin {
   @WrapOperation(
      method = {"addChatMessage"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/apache/logging/log4j/Logger;info(Ljava/lang/String;)V",
         remap = false
      )}
   )
   private void aetheris$later(Logger logger, String text, Operation<Void> original) {
      if (!CommandLog.later(logger, text)) {
         original.call(logger, text);
      }
   }
}
