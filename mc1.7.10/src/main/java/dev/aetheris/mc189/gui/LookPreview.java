package dev.aetheris.mc189.gui;

import dev.aetheris.core.Module;
import dev.aetheris.mc189.features.BlockOverlay;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_83717615;

final class LookPreview {
   private static final C_29058632 GUI = new C_29058632();

   private LookPreview() {
   }

   static boolean has(Module m) {
      return m == Features.HIT_COLOR || m == Features.BLOCK_OVERLAY || m == Features.LOW_HEALTH || m == Features.CAPE;
   }

   static void draw(Module m, float size, float pixel) {
      Minecraft mc = Minecraft.m_20213497();
      float half = size / 2.0F;
      if (m == Features.LOW_HEALTH) {
         float width = size * 16.0F / 9.0F;
         Draw.rect(-width / 2.0F, -half, width / 2.0F, half, -7359274);
         GlStateManager.pushMatrix();
         GlStateManager.translate(-width / 2.0F, -half, 0.0F);
         Features.LOW_HEALTH.paint(width, size, 0.0F, 1.0F);
         GlStateManager.popMatrix();
      } else if (m == Features.CAPE) {
         C_22168528 cape = Features.CAPE.picture();
         if (cape != null) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            mc.m_65924382().m_69671809(cape);
            GlStateManager.pushMatrix();
            GlStateManager.translate(-half * 10.0F / 16.0F, -half, 0.0F);
            GlStateManager.scale(size / 16.0F, size / 16.0F, 1.0F);
            C_29058632.m_83816474(0, 0, 1.0F, 1.0F, 10, 16, 10, 16, 64.0F, 32.0F);
            GlStateManager.popMatrix();
         }
      } else {
         if (m == Features.BLOCK_OVERLAY) {
            Draw.rect(-size * 1.6F, -half - 7.0F, size * 1.6F, half + 7.0F, -5653045);
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableBlend();
         GlStateManager.pushMatrix();
         GlStateManager.translate(-half, -half, 0.0F);
         GlStateManager.scale(size / 16.0F, size / 16.0F, 1.0F);
         if (m == Features.HIT_COLOR) {
            C_22168528 skin = mc.f_28396371 == null ? DefaultPlayerSkin.getDefaultSkinLegacy() : mc.f_28396371.m_68930603();
            mc.m_65924382().m_69671809(skin);
            C_29058632.m_83816474(0, 0, 8.0F, 8.0F, 8, 8, 16, 16, 64.0F, 64.0F);
            C_29058632.m_83816474(0, 0, 40.0F, 8.0F, 8, 8, 16, 16, 64.0F, 64.0F);
         } else {
            mc.m_65924382().m_69671809(C_83717615.f_81085627);
            GUI.m_69090768(0, 0, mc.m_62864302().m_09307214("minecraft:blocks/planks_birch"), 16, 16);
         }

         GlStateManager.popMatrix();
         if (m == Features.HIT_COLOR) {
            Draw.rect(-half, -half, half, half, Features.HIT_COLOR.color.get());
         } else {
            BlockOverlay o = Features.BLOCK_OVERLAY;
            if (o.fill.get()) {
               Draw.rect(-half, -half, half, half, o.fillColor.get());
            }

            if (o.outline.get()) {
               float w = o.width.getFloat() * pixel;
               if (!o.gradient.get()) {
                  Draw.outline(-half - w / 2.0F, -half - w / 2.0F, half + w / 2.0F, half + w / 2.0F, w, o.outlineColor.get());
                  return;
               }

               int pieces = 24;
               float long1 = size / pieces;

               for (int i = 0; i < pieces; i++) {
                  double along = (i + 0.5) / pieces;
                  float from = -half + i * long1;
                  float left = i == 0 ? from - w / 2.0F : from;
                  float right = from + long1 + (i == pieces - 1 ? w / 2.0F : 0.0F);
                  Draw.rect(left, -half - w / 2.0F, right, -half + w / 2.0F, o.color(along, 1.0, 1.0));
                  Draw.rect(left, half - w / 2.0F, right, half + w / 2.0F, o.color(along, 0.0, 1.0));
                  float top = i == 0 ? from + w / 2.0F : from;
                  float bottom = from + long1 - (i == pieces - 1 ? w / 2.0F : 0.0F);
                  Draw.rect(-half - w / 2.0F, top, -half + w / 2.0F, bottom, o.color(0.0, 1.0 - along, 1.0));
                  Draw.rect(half - w / 2.0F, top, half + w / 2.0F, bottom, o.color(1.0, 1.0 - along, 1.0));
               }
            }
         }
      }
   }
}
