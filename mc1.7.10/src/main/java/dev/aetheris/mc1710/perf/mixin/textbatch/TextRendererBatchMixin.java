package dev.aetheris.mc1710.perf.mixin.textbatch;

import dev.aetheris.mc1710.perf.text.TextBatch;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_82920792;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_23014920.class})
public abstract class TextRendererBatchMixin {
   @Inject(
      method = {"renderStringAtPos(Ljava/lang/String;Z)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginLayer(String text, boolean shadow, CallbackInfo ci) {
      TextBatch.begin();
   }

   @Inject(
      method = {"renderStringAtPos(Ljava/lang/String;Z)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$endLayer(String text, boolean shadow, CallbackInfo ci) {
      TextBatch.end();
   }

   @Redirect(
      method = {"renderStringAtPos(Ljava/lang/String;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      )}
   )
   private void aetheris$color(float r, float g, float b, float a) {
      TextBatch.flush();
      GL11.glColor4f(r, g, b, a);
   }

   @Redirect(
      method = {"renderStringAtPos(Ljava/lang/String;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V",
         remap = false
      )}
   )
   private void aetheris$line(int cap) {
      TextBatch.flush();
      GL11.glDisable(cap);
   }

   @Redirect(
      method = {"renderDefaultChar", "loadGlyphTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"
      )}
   )
   private void aetheris$bind(C_82920792 textures, C_22168528 id) {
      TextBatch.bind(textures, id);
   }

   @Redirect(
      method = {"renderDefaultChar", "renderUnicodeChar"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glBegin(I)V",
         remap = false
      )}
   )
   private void aetheris$glBegin(int mode) {
      TextBatch.glBegin(mode);
   }

   @Redirect(
      method = {"renderDefaultChar", "renderUnicodeChar"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTexCoord2f(FF)V",
         remap = false
      )}
   )
   private void aetheris$glTexCoord(float s, float t) {
      TextBatch.glTexCoord2f(s, t);
   }

   @Redirect(
      method = {"renderDefaultChar", "renderUnicodeChar"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glVertex3f(FFF)V",
         remap = false
      )}
   )
   private void aetheris$glVertex(float x, float y, float z) {
      TextBatch.glVertex3f(x, y, z);
   }

   @Redirect(
      method = {"renderDefaultChar", "renderUnicodeChar"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glEnd()V",
         remap = false
      )}
   )
   private void aetheris$glEnd() {
      TextBatch.glEnd();
   }
}
