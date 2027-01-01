package dev.aetheris.mc1710.perf.mixin.flatlists;

import dev.aetheris.mc1710.perf.flat.FlatLists;
import net.minecraft.unmapped.C_68333747;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_68333747.class})
public abstract class RenderChunkFlatListsMixin {
   @Shadow
   public int f_90081923;
   @Shadow
   public int f_88454247;
   @Shadow
   public int f_19628210;

   @Shadow
   private void m_72149829() {
      throw new AssertionError();
   }

   @Redirect(
      method = {"preRenderBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V",
         remap = false
      )}
   )
   private void aetheris$flatBegin() {
      if (FlatLists.abOff) {
         GL11.glPushMatrix();
      } else {
         FlatLists.active = true;
         FlatLists.offsetX = this.f_90081923;
         FlatLists.offsetY = this.f_88454247;
         FlatLists.offsetZ = this.f_19628210;
      }
   }

   @Redirect(
      method = {"preRenderBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/RenderChunk;glTranslate()V"
      )}
   )
   private void aetheris$noOffset(C_68333747 self) {
      if (!FlatLists.active) {
         this.m_72149829();
      }
   }

   @Redirect(
      method = {"preRenderBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
         remap = false
      )}
   )
   private void aetheris$noTranslate(float x, float y, float z) {
      if (!FlatLists.active) {
         GL11.glTranslatef(x, y, z);
      }
   }

   @Redirect(
      method = {"preRenderBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glScalef(FFF)V",
         remap = false
      )}
   )
   private void aetheris$noScale(float x, float y, float z) {
      if (!FlatLists.active) {
         GL11.glScalef(x, y, z);
      }
   }

   @Redirect(
      method = {"endLayer"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glPopMatrix()V",
         remap = false
      )}
   )
   private void aetheris$flatEnd() {
      if (FlatLists.active) {
         FlatLists.active = false;
      } else {
         GL11.glPopMatrix();
      }
   }
}
