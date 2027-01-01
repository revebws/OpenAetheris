package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_44659182;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_44659182.class})
public abstract class ServerAddressMixin {
   @WrapOperation(
      method = {"getIP"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Ljava/net/IDN;toASCII(Ljava/lang/String;)Ljava/lang/String;"
      )}
   )
   private String aetheris$anyText(String address, Operation<String> toAscii) {
      try {
         return toAscii.call(address);
      } catch (IllegalArgumentException var4) {
         return address;
      }
   }
}
