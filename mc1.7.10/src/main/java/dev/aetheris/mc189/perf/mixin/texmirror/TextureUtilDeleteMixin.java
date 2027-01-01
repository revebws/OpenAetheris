package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_88095733.class})
public abstract class TextureUtilDeleteMixin {
   @Redirect(
      method = {"deleteTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glDeleteTextures(I)V",
         remap = false
      )}
   )
   private static void aetheris$texMirrorDelete(int name) {
      TextureMirror.deleteTexture(name);
   }
}
