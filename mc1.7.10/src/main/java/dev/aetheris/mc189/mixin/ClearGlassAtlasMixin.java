package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_83717615.class})
public abstract class ClearGlassAtlasMixin {
   @Shadow
   private int f_38987210;

   @Inject(
      method = {"loadTextureAtlas"},
      at = {@At("RETURN")}
   )
   private void aetheris$stitched(C_52500310 resources, CallbackInfo ci) {
      Features.CLEAR_GLASS.stitched((C_83717615)(Object)this, this.f_38987210);
   }
}
