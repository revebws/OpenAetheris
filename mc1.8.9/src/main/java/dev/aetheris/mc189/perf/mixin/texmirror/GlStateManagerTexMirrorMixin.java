package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_37925375.class})
public abstract class GlStateManagerTexMirrorMixin {
   @ModifyVariable(
      method = {"bindTexture"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private static int aetheris$texMirrorBound(int texture) {
      TextureMirror.glBind(texture);
      return texture;
   }

   @ModifyVariable(
      method = {"setActiveTexture"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private static int aetheris$texMirrorUnit(int texture) {
      TextureMirror.glUnit(texture);
      return texture;
   }
}
