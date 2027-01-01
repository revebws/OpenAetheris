package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CaptureFast;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_53593123.class})
public abstract class RenderCapFastMixin {
   @Redirect(
      method = {"bindTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"
      )}
   )
   private void aetheris$capBind(C_82920792 textures, C_22168528 location) {
      if (!CaptureFast.bind(textures, location)) {
         textures.m_69671809(location);
      }
   }
}
