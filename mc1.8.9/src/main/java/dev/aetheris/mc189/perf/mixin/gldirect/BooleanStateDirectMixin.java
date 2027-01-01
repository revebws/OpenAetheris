package dev.aetheris.mc189.perf.mixin.gldirect;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.perf.GlDirect;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"net.minecraft.client.renderer.GlStateManager$BooleanState"}
)
public abstract class BooleanStateDirectMixin {
   @Redirect(
      method = {"setState"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
         remap = false
      )}
   )
   private void aetheris$glEnable(int cap) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glEnable(cap);
      } else {
         CompatGl.enable(cap, true);
      }
   }

   @Redirect(
      method = {"setState"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V",
         remap = false
      )}
   )
   private void aetheris$glDisable(int cap) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glDisable(cap);
      } else {
         CompatGl.enable(cap, false);
      }
   }
}
