package dev.aetheris.mc1710.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_15101290;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_97075175;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_63704535.class})
abstract class HoverDataMixin {
   @WrapOperation(
      method = {"drawScreen"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/nbt/JsonToNBT;getTagFromJson(Ljava/lang/String;)Lnet/minecraft/nbt/NBTBase;"
      )}
   )
   private C_97075175 aetheris$invalid(String data, Operation<C_97075175> original) throws C_15101290 {
      try {
         return original.call(data);
      } catch (StackOverflowError | RuntimeException var4) {
         throw new C_15101290("Not the data of anything");
      }
   }
}
