package dev.aetheris.mc189.mixin;

import dev.aetheris.mc1710.perf.text.TextBatch;
import dev.aetheris.mc189.perf.font.LogoGlyph;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_82920792;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_23014920.class})
abstract class LogoLetterMixin {
   @Shadow
   @Final
   private C_82920792 f_62601189;
   @Shadow
   private float f_60959653;
   @Shadow
   private float f_85565820;
   @Shadow
   private float f_39818106;
   @Shadow
   private float f_15886489;
   @Shadow
   private float f_85293190;
   @Shadow
   private float f_05426864;
   @Unique
   private boolean aetheris$shadow;

   @Inject(
      method = {"renderStringAtPos(Ljava/lang/String;Z)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$layer(String text, boolean shadow, CallbackInfo ci) {
      this.aetheris$shadow = shadow;
   }

   @Inject(
      method = {"getCharWidth"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$logoWidth(char letter, CallbackInfoReturnable<Integer> cir) {
      if (letter == '\udffe') {
         cir.setReturnValue(10);
      }
   }

   @Inject(
      method = {"renderChar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$logo(int place, char letter, boolean italic, CallbackInfoReturnable<Float> cir) {
      if (letter == '\udffe') {
         if (!this.aetheris$shadow) {
            TextBatch.flush();
            TextBatch.bind(this.f_62601189, LogoGlyph.TEXTURE);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, this.f_05426864);
            float right = this.f_60959653 + 8.0F;
            float below = this.f_85565820 + 8.0F;
            TextBatch.glBegin(5);
            corner(this.f_60959653, this.f_85565820, 0.0F, 0.0F);
            corner(this.f_60959653, below, 0.0F, 1.0F);
            corner(right, this.f_85565820, 1.0F, 0.0F);
            corner(right, below, 1.0F, 1.0F);
            TextBatch.glEnd();
            TextBatch.flush();
            GL11.glColor4f(this.f_39818106, this.f_15886489, this.f_85293190, this.f_05426864);
         }

         cir.setReturnValue(10.0F);
      }
   }

   @Unique
   private static void corner(float x, float y, float u, float v) {
      TextBatch.glTexCoord2f(u, v);
      TextBatch.glVertex3f(x, y, 0.0F);
   }
}
