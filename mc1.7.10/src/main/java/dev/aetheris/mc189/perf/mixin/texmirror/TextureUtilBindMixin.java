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
         target = "Lorg/lwjgl/opengl/GL11;glBindTexture(II)V",
         remap = false
      )}
   )
   private static void aetheris$texMirrorBind(int target, int name) {
      TextureMirror.bindTexture(name);
   }
}
