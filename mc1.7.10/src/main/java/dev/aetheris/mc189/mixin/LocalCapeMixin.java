package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_34859172;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_34859172.class})
public abstract class LocalCapeMixin {
   private static final String AETHERIS$DRAW = "renderMore(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V";

   @WrapOperation(
      method = {"renderMore(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/AbstractClientPlayer;hasCape()Z"
      )}
   )
   private boolean aetheris$has(C_23527099 player, Operation<Boolean> original) {
      return Features.CAPE.on(player) != null || original.call(player);
   }

   @WrapOperation(
      method = {"renderMore(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/AbstractClientPlayer;hidesCape()Z"
      )}
   )
   private boolean aetheris$hidden(C_23527099 player, Operation<Boolean> original) {
      return Features.CAPE.on(player) == null && original.call(player);
   }

   @WrapOperation(
      method = {"renderMore(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getLocationCape()Lnet/minecraft/util/ResourceLocation;"
      )}
   )
   private C_22168528 aetheris$picture(C_23527099 player, Operation<C_22168528> original) {
      C_22168528 own = Features.CAPE.on(player);
      return own != null ? own : original.call(player);
   }
}
