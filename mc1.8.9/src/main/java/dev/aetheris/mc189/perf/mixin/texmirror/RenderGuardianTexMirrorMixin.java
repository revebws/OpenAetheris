package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_80464001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_80464001.class})
public abstract class RenderGuardianTexMirrorMixin {
   @Redirect(
      method = {"doRender(Lnet/minecraft/entity/monster/EntityGuardian;DDDFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexParameterf(IIF)V"
      )}
   )
   private void aetheris$texMirrorParam(int target, int pname, float value) {
      TextureMirror.texParameterf(target, pname, value);
   }
}
