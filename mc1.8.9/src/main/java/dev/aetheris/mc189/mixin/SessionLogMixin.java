package dev.aetheris.mc189.mixin;

import dev.aetheris.core.SessionLog;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({Minecraft.class})
abstract class SessionLogMixin {
   @ModifyArg(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Lorg/apache/logging/log4j/Logger;info(Ljava/lang/String;)V"
      )}
   )
   private String aetheris$sessionLine(String message) {
      return SessionLog.withoutToken(message);
   }
}
