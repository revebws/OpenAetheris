package dev.aetheris.mc1710.mixin;

import com.google.common.cache.LoadingCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import net.minecraft.unmapped.C_30227151;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_30227151.class})
abstract class BrokenHeadMixin {
   @WrapOperation(
      method = {"getTexturesF"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/google/common/cache/LoadingCache;getUnchecked(Ljava/lang/Object;)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$orNone(LoadingCache<?, ?> cache, Object profile, Operation<Object> original) {
      try {
         return original.call(cache, profile);
      } catch (RuntimeException var5) {
         return Map.of();
      }
   }
}
