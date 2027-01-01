package dev.aetheris.mc189.perf.mixin.clouds;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.compat.LateCloudDepth;
import dev.aetheris.mc189.diag.CompatCat;
import dev.aetheris.mc189.perf.clouds.CloudCull;
import dev.aetheris.mc189.perf.clouds.CloudFastCull;
import dev.aetheris.mc189.perf.clouds.CloudMeshes;
import dev.aetheris.mc189.perf.clouds.CloudPasses;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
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
public abstract class RenderGlobalCloudsMixin {
   @Shadow
   @Final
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

   @Inject(
      method = {"renderClouds"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$fastClouds(float partialTicks, int pass, CallbackInfo ci) {
      if (CloudPasses.COLOUR_BEFORE != null) {
         float[] c = CloudPasses.COLOUR_BEFORE;
         C_37925375.m_64365553(c[0], c[1], c[2], c[3]);
      }

      if (this.f_73590604.f_58088711.m_24606639() != 2 && !CloudMeshes.abVanilla) {
         ci.cancel();
         if (this.f_73590604.f_26407825.f_00524883.m_30674582()) {
            C_37925375.m_96682108();
            C_42232651 view = this.f_73590604.m_67314413();
            float f = (float)(view.f_93723721 + (view.f_31030949 - view.f_93723721) * partialTicks);
            this.f_38343582.m_69671809(f_40944452);
            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 1, 0);
            C_94584382 colour = this.f_61719522.m_93587909(partialTicks);
            float g = (float)colour.f_96140729;
            float h = (float)colour.f_95060918;
            float k = (float)colour.f_88390642;
            if (pass != 2) {
               float l = (g * 30.0F + h * 59.0F + k * 11.0F) / 100.0F;
               float m = (g * 30.0F + h * 70.0F) / 100.0F;
               float n = (g * 30.0F + k * 70.0F) / 100.0F;
               g = l;
               h = m;
               k = n;
            }

            double d = this.f_09867787 + partialTicks;
            double e = view.f_59999765 + (view.f_78826675 - view.f_59999765) * partialTicks + d * 0.03F;
            double o = view.f_88346412 + (view.f_97691941 - view.f_88346412) * partialTicks;
            int p = C_45510667.m_80489169(e / 2048.0);
            int q = C_45510667.m_80489169(o / 2048.0);
            e -= p * 2048;
            o -= q * 2048;
            float r = this.f_61719522.f_00524883.m_46261785() - f + 0.33F;
            LateCloudDepth.plane(r);
            float s = (float)(e * 4.8828125E-4);
            float t = (float)(o * 4.8828125E-4);
            C_37925375.m_64365553(CloudPasses.vertex(g), CloudPasses.vertex(h), CloudPasses.vertex(k), 0.8F);
            C_37925375.m_76931806(5890);
            C_37925375.m_55305366();
            C_37925375.m_36201038(s, t, 0.0F);
            C_37925375.m_76931806(5888);
            C_37925375.m_55305366();
            C_37925375.m_36201038(0.0F, r, 0.0F);
            if (CompatCat.ON) {
               CompatCat.push(42, CompatRecorder.scopeDepth());
            }

            if (!CloudFastCull.draw(this.f_38343582, f_40944452, s, t)) {
               CloudMeshes.callFast();
            }

            if (CompatCat.ON) {
               CompatCat.pop();
            }

            C_37925375.m_23590488();
            C_37925375.m_76931806(5890);
            C_37925375.m_23590488();
            C_37925375.m_76931806(5888);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            C_37925375.m_72824863();
            C_37925375.m_15324905();
         }
      }
   }

   @Inject(
      method = {"renderCloudsFancy"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$fancy(float partialTicks, int pass, CallbackInfo ci) {
      if (!CloudMeshes.abVanilla) {
         ci.cancel();
         C_37925375.m_96682108();
         C_42232651 view = this.f_73590604.m_67314413();
         float f = (float)(view.f_93723721 + (view.f_31030949 - view.f_93723721) * partialTicks);
         double d = this.f_09867787 + partialTicks;
         double e = (view.f_59999765 + (view.f_78826675 - view.f_59999765) * partialTicks + d * 0.03F) / 12.0;
         double i = (view.f_88346412 + (view.f_97691941 - view.f_88346412) * partialTicks) / 12.0 + 0.33F;
         float j = this.f_61719522.f_00524883.m_46261785() - f + 0.33F;
         LateCloudDepth.plane(j);
         int k = C_45510667.m_80489169(e / 2048.0);
         int l = C_45510667.m_80489169(i / 2048.0);
         e -= k * 2048;
         i -= l * 2048;
         this.f_38343582.m_69671809(f_40944452);
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_94584382 colour = this.f_61719522.m_93587909(partialTicks);
         float m = (float)colour.f_96140729;
         float n = (float)colour.f_95060918;
         float o = (float)colour.f_88390642;
         if (pass != 2) {
            float p = (m * 30.0F + n * 59.0F + o * 11.0F) / 100.0F;
            float q = (m * 30.0F + n * 70.0F) / 100.0F;
            float r = (m * 30.0F + o * 70.0F) / 100.0F;
            m = p;
            n = q;
            o = r;
         }

         float px = m * 0.9F;
         float qx = n * 0.9F;
         float rx = o * 0.9F;
         float sb = m * 0.7F;
         float tb = n * 0.7F;
         float ub = o * 0.7F;
         float vz = m * 0.8F;
         float wz = n * 0.8F;
         float xz = o * 0.8F;
         float z = C_45510667.m_80489169(e) * 0.00390625F;
         float aa = C_45510667.m_80489169(i) * 0.00390625F;
         float ab = (float)(e - C_45510667.m_80489169(e));
         float ac = (float)(i - C_45510667.m_80489169(i));
         boolean bottom = j > -5.0F;
         boolean top = j <= 5.0F;
         C_37925375.m_77345436(12.0F, 1.0F, 12.0F);
         boolean vanillaPos = CloudCull.VANILLA_POS;
         if (!vanillaPos) {
            C_37925375.m_36201038(-ab, j, -ac);
         }

         C_37925375.m_76931806(5890);
         C_37925375.m_55305366();
         if (!vanillaPos) {
            C_37925375.m_36201038(z, aa, 0.0F);
         }

         C_37925375.m_76931806(5888);
         boolean cull = CloudCull.ENABLED && CloudCull.begin(this.f_38343582, f_40944452, C_45510667.m_80489169(e), C_45510667.m_80489169(i), ab, ac, j);
         if (vanillaPos && !cull) {
            C_37925375.m_36201038(-ab, j, -ac);
            C_37925375.m_76931806(5890);
            C_37925375.m_36201038(z, aa, 0.0F);
            C_37925375.m_76931806(5888);
         }

         for (int pas = 0; pas < 2; pas++) {
            if (pas == 0) {
               C_37925375.m_61633217(false, false, false, false);
               if (!CloudPasses.depthOldColour) {
                  C_37925375.m_64365553(m, n, o, 0.8F);
               }

               if (CloudPasses.DEPTH_NO_ALPHA) {
                  C_37925375.m_34926523();
               }

               if (bottom) {
                  aetheris$group(cull, 0, 34);
               }

               if (top) {
                  aetheris$group(cull, 1, 34);
               }

               aetheris$group(cull, 2, 34);
               aetheris$group(cull, 3, 34);
               if (CloudPasses.DEPTH_NO_ALPHA) {
                  C_37925375.m_65692258();
               }
            } else {
               switch (pass) {
                  case 0:
                     C_37925375.m_61633217(false, true, true, true);
                     break;
                  case 1:
                     C_37925375.m_61633217(true, false, false, true);
                     break;
                  case 2:
                     C_37925375.m_61633217(true, true, true, true);
               }

               boolean equal = CloudPasses.equal();
               if (equal) {
                  C_37925375.m_94091499(false);
                  C_37925375.m_85656715(514);
               }

               float r0 = CloudPasses.vertex(sb);
               float g0 = CloudPasses.vertex(tb);
               float b0 = CloudPasses.vertex(ub);
               float r1 = CloudPasses.vertex(m);
               float g1 = CloudPasses.vertex(n);
               float b1 = CloudPasses.vertex(o);
               float r2 = CloudPasses.vertex(px);
               float g2 = CloudPasses.vertex(qx);
               float b2 = CloudPasses.vertex(rx);
               float r3 = CloudPasses.vertex(vz);
               float g3 = CloudPasses.vertex(wz);
               float b3 = CloudPasses.vertex(xz);
               if (cull && CloudCull.tileOrderUsable()) {
                  for (int t = 0; t < 64; t++) {
                     if (bottom) {
                        C_37925375.m_64365553(r0, g0, b0, 0.8F);
                        CloudCull.drawTile(0, t);
                     }

                     if (top) {
                        C_37925375.m_64365553(r1, g1, b1, 0.8F);
                        CloudCull.drawTile(1, t);
                     }

                     C_37925375.m_64365553(r2, g2, b2, 0.8F);
                     CloudCull.drawTile(2, t);
                     C_37925375.m_64365553(r3, g3, b3, 0.8F);
                     CloudCull.drawTile(3, t);
                  }
               } else {
                  if (bottom) {
                     C_37925375.m_64365553(r0, g0, b0, 0.8F);
                     aetheris$group(cull, 0, 38);
                  }

                  if (top) {
                     C_37925375.m_64365553(r1, g1, b1, 0.8F);
                     aetheris$group(cull, 1, 38);
                  }

                  C_37925375.m_64365553(r2, g2, b2, 0.8F);
                  aetheris$group(cull, 2, 38);
                  C_37925375.m_64365553(r3, g3, b3, 0.8F);
                  aetheris$group(cull, 3, 38);
               }

               if (equal) {
                  C_37925375.m_85656715(515);
                  C_37925375.m_94091499(true);
               }
            }
         }

         if (cull) {
            CloudCull.end();
         }

         C_37925375.m_76931806(5890);
         C_37925375.m_23590488();
         C_37925375.m_76931806(5888);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_72824863();
         C_37925375.m_15324905();
      }
   }

   private static void aetheris$group(boolean cull, int group, int category) {
      if (CompatCat.ON) {
         CompatCat.push(category + group, CompatRecorder.scopeDepth());
      }

      boolean scissor = CloudPasses.SIDES_SCISSOR1 && group >= 2;
      if (scissor) {
         GL11.glScissor(0, 0, 1, 1);
         GL11.glEnable(3089);
      }

      if (cull) {
         CloudCull.draw(group);
      } else {
         CloudMeshes.callFancy(group);
      }

      if (scissor) {
         GL11.glDisable(3089);
      }

      if (CompatCat.ON) {
         CompatCat.pop();
      }
   }
}
