package dev.aetheris.mc189.mixin;

import dev.aetheris.core.SessionArgs;
import dev.aetheris.replay.StartRequest;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import net.minecraft.client.main.Main;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({Main.class})
abstract class SessionArgsMixin {
   @ModifyVariable(
      method = {"main"},
      at = {@At("HEAD")},
      argsOnly = true,
      remap = false,
      require = 1
   )
   private static String[] aetheris$session(String[] args) {
      args = StartRequest.take(args);
      return SessionArgs.resolve(args, new FileInputStream(FileDescriptor.in), 3000L, LogManager.getLogger("aetheris")::warn);
   }
}
