package dev.aetheris.mc189.perf.mixin.texmirror;

import dev.aetheris.mc189.arc.TextureMirror;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_88095733;
import org.lwjgl.opengl.GL11;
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
   private static void aetheris$texMirrorAllocOff(int name, int maxLevel, int width, int height, float anisotropy, CallbackInfo ci) {
      if (TextureMirror.glOff && TextureMirror.allocInsteadOfGl(name, maxLevel, width, height)) {
         aetheris$anisotropy(anisotropy);
         ci.cancel();
      }
   }

   @Inject(
      method = {"allocateTextureImpl"},
      at = {@At("RETURN")}
   )
   private static void aetheris$texMirrorAlloc(int name, int maxLevel, int width, int height, float anisotropy, CallbackInfo ci) {
      TextureMirror.allocated(name, maxLevel, width, height);
      aetheris$anisotropy(anisotropy);
   }

   private static void aetheris$anisotropy(float anisotropy) {
      if (anisotropy > 1.0F) {
         TextureMirror.texParameterf(3553, 34046, anisotropy);
      }
   }

   @Redirect(
      method = {"setTextureBlurMipmap", "setTextureClamped", "setTextureFilter"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexParameteri(III)V",
         remap = false
      )}
   )
   private static void aetheris$texMirrorParam(int target, int pname, int value) {
      TextureMirror.texParameteri(target, pname, value);
   }

   @Redirect(
      method = {"m_16032935"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexParameterf(IIF)V",
         remap = false
      )}
   )
   private static void aetheris$texMirrorAnisotropy(int target, int pname, float value) {
      TextureMirror.texParameterf(target, pname, value);
   }

   @Redirect(
      method = {"m_23274534"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glGetTexParameteri(II)I",
         remap = false
      )}
   )
   private static int aetheris$texMirrorFilter(int target, int pname) {
      float value = TextureMirror.parameter(pname);
      return value == value ? (int)value : GL11.glGetTexParameteri(target, pname);
   }

   @Redirect(
      method = {"m_23274534"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glGetTexParameterf(II)F",
         remap = false
      )}
   )
   private static float aetheris$texMirrorAnisotropyNow(int target, int pname) {
      float value = TextureMirror.parameter(pname);
      return value == value ? value : GL11.glGetTexParameterf(target, pname);
   }

   @Redirect(
      method = {"uploadTextureSub", "uploadTextureImageSubImpl"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexSubImage2D(IIIIIIIILjava/nio/IntBuffer;)V",
         remap = false
      )}
   )
   private static void aetheris$texMirrorUpload(int target, int level, int x, int y, int width, int height, int format, int type, IntBuffer pixels) {
      TextureMirror.subImage(target, level, x, y, width, height, format, type, pixels);
   }
}
