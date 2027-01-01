package dev.aetheris.mc189.perf.mixin.unproject;

import dev.aetheris.mc189.perf.alloc.UnProject;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_93577926.class})
public abstract class ActiveRenderInfoUnProjectMixin {
   @Redirect(
      method = {"updateRenderInfo"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/util/glu/GLU;gluUnProject(FFFLjava/nio/FloatBuffer;Ljava/nio/FloatBuffer;Ljava/nio/IntBuffer;Ljava/nio/FloatBuffer;)Z"
      )}
   )
   private static boolean aetheris$unProject(float winX, float winY, float winZ, FloatBuffer model, FloatBuffer proj, IntBuffer viewport, FloatBuffer obj) {
      return UnProject.inPlaceOfGlu(winX, winY, winZ, model, proj, viewport, obj);
   }
}
