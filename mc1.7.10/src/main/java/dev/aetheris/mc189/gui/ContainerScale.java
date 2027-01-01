package dev.aetheris.mc189.gui;

import dev.aetheris.hud.GuiScales;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.mc189.perf.alloc.ScaledResolutions;
import dev.aetheris.module.GuiScaleModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_20139014;
import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_84475892;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;

public final class ContainerScale {
   private static final int TABS = 28;
   private static final int EFFECTS = 128;
   private static double laidOut;

   private ContainerScale() {
   }

   public static double of(C_85740840 screen) {
      GuiScaleModule scales = Features.GUI_SCALE;
      if (scales.isEnabled() && screen instanceof C_87711245) {
         GuiContainerAccessor panel = (GuiContainerAccessor)screen;
         boolean aside = screen instanceof C_20139014 && !AetherisClient.core().modules.client.centredInventory.get();
         double scale = target(scales, screen)
            .scale(panel.aetheris$xSize() + (aside ? 128 : 0), panel.aetheris$ySize() + (screen instanceof C_70699216 ? 56 : 0));
         return scale == scales.gameScale() ? 0.0 : scale;
      } else {
         return 0.0;
      }
   }

   private static GuiScaleModule.Target target(GuiScaleModule scales, C_85740840 screen) {
      if (screen instanceof C_85589673) {
         return scales.inventory;
      } else if (screen instanceof C_70699216 || screen instanceof C_84475892) {
         return scales.miscInventory;
      } else if (screen instanceof C_80147496) {
         return scales.chest;
      } else {
         return screen instanceof C_28000924 ? scales.craftingTable : scales.miscContainer;
      }
   }

   public static double pixels(Minecraft mc, C_85740840 screen) {
      double scale = of(screen);
      return scale == 0.0 ? ScaledResolutions.get(mc).m_51467571() : scale;
   }

   public static double lay(C_85740840 screen) {
      return laidOut = of(screen);
   }

   public static double shown(C_85740840 screen) {
      return screen instanceof C_87711245 ? laidOut : 0.0;
   }

   public static void follow(Minecraft mc, C_85740840 screen) {
      if (of(screen) != laidOut) {
         ScaledResolution game = ScaledResolutions.get(mc);
         screen.onResize(mc, game.m_39119333(), game.m_16103615());
      }
   }

   public static int width(Minecraft mc, double scale) {
      return GuiScales.units(mc.f_31800787, scale);
   }

   public static int height(Minecraft mc, double scale) {
      return GuiScales.units(mc.f_74192110, scale);
   }

   public static int pointerX(int x, double scale) {
      return GuiScales.unitAt(x, scale);
   }

   public static int pointerY(Minecraft mc, int y, double scale) {
      return GuiScales.unitAt(mc.f_74192110 - 1 - y, scale);
   }

   public static void project(Minecraft mc, double scale) {
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      double in = GuiScales.inward(scale);
      GlStateManager.ortho(in / scale, (mc.f_31800787 + in) / scale, (mc.f_74192110 + in) / scale, in / scale, 1000.0, 3000.0);
      GlStateManager.matrixMode(5888);
   }

   public static void projectGame(Minecraft mc) {
      project(mc, ScaledResolutions.get(mc).m_51467571());
   }
}
