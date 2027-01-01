package dev.aetheris.mc189.gui;

import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_95462098;

public final class CornerMark {
   private static final String NAME = "Aetheris";
   private static final float ICON = 21.0F;
   private static final float GAP = 6.0F;
   private static final float TEXT = 14.5F;
   private static final float EDGE = 11.0F;
   private static final float CLEAR = 8.0F;
   private static final float[] SIZES = new float[]{1.0F, 0.82F, 0.68F, 0.5F, 0.4F};
   private static final float ALPHA = 0.88F;
   private static final float PAST = 0.01F;
   private static final List<float[]> AREAS = new ArrayList<>();
   private static final List<float[]> TAKEN = new ArrayList<>();
   private static final float[] LAST = new float[4];
   private static final float[] TIP = new float[4];
   private static boolean shown;

   private CornerMark() {
   }

   public static boolean shown() {
      return shown;
   }

   public static boolean over(float x, float y, float w, float h) {
      return shown && hit(LAST[0], LAST[1], LAST[2], LAST[3], 0.0F, List.of(new float[]{x, y, w, h})) != null;
   }

   public static void taken(float x, float y, float w, float h) {
      if (TAKEN.size() < 8) {
         TAKEN.add(new float[]{x, y, w, h});
      }
   }

   public static void tooltip(List<String> lines, int x, int y, int width, int height, C_23014920 font, float offX, float offY) {
      if (!lines.isEmpty()) {
         int w = 0;
         int i = 0;

         for (int n = lines.size(); i < n; i++) {
            w = Math.max(w, font.m_09235706(lines.get(i)));
         }

         i = lines.size() > 1 ? lines.size() * 10 : 8;
         int left = x + 12 + w > width ? x - 16 - w : x + 12;
         int top = Math.min(y - 12, height - i - 6);
         TIP[0] = left - 4 + offX;
         TIP[1] = top - 4 + offY;
         TIP[2] = w + 8;
         TIP[3] = i + 8;
      }
   }

   public static void draw(Minecraft mc, C_85740840 screen) {
      shown = false;
      AREAS.clear();
      int hudFactor = new ScaledResolution(mc).m_51467571();

      for (float[] a : TAKEN) {
         add(AREAS, a[0], a[1], a[2], a[3], hudFactor);
      }

      TAKEN.clear();
      float tipUnit = screen instanceof C_87711245 ? (float)ContainerScale.pixels(mc, screen) : hudFactor;
      List<float[]> tip = TIP[2] > 0.0F ? List.of(new float[]{TIP[0] * tipUnit, TIP[1] * tipUnit, TIP[2] * tipUnit, TIP[3] * tipUnit}) : List.of();
      TIP[2] = 0.0F;
      if (screen != null && shows(screen) && obstacles(mc, screen, hudFactor, AREAS)) {
         float unit = hudFactor;
         Paint p = Paint.get();
         float markW = 27.0F + p.width("Aetheris", 14.5F, 1);

         for (float size : SIZES) {
            float u = unit * size;
            float[] at = place(mc.f_31800787, mc.f_74192110, markW * u, 21.0F * u, 11.0F * u, 8.0F * u, AREAS);
            if (at != null) {
               if (hit(at[0], at[1], markW * u, 21.0F * u, 0.0F, tip) != null) {
                  return;
               }

               paint(p, at[0] / u, at[1] / u, u, hudFactor);
               shown = true;
               LAST[0] = at[0];
               LAST[1] = at[1];
               LAST[2] = markW * u;
               LAST[3] = 21.0F * u;
               return;
            }
         }
      }
   }

   private static boolean shows(C_85740840 s) {
      return !(s instanceof C_63704535) && !(s instanceof C_95462098) && !(s instanceof C_72377497)
         ? !(s instanceof ScaledScreen) || ((ScaledScreen)s).showsMark()
         : false;
   }

   private static boolean obstacles(Minecraft mc, C_85740840 s, int hudFactor, List<float[]> out) {
      if (s instanceof ScaledScreen ss) {
         List<float[]> own = new ArrayList<>();
         ss.markObstacles(own);
         float k = ss.getUiScale();

         for (float[] r : own) {
            out.add(new float[]{r[0] * k, r[1] * k, r[2] * k, r[3] * k});
         }

         return true;
      } else {
         if (s instanceof C_87711245) {
            GuiContainerAccessor c = (GuiContainerAccessor)s;
            float tabs = s instanceof C_70699216 ? 28.0F : 0.0F;
            add(
               out, c.aetheris$guiLeft(), c.aetheris$guiTop() - tabs, c.aetheris$xSize(), c.aetheris$ySize() + 2.0F * tabs, (float)ContainerScale.pixels(mc, s)
            );
         } else {
            for (C_85125467 b : ((GuiScreenAccessor)s).aetheris$getButtonList()) {
               if (b.f_59331544) {
                  add(out, b.f_99054304, b.f_24716782, b.m_28570376(), 20.0F, hudFactor);
               }
            }
         }

         if (mc.f_26407825 != null) {
            ScaledResolution sr = new ScaledResolution(mc);
            float sw = sr.m_39119333();
            float sh = sr.m_16103615();
            float[] bar = Overlay.HOTBAR.place(mc, sr.m_39119333(), sr.m_16103615());
            float slots = bar[2] * 22.0F / 182.0F;
            add(out, bar[0], bar[1] + bar[3] - slots, bar[2], slots, hudFactor);

            for (HudModule m : AetherisClient.core().modules.getHudModules()) {
               if (m.isHudEnabled()) {
                  HudElement e = m.getElement();
                  add(out, e.left(sw), e.top(sh), e.scaledWidth(), e.scaledHeight(), hudFactor);
               }
            }
         }

         return true;
      }
   }

   private static void add(List<float[]> out, float x, float y, float w, float h, float k) {
      out.add(new float[]{x * k, y * k, w * k, h * k});
   }

   static float[] place(float screenW, float screenH, float w, float h, float edge, float clear, List<float[]> areas) {
      float x0 = screenW - edge - w;
      float y0 = screenH - edge - h;
      if (!(x0 < screenW / 2.0F) && !(y0 < screenH / 2.0F)) {
         float y = y0;

         for (int step = 0; step <= areas.size() && y >= screenH / 2.0F; step++) {
            float[] hit = hit(x0, y, w, h, clear, areas);
            if (hit == null) {
               return new float[]{x0, y};
            }

            y = hit[1] - clear - h - 0.01F;
         }

         float x = x0;

         for (int step = 0; step <= areas.size() && x >= screenW / 2.0F; step++) {
            float[] hit = hit(x, y0, w, h, clear, areas);
            if (hit == null) {
               return new float[]{x, y0};
            }

            x = hit[0] - clear - w - 0.01F;
         }

         return null;
      } else {
         return null;
      }
   }

   private static float[] hit(float x, float y, float w, float h, float clear, List<float[]> areas) {
      for (float[] a : areas) {
         if (x < a[0] + a[2] + clear && x + w + clear > a[0] && y < a[1] + a[3] + clear && y + h + clear > a[1]) {
            return a;
         }
      }

      return null;
   }

   private static void paint(Paint p, float x, float y, float u, int hudFactor) {
      C_14999373.m_94129982();
      GlStateManager.disableDepth();
      GlStateManager.pushMatrix();
      float k = u / hudFactor;
      GlStateManager.scale(k, k, 1.0F);
      p.begin(u);
      p.setAlpha(0.88F);
      p.logo(x, y, 21.0F);
      p.text("Aetheris", x + 21.0F + 6.0F, y + 10.5F, 14.5F, 1, -1512463);
      p.flush();
      p.setAlpha(1.0F);
      GlStateManager.popMatrix();
      GlStateManager.enableDepth();
      Draw.endOverlay();
   }
}
