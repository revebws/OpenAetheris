package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_32232284.class})
public abstract class FreeLookEntitiesMixin {
   @Inject(
      method = {"cacheActiveRenderInfo"},
      at = {@At("HEAD")}
   )
   private void aetheris$freeLookView(
      C_64041439 world, C_82920792 textures, C_23014920 font, C_74425583 view, C_42232651 pointed, C_76792751 settings, float partialTicks, CallbackInfo ci
   ) {
      Features.FREE_LOOK.begin();
   }

   @Inject(
      method = {"cacheActiveRenderInfo"},
      at = {@At("RETURN")}
   )
   private void aetheris$freeLookViewEnd(
      C_64041439 world, C_82920792 textures, C_23014920 font, C_74425583 view, C_42232651 pointed, C_76792751 settings, float partialTicks, CallbackInfo ci
   ) {
      Features.FREE_LOOK.end();
   }
}
