package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.ServerLookup;
import net.minecraft.unmapped.C_44659182;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {C_44659182.class},
   priority = 10000
)
public abstract class ServerLookupMixin {
   @WrapOperation(
      method = {"fromString"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ServerAddress;getServerAddress(Ljava/lang/String;)[Ljava/lang/String;"
      )},
      require = 0
   )
   private static String[] aetheris$notNow(String host, Operation<String[]> original) {
      return ServerLookup.leaveOut() ? new String[]{host, "25565"} : original.call(host);
   }
}
