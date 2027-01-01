package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_95462098;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_95462098.class})
public abstract class GuiMainMenuCopyMixin {
   @Redirect(
      method = {"rotateAndBlurSkybox"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glCopyTexSubImage2D(IIIIIIII)V"
      )}
   )
   private void aetheris$texMirrorCopy(int target, int level, int xoffset, int yoffset, int x, int y, int width, int height) {
      TextureMirror.copyTexSubImage(target, level, xoffset, yoffset, x, y, width, height);
   }
}
