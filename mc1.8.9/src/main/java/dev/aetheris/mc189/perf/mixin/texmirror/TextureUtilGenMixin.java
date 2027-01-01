package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_88095733.class})
public abstract class TextureUtilGenMixin {
   @Redirect(
      method = {"glGenTextures"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;generateTexture()I"
      )}
   )
   private static int aetheris$texMirrorGen() {
      return TextureMirror.genTexture();
   }
}
