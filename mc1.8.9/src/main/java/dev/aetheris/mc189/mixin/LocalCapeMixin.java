package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_86719536;
import net.minecraft.unmapped.C_88812351;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_86719536.class})
public abstract class LocalCapeMixin {
   private static final String AETHERIS$DRAW = "doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V";

   @WrapOperation(
      method = {"doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/AbstractClientPlayer;isWearing(Lnet/minecraft/entity/player/EnumPlayerModelParts;)Z"
      )}
   )
   private boolean aetheris$worn(C_23527099 player, C_88812351 part, Operation<Boolean> original) {
      return Features.CAPE.on(player) != null || original.call(player, part);
   }

   @WrapOperation(
      method = {"doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V"},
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
