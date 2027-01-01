package dev.aetheris.mc189.perf.mixin.matrices;

import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import dev.aetheris.mc189.render.RenderScale;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_93577926;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_93577926.class})
public abstract class ActiveRenderInfoMixin {
   @Redirect(
      method = {"updateRenderInfo"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;getFloat(ILjava/nio/FloatBuffer;)V"
      )}
   )
   private static void aetheris$readMatrix(int pname, FloatBuffer params) {
      if (!MatrixMirror.fill(pname, params)) {
         C_37925375.m_29750671(pname, params);
      }
   }

   @Redirect(
      method = {"updateRenderInfo"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glGetInteger(ILjava/nio/IntBuffer;)V"
      )}
   )
   private static void aetheris$readViewport(int pname, IntBuffer params) {
      if (MatrixMirror.valid && pname == 2978) {
         Minecraft mc = Minecraft.m_20213497();
         int base = params.position();
         params.put(base, 0);
         params.put(base + 1, 0);
         int w = RenderScale.worldWidth(mc);
         int h = RenderScale.worldHeight(mc);
         params.put(base + 2, w);
         params.put(base + 3, h);
         if (MatrixMirror.CHECK) {
            MatrixMirror.verifyViewport(w, h);
         }
      } else {
         GL11.glGetInteger(pname, params);
      }
   }
}
