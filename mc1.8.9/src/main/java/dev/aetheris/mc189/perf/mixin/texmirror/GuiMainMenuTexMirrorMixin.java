package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_95462098;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_95462098.class})
public abstract class GuiMainMenuTexMirrorMixin {
   @Redirect(
      method = {"rotateAndBlurSkybox"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexParameteri(III)V"
      )}
   )
   private void aetheris$texMirrorParam(int target, int pname, int value) {
      TextureMirror.texParameteri(target, pname, value);
   }
}
