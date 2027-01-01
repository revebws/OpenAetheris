package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.world.IntPools;
import net.minecraft.unmapped.C_99202435;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_99202435.class})
public abstract class IntCacheMixin {
   @Inject(
      method = {"getIntCache"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$get(int size, CallbackInfoReturnable<int[]> cir) {
      if (!IntPools.SHARED) {
         cir.setReturnValue(IntPools.get().take(size));
      }
   }

   @Inject(
      method = {"resetIntCache"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$reset(CallbackInfo ci) {
      if (!IntPools.SHARED) {
         IntPools.get().reset();
         ci.cancel();
      }
   }

   @Inject(
      method = {"getCacheSizes"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$sizes(CallbackInfoReturnable<String> cir) {
      if (!IntPools.SHARED) {
         cir.setReturnValue(IntPools.get().sizes());
      }
   }
}
