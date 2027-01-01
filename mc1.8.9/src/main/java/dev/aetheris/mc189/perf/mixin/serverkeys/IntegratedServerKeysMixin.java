package dev.aetheris.mc189.perf.mixin.serverkeys;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.boot.ServerKeys;
import java.security.KeyPair;
import java.util.concurrent.FutureTask;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_29144146.class})
public abstract class IntegratedServerKeysMixin implements ServerKeys {
   @Unique
   private volatile FutureTask<KeyPair> aetheris$keys;

   @Override
   public FutureTask<KeyPair> aetheris$keys() {
      return this.aetheris$keys;
   }

   @WrapOperation(
      method = {"startServer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/CryptManager;generateKeyPair()Ljava/security/KeyPair;"
      )}
   )
   private KeyPair aetheris$beside(Operation<KeyPair> original) {
      this.aetheris$keys = ServerKeys.make(() -> original.call());
      return null;
   }
}
