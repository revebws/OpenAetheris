package dev.aetheris.mc189.hud;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudFaults;
import dev.aetheris.hud.HudItem;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcBridge;
import dev.aetheris.mc189.gui.Draw;
import dev.aetheris.mc189.gui.HudEditorScreen;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_85740840;

public final class HudRenderer {
   private final McHudCanvas canvas = new McHudCanvas();
   private ScaledResolution scaled;
   private int lastW = -1;
   private int lastH = -1;
   private int lastGui = -1;
   private boolean lastUnicode;

   public McHudCanvas canvas(Minecraft mc) {
      this.canvas.setFont(mc.f_21497584);
      return this.canvas;
   }

   public ScaledResolution resolution(Minecraft mc) {
      if (this.scaled == null
         || this.lastW != mc.f_31800787
         || this.lastH != mc.f_74192110
         || this.lastGui != mc.f_58088711.f_16434998
         || this.lastUnicode != mc.m_51603172()) {
         this.scaled = new ScaledResolution(mc);
         this.lastW = mc.f_31800787;
         this.lastH = mc.f_74192110;
         this.lastGui = mc.f_58088711.f_16434998;
         this.lastUnicode = mc.m_51603172();
      }

      return this.scaled;
   }

   public void render(Minecraft mc, AetherisCore core, C_85740840 screen) {
      if (!(screen instanceof HudEditorScreen)) {
         List<HudModule> modules = core.modules.getHudModules();
         int n = modules.size();
         if (n != 0 && !mc.f_58088711.f_63869242) {
            ScaledResolution sr = this.resolution(mc);
            if (ArcBridge.hudActive()) {
               ArcBridge.hud().render(modules, sr);
               Draw.endOverlay();
            } else {
               McHudCanvas c = this.canvas(mc);
               float sw = sr.m_39119333();
               float sh = sr.m_16103615();

               for (int i = 0; i < n; i++) {
                  HudModule m = modules.get(i);
                  if (m.isHudEnabled()) {
                     drawElement(m, c, sw, sh);
                     note(m, c, sw, sh);
                  }
               }

               Draw.endOverlay();
            }
         }
      }
   }

   public static void note(HudItem m, HudCanvas c, float sw, float sh) {
      String note = HudFaults.note(m, System.nanoTime());
      if (note != null) {
         HudElement e = m.getElement();
         c.drawText(
            note,
            Math.max(4.0F, Math.min(e.left(sw), sw - 4.0F - c.textWidth(note))),
            Math.max(4.0F, Math.min(e.top(sh), sh - 4.0F - c.fontHeight())),
            -1,
            true
         );
      }
   }

   public static void failed(HudItem m, Throwable why) {
      HudFaults.leaveOut(m);
      AetherisClient.LOGGER.error("{} had an error and is off until the next start", m.getName(), why);
   }

   public static void drawElement(HudItem m, McHudCanvas c, float sw, float sh) {
      if (!HudFaults.isOut(m)) {
         GlStateManager.pushMatrix();

         try {
            m.update(c);
            HudElement e = m.getElement();
            GlStateManager.translate(e.left(sw), e.top(sh), 0.0F);
            GlStateManager.scale(e.getScale(), e.getScale(), 1.0F);
            m.draw(c);
         } catch (LinkageError | RuntimeException var5) {
            failed(m, var5);
            McHudCanvas.restore();
            c.drop();
         }

         GlStateManager.popMatrix();
      }
   }
}
