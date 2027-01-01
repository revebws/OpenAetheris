package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_05587068;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_05587068.class})
public abstract class NioTransportMixin {
   @ModifyVariable(
      method = {"createNetworkManagerAndConnect"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private static boolean aetheris$withoutEpoll(boolean nativeTransport) {
      return false;
   }
}
