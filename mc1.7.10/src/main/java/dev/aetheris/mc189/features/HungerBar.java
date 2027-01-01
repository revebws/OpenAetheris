package dev.aetheris.mc189.features;

import dev.aetheris.mc189.gui.Draw;
import dev.aetheris.mc189.replay.ReplayClock;
import dev.aetheris.module.HungerBarModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_16776552;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

public final class HungerBar extends HungerBarModule {
   private static final int V = 27;
   private static final int FULL_U = 52;
   private static final int HALF_U = 61;
   private static final int EFFECT = 36;
   static final int BOTTOM = 39;
   static final int RIGHT = 91;
   private int drawnGain;
   private int drawnLine;

   public void draw(Minecraft mc, ScaledResolution sr) {
      C_57778754 player = mc.f_28396371;
      this.drawnGain = this.drawnLine = 0;
      if (this.isEnabled() && mc.getRenderViewEntity() == player && (player.f_03824457 == null || Features.STATUS_BARS.keepsHunger())) {
         int right = sr.m_39119333() / 2 + 91;
         int top = sr.m_16103615() - 39;
         HungerBarModule.Points now = HungerBarModule.Points.of(player.m_78327552().m_29515665(), player.m_78327552().m_46919241());
         C_88708284 food = this.preview.get() ? edible(player) : null;
         HungerBarModule.Points then = food == null ? now : now.eat(nutrition(food), saturation(food));
         float shown = pulse(ReplayClock.nanos());
         if (then.food() > now.food()) {
            this.drawnGain = then.food() - now.food();
            int u = player.m_27258118(C_26934808.f_62712340) ? 36 : 0;
            mc.m_65924382().m_69671809(C_29058632.f_01232700);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, shown);

            for (int i = now.food() / 2; i * 2 < then.food(); i++) {
               mc.f_28235293.m_66359748(right - i * 8 - 9, top, (i * 2 + 1 == then.food() ? 61 : 52) + u, 27, 9, 9);
            }
         }

         if (this.saturation.get()) {
            int alpha = Math.round(shown * 255.0F) << 24;
            int rgb = this.color.get() & 16777215;
            int line = now.line();
            int more = then.line();
            this.drawnLine = line;
            Draw.rect(right - more, top + 9, right - line, top + 9 + 1, alpha | rgb);
            Draw.rect(right - line, top + 9, right, top + 9 + 1, 0xFF000000 | rgb);
         }

         GlStateManager.enableTexture2D();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public static C_88708284 edible(C_40996800 player) {
      C_88708284 held = player.m_68650840();
      return held != null && held.m_23235460() instanceof C_16776552 && player.m_78403411(held.m_23235460() == C_97448347.f_75193511) ? held : null;
   }

   public static int nutrition(C_88708284 food) {
      return ((C_16776552)food.m_23235460()).m_47882524(food);
   }

   public static float saturation(C_88708284 food) {
      C_16776552 item = (C_16776552)food.m_23235460();
      return item.m_47882524(food) * item.m_86436817(food) * 2.0F;
   }

   public String tooltipLine(C_88708284 stack) {
      return stack.m_23235460() instanceof C_16776552 ? this.tooltipLine(nutrition(stack), saturation(stack)) : null;
   }

   public int drawnGain() {
      return this.drawnGain;
   }

   public int drawnLine() {
      return this.drawnLine;
   }
}
