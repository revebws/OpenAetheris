package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.fixes.ServerLookup;
import net.minecraft.unmapped.C_84401788;
import net.minecraft.unmapped.C_91543234;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(
   value = {C_84401788.class},
   priority = 10000
)
public abstract class OldPingMixin {
   @WrapMethod(
      method = {"tryCompatibilityPing"},
      require = 0
   )
   private void aetheris$awayFromTheFrame(C_91543234 server, Operation<Void> original) {
      ServerLookup.away(() -> original.call(server));
   }
}
