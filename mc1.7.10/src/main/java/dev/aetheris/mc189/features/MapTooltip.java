package dev.aetheris.mc189.features;

import dev.aetheris.module.MapPicture;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class MapTooltip {
   private List<String> lines;
   private int from;
   private C_88220120 data;
   private int drawn;

   private static C_88220120 of(Minecraft mc, C_88708284 stack) {
      return stack.m_23235460() == C_97448347.f_14930216 && mc != null && mc.f_26407825 != null
         ? (C_88220120)mc.f_26407825.m_49388823(C_88220120.class, "map_" + stack.m_21098843())
         : null;
   }

   void add(Minecraft mc, C_88708284 stack, List<String> lines, int lineHeight) {
      C_88220120 data = of(mc, stack);
      if (data != null) {
         this.data = data;
         this.lines = lines;
         this.from = lines.size();
         String blank = MapPicture.blank(mc.f_21497584.m_11668766(' '));

         for (int i = MapPicture.lines(lineHeight); i > 0; i--) {
            lines.add(blank);
         }
      }
   }

   void draw(Minecraft mc, List<String> tooltip, int x, int y, int lineHeight) {
      if (tooltip == this.lines) {
         C_88220120 data = this.data;
         this.forget();
         C_14999373.m_94129982();
         GlStateManager.disableLighting();
         GlStateManager.disableDepth();
         GlStateManager.pushMatrix();
         GlStateManager.translate((float)x, (float)(y + (this.from == 0 ? 0 : 2) + this.from * lineHeight), 300.0F);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         mc.f_19113424.m_95341307().m_45317111(data, true);
         GlStateManager.popMatrix();
         GlStateManager.enableLighting();
         GlStateManager.enableDepth();
         C_14999373.m_00064778();
         this.drawn++;
      }
   }

   void forget() {
      this.lines = null;
      this.data = null;
   }

   int drawn() {
      return this.drawn;
   }
}
