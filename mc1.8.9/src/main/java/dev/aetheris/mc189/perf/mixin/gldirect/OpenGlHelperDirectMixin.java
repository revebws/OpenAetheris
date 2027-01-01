package dev.aetheris.mc189.perf.mixin.gldirect;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.perf.GlDirect;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.EXTBlendFuncSeparate;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_16155876.class})
public abstract class OpenGlHelperDirectMixin {
   @Redirect(
      method = {"setActiveTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/ARBMultitexture;glActiveTextureARB(I)V",
         remap = false
      )}
   )
   private static void aetheris$activeTextureArb(int unit) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         ARBMultitexture.glActiveTextureARB(unit);
      } else {
         CompatGl.activeTexture(unit);
      }
   }

   @Redirect(
      method = {"setActiveTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL13;glActiveTexture(I)V",
         remap = false
      )}
   )
   private static void aetheris$activeTexture(int unit) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL13.glActiveTexture(unit);
      } else {
         CompatGl.activeTexture(unit);
      }
   }

   @Redirect(
      method = {"glBlendFunc"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/EXTBlendFuncSeparate;glBlendFuncSeparateEXT(IIII)V",
         remap = false
      )}
   )
   private static void aetheris$blendFuncSeparateExt(int sr, int dr, int sa, int da) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         EXTBlendFuncSeparate.glBlendFuncSeparateEXT(sr, dr, sa, da);
      } else {
         CompatGl.blendFuncSeparate(sr, dr, sa, da);
      }
   }

   @Redirect(
      method = {"glBlendFunc"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL14;glBlendFuncSeparate(IIII)V",
         remap = false
      )}
   )
   private static void aetheris$blendFuncSeparate(int sr, int dr, int sa, int da) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL14.glBlendFuncSeparate(sr, dr, sa, da);
      } else {
         CompatGl.blendFuncSeparate(sr, dr, sa, da);
      }
   }

   @Redirect(
      method = {"glBlendFunc"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glBlendFunc(II)V",
         remap = false
      )}
   )
   private static void aetheris$blendFunc(int src, int dst) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glBlendFunc(src, dst);
      } else {
         CompatGl.blendFunc(src, dst);
      }
   }
}
