package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_76792751;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_76792751.class})
public abstract class ShadersCloudsMixin {
   @Inject(
      method = {"shouldRenderClouds"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$packClouds(CallbackInfoReturnable<Integer> cir) {
      int game = cir.getReturnValueI();
      int pack = Shaders.clouds(game);
      if (pack != game) {
         cir.setReturnValue(pack);
      }
   }
}
