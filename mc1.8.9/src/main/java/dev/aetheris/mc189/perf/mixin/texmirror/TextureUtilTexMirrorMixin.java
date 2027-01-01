package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88095733.class})
public abstract class TextureUtilTexMirrorMixin {
   @Inject(
      method = {"allocateTextureImpl"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$texMirrorAllocOff(int name, int maxLevel, int width, int height, CallbackInfo ci) {
      if (TextureMirror.glOff && TextureMirror.allocInsteadOfGl(name, maxLevel, width, height)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"allocateTextureImpl"},
      at = {@At("RETURN")}
   )
   private static void aetheris$texMirrorAlloc(int name, int maxLevel, int width, int height, CallbackInfo ci) {
      TextureMirror.allocated(name, maxLevel, width, height);
   }

   @Redirect(
      method = {"setTextureBlurMipmap", "setTextureClamped"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexParameteri(III)V"
      )}
   )
   private static void aetheris$texMirrorParam(int target, int pname, int value) {
      TextureMirror.texParameteri(target, pname, value);
   }

   @Redirect(
      method = {"uploadTextureSub", "uploadTextureImageSubImpl"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexSubImage2D(IIIIIIIILjava/nio/IntBuffer;)V"
      )}
   )
   private static void aetheris$texMirrorUpload(int target, int level, int x, int y, int width, int height, int format, int type, IntBuffer pixels) {
      TextureMirror.subImage(target, level, x, y, width, height, format, type, pixels);
   }
}
