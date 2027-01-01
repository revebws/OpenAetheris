package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_88095733.class})
public abstract class TextureUtilBindMixin {
   @Redirect(
      method = {"bindTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;bindTexture(I)V"
      )}
   )
   private static void aetheris$texMirrorBind(int name) {
      TextureMirror.bindTexture(name);
   }
}
