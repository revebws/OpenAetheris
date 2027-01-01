package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_15101290;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_85740840.class})
abstract class HoverDataMixin {
   @WrapOperation(
      method = {"handleComponentHover"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/nbt/JsonToNBT;getTagFromJson(Ljava/lang/String;)Lnet/minecraft/nbt/NBTTagCompound;"
      )}
   )
   private C_74087615 aetheris$invalid(String data, Operation<C_74087615> original) throws C_15101290 {
      try {
         return original.call(data);
      } catch (StackOverflowError | RuntimeException var4) {
         throw new C_15101290("Not the data of anything");
      }
   }
}
