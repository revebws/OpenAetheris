package dev.aetheris.mc189.mixin;

import com.google.gson.Gson;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.world.ServerText;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95231345.C_25179823;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_25179823.class})
public abstract class NestedTextMixin {
   @WrapOperation(
      method = {"jsonToComponent"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/google/gson/Gson;fromJson(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;"
      )}
   )
   private static Object aetheris$fitting(Gson gson, String json, Class<?> type, Operation<Object> original) {
      try {
         return ServerText.fitting((C_95231345)original.call(gson, json, type));
      } catch (StackOverflowError var5) {
         return ServerText.tooLarge();
      }
   }
}
