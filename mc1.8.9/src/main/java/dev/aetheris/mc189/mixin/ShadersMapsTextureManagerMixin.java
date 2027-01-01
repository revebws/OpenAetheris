package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.ShadersMaps;
import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_82920792.class})
public abstract class ShadersMapsTextureManagerMixin implements ShadersMaps.Textures {
   @Shadow
   @Final
   private Map<C_22168528, C_65241354> f_50449118;

   @Override
   public Map<C_22168528, C_65241354> aetheris$mapsTextures() {
      return this.f_50449118;
   }

   @Inject(
      method = {"loadTexture"},
      at = {@At("RETURN")}
   )
   private void aetheris$mapsLoaded(C_22168528 loc, C_65241354 tex, CallbackInfoReturnable<Boolean> cir) {
      if (cir.getReturnValueZ()) {
         ShadersMaps.textureLoaded(loc, tex);
      }
   }
}
