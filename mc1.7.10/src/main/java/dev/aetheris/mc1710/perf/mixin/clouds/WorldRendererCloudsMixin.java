package dev.aetheris.mc1710.perf.mixin.clouds;

import dev.aetheris.mc1710.perf.clouds.CloudMeshes;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class WorldRendererCloudsMixin {
   @Shadow
   private Minecraft f_73590604;
   @Shadow
   @Final
   private C_82920792 f_38343582;
   @Shadow
   private C_34399650 f_61719522;
   @Shadow
   private int f_09867787;
   @Shadow
   @Final
   private static C_22168528 f_40944452;

   private static float[] aetheris$colour(C_94584382 c, boolean anaglyph) {
      float r = (float)c.f_96140729;
      float g = (float)c.f_95060918;
      float b = (float)c.f_88390642;
      if (anaglyph) {
         float ar = (r * 30.0F + g * 59.0F + b * 11.0F) / 100.0F;
         float ag = (r * 30.0F + g * 70.0F) / 100.0F;
         float ab = (r * 30.0F + b * 70.0F) / 100.0F;
         r = ar;
         g = ag;
         b = ab;
      }

      return new float[]{r, g, b};
   }

   private static void aetheris$vertexColor(float r, float g, float b, float a) {
      GL11.glColor4ub(aetheris$byte(r), aetheris$byte(g), aetheris$byte(b), aetheris$byte(a));
   }

   private static byte aetheris$byte(float f) {
      int i = (int)(f * 255.0F);
      return (byte)(i < 0 ? 0 : Math.min(i, 255));
   }

   @Inject(
      method = {"renderClouds"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$fast(float tickDelta, CallbackInfo ci) {
      if (!CloudMeshes.abVanilla && !this.f_73590604.f_58088711.f_76039125) {
         ci.cancel();
         if (this.f_73590604.f_26407825.f_00524883.m_30674582()) {
            GL11.glDisable(2884);
            C_74425583 view = this.f_73590604.f_63700667;
            float f = (float)(view.f_93723721 + (view.f_31030949 - view.f_93723721) * tickDelta);
            this.f_38343582.m_69671809(f_40944452);
            GL11.glEnable(3042);
            C_16155876.m_16089536(770, 771, 1, 0);
            float[] c = aetheris$colour(this.f_61719522.m_93587909(tickDelta), this.f_73590604.f_58088711.f_20573908);
            double d = this.f_09867787 + tickDelta;
            double e = view.f_59999765 + (view.f_78826675 - view.f_59999765) * tickDelta + d * 0.03F;
            double o = view.f_88346412 + (view.f_97691941 - view.f_88346412) * tickDelta;
            int p = C_45510667.m_80489169(e / 2048.0);
            int q = C_45510667.m_80489169(o / 2048.0);
            e -= p * 2048;
            o -= q * 2048;
            float r = this.f_61719522.f_00524883.m_46261785() - f + 0.33F;
            float s = (float)(e * 4.8828125E-4);
            float t = (float)(o * 4.8828125E-4);
            aetheris$vertexColor(c[0], c[1], c[2], 0.8F);
            GL11.glMatrixMode(5890);
            GL11.glPushMatrix();
            GL11.glTranslatef(s, t, 0.0F);
            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, r, 0.0F);
            CloudMeshes.callFast();
            GL11.glPopMatrix();
            GL11.glMatrixMode(5890);
            GL11.glPopMatrix();
            GL11.glMatrixMode(5888);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(2884);
         }
      }
   }

   @Inject(
      method = {"renderCloudsFancy"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$fancy(float tickDelta, CallbackInfo ci) {
      if (!CloudMeshes.abVanilla) {
         ci.cancel();
         GL11.glDisable(2884);
         C_74425583 view = this.f_73590604.f_63700667;
         float f = (float)(view.f_93723721 + (view.f_31030949 - view.f_93723721) * tickDelta);
         double d = this.f_09867787 + tickDelta;
         double e = (view.f_59999765 + (view.f_78826675 - view.f_59999765) * tickDelta + d * 0.03F) / 12.0;
         double i = (view.f_88346412 + (view.f_97691941 - view.f_88346412) * tickDelta) / 12.0 + 0.33F;
         float j = this.f_61719522.f_00524883.m_46261785() - f + 0.33F;
         int k = C_45510667.m_80489169(e / 2048.0);
         int l = C_45510667.m_80489169(i / 2048.0);
         e -= k * 2048;
         i -= l * 2048;
         this.f_38343582.m_69671809(f_40944452);
         GL11.glEnable(3042);
         C_16155876.m_16089536(770, 771, 1, 0);
         boolean anaglyph = this.f_73590604.f_58088711.f_20573908;
         float[] c = aetheris$colour(this.f_61719522.m_93587909(tickDelta), anaglyph);
         float m = c[0];
         float n = c[1];
         float o = c[2];
         float z = C_45510667.m_80489169(e) * 0.00390625F;
         float aa = C_45510667.m_80489169(i) * 0.00390625F;
         float ab = (float)(e - C_45510667.m_80489169(e));
         float ac = (float)(i - C_45510667.m_80489169(i));
         boolean bottom = j > -5.0F;
         boolean top = j <= 5.0F;
         GL11.glScalef(12.0F, 1.0F, 12.0F);
         GL11.glTranslatef(-ab, j, -ac);
         GL11.glMatrixMode(5890);
         GL11.glPushMatrix();
         GL11.glTranslatef(z, aa, 0.0F);
         GL11.glMatrixMode(5888);

         for (int pass = 0; pass < 2; pass++) {
            if (pass == 0) {
               GL11.glColorMask(false, false, false, false);
            } else if (anaglyph) {
               if (C_03140863.f_50042518 == 0) {
                  GL11.glColorMask(false, true, true, true);
               } else {
                  GL11.glColorMask(true, false, false, true);
               }
            } else {
               GL11.glColorMask(true, true, true, true);
            }

            if (bottom) {
               aetheris$vertexColor(m * 0.7F, n * 0.7F, o * 0.7F, 0.8F);
               CloudMeshes.callFancy(0);
            }

            if (top) {
               aetheris$vertexColor(m, n, o, 0.8F);
               CloudMeshes.callFancy(1);
            }

            aetheris$vertexColor(m * 0.9F, n * 0.9F, o * 0.9F, 0.8F);
            CloudMeshes.callFancy(2);
            aetheris$vertexColor(m * 0.8F, n * 0.8F, o * 0.8F, 0.8F);
            CloudMeshes.callFancy(3);
         }

         GL11.glMatrixMode(5890);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3042);
         GL11.glEnable(2884);
      }
   }
}
