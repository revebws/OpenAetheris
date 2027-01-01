package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_42182049;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_42182049.class})
public abstract class TileEntityBeaconRendererTexMirrorMixin {
   @Redirect(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexParameterf(IIF)V",
         remap = false
      )}
   )
   private void aetheris$texMirrorParam(int target, int pname, float value) {
      TextureMirror.texParameterf(target, pname, value);
   }
}
