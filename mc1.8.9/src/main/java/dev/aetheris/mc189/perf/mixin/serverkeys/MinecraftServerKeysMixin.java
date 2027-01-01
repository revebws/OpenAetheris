package dev.aetheris.mc189.perf.mixin.serverkeys;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.aetheris.mc189.perf.boot.ServerKeys;
import java.security.KeyPair;
import java.util.concurrent.FutureTask;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({MinecraftServer.class})
public abstract class MinecraftServerKeysMixin {
   @ModifyReturnValue(
      method = {"getKeyPair"},
      at = {@At("RETURN")}
   )
   private KeyPair aetheris$keys(KeyPair own) {
      FutureTask<KeyPair> keys = own == null && this instanceof ServerKeys k ? k.aetheris$keys() : null;
      return keys == null ? own : ServerKeys.await(keys);
   }
}
