package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.world.CarriedBlock;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_21479319;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_21479319.class})
public abstract class DisplayBlockMixin {
   @WrapOperation(
      method = {"getDisplayTile"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/Block;getStateById(I)Lnet/minecraft/block/state/IBlockState;"
      )}
   )
   private C_15815210 aetheris$knownState(int id, Operation<C_15815210> original) {
      return CarriedBlock.state(id, original::call);
   }
}
