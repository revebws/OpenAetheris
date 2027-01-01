package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.ShadersMaps;
import java.util.Map;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_83717615.class})
public abstract class ShadersMapsAtlasMixin implements ShadersMaps.Atlas {
   @Shadow
   @Final
   private Map<String, C_74688326> f_25351237;
   @Shadow
   private int f_38987210;

   @Override
   public Map<String, C_74688326> aetheris$sprites() {
      return this.f_25351237;
   }

   @Override
   public int aetheris$mipmapLevels() {
      return this.f_38987210;
   }

   @Inject(
      method = {"loadTextureAtlas"},
      at = {@At("RETURN")}
   )
   private void aetheris$mapsStitched(C_52500310 rm, CallbackInfo ci) {
      ShadersMaps.atlasStitched((C_83717615)(Object)this);
   }

   @Inject(
      method = {"updateAnimations"},
      at = {@At("RETURN")}
   )
   private void aetheris$mapsAnimate(CallbackInfo ci) {
      ShadersMaps.animate((C_83717615)(Object)this);
   }
}
